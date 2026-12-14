# AGENTS.md — CS4J Library (`SciCompJ/cs4j`)

## 1. Project Overview
- **Purpose**: CS4J (*Computer Sciences for Java*) is a scientific computing library focused on multi-dimensional array management, image processing and analysis, data tables with plotting, and 2D/3D geometric computing.
- **Downstream Consumer**: Forms the core foundation of the **Imago** application. Maintain backward compatibility and clean public APIs.
- **Language & Build**: Pure Java managed with **Apache Maven** (`pom.xml`).
- **Core Design Principle**: **Keep external dependencies as low as possible.** Do not add third-party libraries unless explicitly requested.

## 2. Repository Structure & Functional Modules
Standard Maven layout (`src/main/java/`, `src/test/java/`). Keep strict boundaries between functional domains:
- **Multi-dimensional Arrays** (`net.sci.array.*` and `net.sci.array.numeric.*`): Generic and typed multi-dimensional containers (`Array`, `Array2D`, `Array3D`, `UInt8Array2D`, `Float32Array`, `BinaryArray2D`, etc.), views/wrappers (`wrap(...)`), slicing, cropping, and type conversions.
- **Native data types for arrays**: 
  - Scalar type: `UInt8`, `UInt16`, `Int16`, `Int32`, `Float32`, `Float64`, `Binary`
  - Vector type: `Float32Vector`, `Float64Vector`
  - Color type: `RGB8`, `RGB16`
  - Complex types: `Complex64`
- **Numerical Array Processing** (`net.sci.array.numeric.process.*`): Smoothing, derivatives, linear/non-linear filtering, and math operations on numerical arrays.
- **Image Processing & Analysis** (`net.sci.image.*`): 
  - `Image` wrapper (pairing `Array` data with spatial calibration/metadata), 
  - I/O (`net.sci.image.io`): `Image.readImage`, Tiff images, common formats, 
  - Filtering (`net.sci.image.filering`): `GaussianFilter`, `GradientFilter`, 
  - Segmentation (`net.sci.image.segmentation`): `OtsuThreshold`, `watershed`, 
  - Mathematical morphology (`Erosion`, `Dilation`, `Opening`, `Closing`, `WhiteTopHat`...), 
  - Binary images operators (`net.sci.image.binary`): Connected component labeling, Distance transform, geodesic distance transform
  - Label map images management (`net.sci.image.label`):  
  - Image analysis: 
	- histogram, line profile
    - region morphometry: `EquivalentEllipse2D`, `GeodesicDiameter2D`.
    - texture analysis: `GrayLevelCoocurrenceMatrix`, `GrayscaleGranulometry`.
  - extraction of geometric primitives (`net.sci.image.vectorize`): polygons, 3D marching cubes, find spots.
- **Data Tables** (`net.sci.table.*`): Tabular data structures (`Table`), readers/writers (`DelimitedTableWriter`), and plotting facilities.
- **Geometry Kernel** (`net.sci.geom.*`): 2D/3D geometric primitives: 2D/3D points, 2D/3D vectors, polygons, polylines, 3D polygon meshes...

## 3. Build & Test Commands
- **Compile the project**: `mvn compile`
- **Run all unit tests**: `mvn test`
- **Run a single test class**: `mvn test -Dtest=ClassNameTest`
- **Package JAR (skipping tests if needed)**: `mvn package -DskipTests`

## 4. Coding Conventions & Architecture Patterns
- **Algorithm / Operator Pattern**: Algorithms are typically encapsulated in classes exposing a `process(...)` method (e.g., `filter.process(array)`, `topHat.process(array)`). Follow existing operator interfaces in the target package before introducing new method signatures.
- **Factory & Wrapper Methods**: Prefer static `create(...)` and `wrap(...)` methods when instantiating or adapting specialized arrays (e.g., `BinaryArray2D.wrap(...)`).
- **Spatial Calibration Preservation**: When creating a new `Image` derived from an existing `Image`, always propagate spatial calibration using `new Image(resultArray, parentImage)`.
- **Performance & Memory Awareness**:
  - Avoid unnecessary deep copies of large multi-dimensional arrays; use views, iterators, or `duplicate()` carefully.
  - Favor primitive-specialized array implementations (`UInt8Array`, `Float64Array`, etc.) over boxed generic types in hot loops.
- **Zero-Bloat Dependency Rule**: Implement standard mathematical, geometric, and image algorithms natively using the Java standard library and existing CS4J primitives.

## 5. Testing & Verification Rules
- Every new algorithm, array operator, or bug fix **must** include corresponding JUnit tests under `src/test/java/` mirroring the source package structure.
- Verify edge cases specific to scientific computing:
  - 1D, 2D, 3D, and N-D dimensionalities.
  - Boundary conditions (image borders, empty arrays, single-pixel/voxel inputs).
  - Data type boundaries (overflow/clamping on `UInt8`, `NaN`/`Infinity` on floating-point arrays).
- Run `mvn test` before concluding any task to ensure zero regressions.

## 6. Known Pitfalls (Gotchas)
- **Array Dimension Indexing**: Axis order follows `(x, y, z, ...)` where `size(0)` is X (width) and `size(1)` is Y (height)—do not confuse with row-major `(row, col)` matrix conventions unless explicitly working in a matrix-specific class.
- **Wrapper vs. Copy Semantics**: Methods like `wrap(...)` share underlying memory with the source array, whereas `duplicate()` allocates new storage. Be explicit about mutation side effects in Javadoc.
