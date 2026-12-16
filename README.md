# CS4J library
CS4J is a computer sciences library for java, whose initial design goal is image processing and analysis.
The library provides several features:
* management of multi-dimensional arrays, containing elements with arbitrary data type
* algorithms for array processing: crop, slice, conversion...
* management and processing of numerical arrays (smoothing, derivatives...)
* algorithms for image processing and analysis (segmentation, morphological filtering, region analysis...)
* management of data tables with plotting facilities
* a basic geometry kernel for 2D/3D geometric computing


The number of dependencies is kept as low as possible. 

Starting from release 0.5.0, a [user manual](https://github.com/SciCompJ/cs4j/releases/download/v0.5.0/cs4j-manual-0.5.0.pdf) is available as pdf.
Some example files are provided in the [cs4j-examples](https://github.com/SciCompJ/cs4j-examples) project.

The library is at the basis of the development of the [Imago application](https://github.com/SciCompJ/Imago).

## Features overview

The library is composed of several modules with clear perimeters.
- **Multi-dimensional Arrays** (`net.sci.array.*` and `net.sci.array.numeric.*`):
  - Generic and typed multi-dimensional containers (`Array`, `Array2D`, `Array3D`, `UInt8Array2D`, `Float32Array`, `BinaryArray2D`, etc.),
  - views/wrappers (`wrap(...)`),
  - reshape operations: downsample, crop, slice, flip...
  - various type conversions.
- **Native data types for arrays**: 
  - Scalar type: `UInt8`, `UInt16`, `Int16`, `Int32`, `Float32`, `Float64`, `Binary`
  - Vector type: `Float32Vector`, `Float64Vector`
  - Color type: `RGB8`, `RGB16`
  - Complex types: `Complex64`
- **Numerical Array Processing** (`net.sci.array.numeric.process.*`):
  - linear/non-linear filtering (Smoothing, derivatives...)
  - mathematical operations on numerical arrays.
- **Image Processing & Analysis** (`net.sci.image.*`): 
  - `Image` wrapper (pairing `Array` data with spatial calibration/metadata), 
  - I/O (`net.sci.image.io`): `Image.readImage`, Tiff images, common formats, 
  - Filtering (`net.sci.image.filering`): `GaussianFilter`, `GradientFilter`, 
  - Segmentation (`net.sci.image.segmentation`): `OtsuThreshold`, `watershed`, 
  - Mathematical morphology (`Erosion`, `Dilation`, `Opening`, `Closing`, `WhiteTopHat`...), 
  - Binary images operators (`net.sci.image.binary`): Connected component labeling, Distance transform (euclidean + chamfer distance map), geodesic distance transform, fast morphological filters
  - Label map images management (`net.sci.image.label`)
  - Image analysis: 
	- histogram, line profile
    - region morphometry: `EquivalentEllipse2D`, `GeodesicDiameter2D`.
    - texture analysis: `GrayLevelCoocurrenceMatrix`, `GrayscaleGranulometry`.
  - extraction of geometric primitives (`net.sci.image.vectorize`): polygons, 3D marching cubes, find spots.
- **Data Tables** (`net.sci.table.*`): Tabular data structures (`Table`), readers/writers (`DelimitedTableWriter`), and plotting facilities.
- **Geometry Kernel** (`net.sci.geom.*`):
  -  2D/3D geometric primitives: 2D/3D points, 2D/3D vectors, lines, ellipses...
  -  polygons, polylines, convex hull computation 
  -  3D polygon meshes processing...

## Installation

Simply clone the project, or download [the latest version]([https://github.com/SciCompJ/CS4J/releases).

The managment of dependencies is performed by maven (see the [pom.xml](https://github.com/SciCompJ/cs4j/blob/main/pom.xml) file).

## Quick example

Below is an example application that demonstrates several features of the library: 
image import, image filtering and segmentation, connected component labeling,
computation of morphometric features from label map, save results table as text file.
Note that the imports are not explicited.

```java
public static final void main(String... args) throws IOException
{
    System.out.println( "Start CS4J image processing demo." );

    System.out.println("Read input image");
    String fileName = ProcessRiceGrains.class.getResource("/grains.png").getFile();
    Image image = Image.readImage(new File(fileName));
        
    // get image data, by using direct class cast
    UInt8Array2D array = (UInt8Array2D) image.getData();
        
    // retrieve image data size
    int sizeX = array.size(0);
    int sizeY = array.size(1);
    System.out.println("  image size: " + sizeX + "x" + sizeY);
        
    // apply top-hat filtering
    WhiteTopHat topHat = new WhiteTopHat(Strel2D.Shape.SQUARE.fromDiameter(31));
    UInt8Array2D arrayWTH = (UInt8Array2D) topHat.process(array);
        
    // median filtering
    BoxMedianFilter filter = new BoxMedianFilter(new int[] {3, 3});
    UInt8Array2D filteredArray = (UInt8Array2D) filter.process(arrayWTH);
        
    // segment by using Otsu threshold
    BinaryArray2D segmentedArray = BinaryArray2D.wrap(new OtsuThreshold().process(filteredArray));
       
    // compute connected component labeling
    UInt8Array2D grainLabels = (UInt8Array2D) BinaryImages.componentsLabeling(segmentedArray, 4, 8);
      
    // create new image from parent image to keep spatial calibration
    Image grainLabelImage = new Image(grainLabels, image);
    
    // compute morphometry from calibrated label map
    Table resTable = new EquivalentEllipse2D().computeTable(grainLabelImage);
   
    // save results into a text file
    new DelimitedTableWriter().writeTable(resTable, new File("grain-ellipses.tsv"));
}
```
