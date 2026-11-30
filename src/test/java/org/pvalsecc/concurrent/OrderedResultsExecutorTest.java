/*
 * Copyright (C) 2013  Camptocamp
 *
 * This file is part of MapFish Print
 *
 * MapFish Print is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * MapFish Print is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with MapFish Print.  If not, see <http://www.gnu.org/licenses/>.
 */

package org.pvalsecc.concurrent;

import static org.junit.Assert.assertEquals;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

public class OrderedResultsExecutorTest {
    private static final long TIMEOUT_SECONDS = 10;

    private OrderedResultsExecutor<Integer> executor;

    @Before
    public void setUp() {
        executor = new OrderedResultsExecutor<Integer>(4, "test");
        executor.start();
    }

    @After
    public void tearDown() {
        executor.stop();
    }

    @Test
    public void resultsAreDeliveredInTheOrderOfTheTasks() throws InterruptedException {
        Collector collector = new Collector(-1);
        CountDownLatch first = new CountDownLatch(1);
        executor.addTask(new WaitingTask(1, first), collector);
        executor.addTask(new ValueTask(2), collector);
        executor.addTask(new ValueTask(3), collector);
        first.countDown();

        assertEquals(Arrays.asList(1, 2, 3), collector.take(3));
    }

    /**
     * A task that ends with an error, for example because the memory is exhausted, has no result,
     * but the results of the tasks scheduled after it are delivered.
     */
    @Test
    public void failedTaskDoesNotBlockTheFollowingResults() throws InterruptedException {
        Collector collector = new Collector(-1);
        executor.addTask(new OrderedResultsExecutor.Task<Integer>() {
            public Integer process() {
                throw new OutOfMemoryError("simulated");
            }
        }, collector);
        executor.addTask(new ValueTask(2), collector);
        executor.addTask(new ValueTask(3), collector);

        assertEquals(Arrays.asList(2, 3), collector.take(2));

        //and the executor keeps working
        executor.addTask(new ValueTask(4), collector);
        assertEquals(Arrays.asList(4), collector.take(1));
    }

    /**
     * A result the collector fails on does not hold back the results already waiting after it.
     */
    @Test
    public void failingCollectorDoesNotHoldBackTheFollowingResults() throws InterruptedException {
        Collector collector = new Collector(1);
        CountDownLatch first = new CountDownLatch(1);
        executor.addTask(new WaitingTask(1, first), collector);
        executor.addTask(new ValueTask(2), collector);
        executor.addTask(new ValueTask(3), collector);
        //let the results 2 and 3 get ready and wait for the first one
        Thread.sleep(200);
        first.countDown();

        assertEquals(Arrays.asList(2, 3), collector.take(2));
    }

    private static class ValueTask implements OrderedResultsExecutor.Task<Integer> {
        private final int value;

        ValueTask(int value) {
            this.value = value;
        }

        public Integer process() {
            return value;
        }
    }

    private static class WaitingTask implements OrderedResultsExecutor.Task<Integer> {
        private final int value;
        private final CountDownLatch latch;

        WaitingTask(int value, CountDownLatch latch) {
            this.value = value;
            this.latch = latch;
        }

        public Integer process() {
            try {
                latch.await(TIMEOUT_SECONDS, TimeUnit.SECONDS);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            return value;
        }
    }

    /**
     * Collects the results it is given and fails on one of them.
     */
    private static class Collector implements OrderedResultsExecutor.ResultCollector<Integer> {
        private final BlockingQueue<Integer> results = new LinkedBlockingQueue<Integer>();
        private final int failOn;

        Collector(int failOn) {
            this.failOn = failOn;
        }

        public void handle(Integer result) {
            if (result == failOn) {
                throw new IllegalStateException("simulated");
            }
            results.add(result);
        }

        /**
         * @return the next results, fewer than asked if they do not arrive in time
         */
        List<Integer> take(int count) throws InterruptedException {
            List<Integer> taken = new ArrayList<Integer>();
            for (int i = 0; i < count; i++) {
                Integer result = results.poll(TIMEOUT_SECONDS, TimeUnit.SECONDS);
                if (result == null) {
                    break;
                }
                taken.add(result);
            }
            return taken;
        }
    }
}
