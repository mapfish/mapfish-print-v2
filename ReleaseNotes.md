# Mapfish Print 2 Release notes

## Release 2.5.3

Release notes:

* An error while reading a map tile, such as running out of memory, no longer blocks the print requests that follow: the tile is left out, and the error is logged and reported in the PDF like other tile errors.
* A failure while a tile is drawn is logged and no longer delays the tiles waiting after it.
* `RenderingContext.addError` and `PDFCustomBlocks.addError` also accept a `Throwable`.

## Release 2.5.2

Release notes:

* Library upgrades: GeoTools 35.2, ImageN 0.9.3, HttpClient 5.6.5.

## Release 2.5.1

Release notes:

* Legend icons, vector point graphics and capabilities documents are read with the same HTTP settings as maps, including the configured hosts.
* Overview map scale is calculated starting from the default map transform.
* Xerces and Xalan are no longer used directly: XML parsing and XSLT use the JDK implementations, and the Xalan dependency is removed.
* Library upgrades: GeoTools 35.1, Spring Framework 7.0.9, OpenPDF 2.0.5, HttpClient 5.6.4, metrics 4.2.40, org.json 20260814.

## Release 2.5.0

Release notes:

* GeoTools 35.0
* ImageN 0.9.2
* Migrate to Spring Framework 7.0.2 and Jakarta Servlet 6.1
* Update metrics to 4.2.37
* Migrate to Apache HttpClient 5
* Upgrade to pdfbox 3.0.8

## Release 2.4.0

Release notes:

* Java 17 minium
* GeoTools 34.0
  * Use GeoTools bill-of-materials to manage dependencies
  * ImageN 0.9.0
  * jackson dataformat 2.19.0
  * guava 33.4.8-jre

## Release 2.4-M0

Release notes:

* Java 17 minimum
* ImageN 0.4.0
* GeoTools 34-M0

## Release 2.3.5

Release notes:

* CVE-2023-5072

## Release 2.3.4

Release notes:

* Annotation text with halo - halo not printed

## Release 2.3.3

Release notes:

* Fix: HTTP headers not being passed when requesting a PDF map tile
* Fix: Fix merging CQL filters for different layers
* Bump GeoTools from 31.4 to 31.6
* Bump spring-framework from 5.3.18 to 5.3.39
* Update log4j from 2.19.0 to 2.24.3
* Bump pdfbox from 2.0.26 to 2.0.33
* Update jackson from 2.17.2 to 2 2.18.2

## Release 2.3.2

Release notes:

* Upgrade to GeoTools 31.4
* Adding support for printing to work with a shared volume (cloud environment)

## Release 2.3.1

Security considerations:

* Fix for external entity injection (XXE)

Release notes:

* Change JSON Parser from jyaml 1.3 to jackson-dataformat-yaml 2.16.1
  
  This is a breaking change:
  
  Make sure the properties have a space between the name and value:  ``mask:0.0.0.0`` --> ``mask: 0.0.0.0``
  
  Remove ``@`` from references: ``username: @shared.privileged.geoserver.user@`` --> ``username: shared.privileged.geoserver.user``
  
  Remove any reference to common properties or inherited sections: ``footer: *commonFooter``

* Support custom pdf layer name (sent in request JSON parameter "pdfLayerName")
* Upgrade to GeoTools 31.3
* Bump Xalan from 2.7.0 to 2.7.3
* Update batik version to 1.17

## Release 2.3.0

Release notes:

* Update to GeoTools 30.0 which requires Java 11
* Changed to maven build for Java 11 compatibility 
* Massive influx of new functionality from GeoSolutions
  * Max number of columns configuration for multi column legends
  * Simple colored box icon in legends
  * Explicit support of Geoserver CQL_FILTER parameter (also with layers merge support)
  * Legend fitting
  * Don't break legend items
  * Reorder legends block in columns
  * Images content
  * Dynamic images page
  * Multipage legends
  * Custom intervals in ScalebarBlock
  * Clustering Support
  * HTML rendering in text blocks
  * Extra Pages
  * Group Rendering in attribute blocks
  * Skip rendering of pages
  * Automatic X-Forwarded-For
  * Parsing of Base64 encoded images
* Release is focused on ``print-lib`` required for MapStore, GeoNode and GeoServer projects
* Deploy to OSGeo repository
* Updated docs to reflect new functionality
* Added user-doc bundle and publication to https://mapfish.github.io/mapfish-print-v2/


## Release 2.2.0

* Change from iText to OpenPDF library
* Update to PDFBox 
* Upgrade to Gradle 3.0 for compatibility with IntelliJ IDE
* Update to GeoTools 27.0
* Upgrade test environment to GeoServer 2.21.0
* Deploy to OSGeo repository

## Release 2.1.6

* Upgrading to PDFBox 2.0.7

## Release 2.1.5

* Legend consistency, reimplementation
 * [Legends Print on new line - and other issues](https://github.com/mapfish/mapfish-print/issues/33)
 * [Legends Block Improvements](https://github.com/mapfish/mapfish-print/pull/40)
* Map readers and output formats now plugins.
 * Plugins configured by spring configuration files:
 * src/main/resources/mapfish-spring-application-context.xml
* A war specifically built to use ImageMagik for converting PDF to images is built and published along with the normal artifacts
