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

package org.mapfish.print.map;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import java.io.IOException;

import org.junit.Test;
import org.mapfish.print.RenderingContext;

import com.lowagie.text.DocumentException;
import com.lowagie.text.pdf.PdfContentByte;

public class MapTileTaskTest {

    @Test
    public void readingErrorIsKeptAndReported() {
        final OutOfMemoryError error = new OutOfMemoryError("simulated");
        MapTileTask task = new FailingTask(error);
        RenderingContext context = mock(RenderingContext.class);

        assertSame(task, task.process());

        assertTrue(task.handleException(context));
        verify(context).addError((Throwable) error);
    }

    @Test
    public void readingExceptionIsKeptAndReported() {
        final IOException exception = new IOException("simulated");
        MapTileTask task = new FailingTask(exception);
        RenderingContext context = mock(RenderingContext.class);

        assertSame(task, task.process());

        assertTrue(task.handleException(context));
        verify(context).addError((Throwable) exception);
    }

    @Test
    public void successfulReadingReportsNothing() {
        MapTileTask task = new FailingTask(null);
        RenderingContext context = mock(RenderingContext.class);

        assertSame(task, task.process());

        assertFalse(task.handleException(context));
        verify(context, never()).addError(any(Throwable.class));
    }

    /**
     * A task whose reading throws the given error, or succeeds when there is none.
     */
    private static class FailingTask extends MapTileTask {
        private final Throwable failure;

        FailingTask(Throwable failure) {
            this.failure = failure;
        }

        protected void readTile() throws IOException, DocumentException {
            if (failure instanceof IOException) {
                throw (IOException) failure;
            }
            if (failure instanceof Error) {
                throw (Error) failure;
            }
        }

        protected void renderOnPdf(PdfContentByte dc) throws DocumentException {
            //nothing to draw
        }
    }
}
