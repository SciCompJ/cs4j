/**
 * 
 */
package net.sci.image;

import java.awt.image.BufferedImage;
import java.awt.image.IndexColorModel;
import java.awt.image.WritableRaster;
import java.util.stream.IntStream;

import net.sci.array.Array;
import net.sci.array.binary.Binary;
import net.sci.array.binary.BinaryArray;
import net.sci.array.binary.BinaryArray2D;
import net.sci.array.color.Color;
import net.sci.array.color.ColorMap;
import net.sci.array.color.ColorMapFactory;
import net.sci.array.color.ColorMaps;
import net.sci.array.color.RGB16;
import net.sci.array.color.RGB16Array;
import net.sci.array.color.RGB8;
import net.sci.array.color.RGB8Array;
import net.sci.array.numeric.Int;
import net.sci.array.numeric.IntArray;
import net.sci.array.numeric.IntArray2D;
import net.sci.array.numeric.Scalar;
import net.sci.array.numeric.ScalarArray;
import net.sci.array.numeric.ScalarArray2D;
import net.sci.array.numeric.UInt16;
import net.sci.array.numeric.UInt8;
import net.sci.array.numeric.Vector;
import net.sci.array.numeric.VectorArray;
import net.sci.axis.CategoricalAxis;

/**
 * Interface for the "Type" of image, that provide a method for converting an
 * instance of Image into an AWT Buffered image.
 * 
 * @author dlegland
 */
public interface ImageType
{
    /**
     * Determines the type of image that best matches the type of the inner data
     * array.
     * 
     * @param array
     *            the array containing image data
     * @return the type of image that best matches the type of the inner data
     *         array
     */
    public static ImageType chooseBestType(Array<?> array)
    {
        return switch (array.sampleElement())
        {
            case Binary b -> ImageType.BINARY;
            case UInt8 i -> ImageType.GRAYSCALE;
            case UInt16 i -> ImageType.GRAYSCALE;
            case Scalar<?> s -> ImageType.INTENSITY;
            case RGB8 rgb -> ImageType.COLOR;
            case RGB16 rgb -> ImageType.COLOR;
            case Vector<?,?> v -> ImageType.VECTOR;
            default -> 
            {
                System.out.println("Could not determine image type for data of class " + array.getClass());
                yield ImageType.UNKNOWN;
            }
        };
    }
    
    
    // =============================================================
    // Implementation of global constants

    /**
     * Grayscale image type, usually corresponding to integer data with
     * non-negative values. All the values within array are expected to be
     * finite (i.e., no NaN or infinite values).
     * 
     * Images are rendered using a linear variation from black to white. Values
     * are rescaled according to the display range.
     */
    public final static ImageType GRAYSCALE = new ImageType()
    {
        @Override
        public BufferedImage createAwtImage(Image image)
        {
            // Check adequacy of array type with image type
            Array<?> array = image.getData();
            checkDimensionalityIs2(array);
            
            // Check if the array contains UInt8 or UInt16 data
            Class<?> dataClass = array.elementClass();
            if (dataClass != UInt8.class && dataClass != UInt16.class)
            {
                throw new RuntimeException("Grayscale or intensity images must refer to an array of UInt8 or UInt16");
            }
            
            // convert to ScalarArray2D either by class cast or by wrapping
            @SuppressWarnings({ "unchecked", "rawtypes" })
            ScalarArray2D<?> array2d = ScalarArray2D.wrapScalar2d(ScalarArray.wrap((Array<Scalar>) array));

            // scalar images use display range and current LUT
            DisplaySettings settings = image.getDisplaySettings();
            ColorMap cmap = getColorMap(settings, ColorMaps.GRAY);

            // Computes the color model
            IndexColorModel cm = createIndexColorModel(cmap);

            // scalar images use display range and current LUT
            // compute slope for intensity conversions
            double[] displayRange = settings.getDisplayRange();
            double extent = displayRange[1] - displayRange[0];
            double val0 = displayRange[0];
            
            // Create the AWT image
            int sizeX = array.size(0);
            int sizeY = array.size(1);
            BufferedImage bufImg = new BufferedImage(sizeX, sizeY, BufferedImage.TYPE_BYTE_INDEXED, cm);
            
            // Populate the raster
            WritableRaster raster = bufImg.getRaster();
            for (int y = 0; y < sizeY; y++)
            {
                for (int x = 0; x < sizeX; x++)
                {
                    double value = array2d.getValue(x, y);
                    int sample = (int) Math.min(Math.max(255 * (value - val0) / extent, 0), 255);
                    raster.setSample(x, y, 0, sample); 
                }
            }

            return bufImg;
        }
        
        @Override
        public boolean isCompatibleWith(Array<?> array)
        {
            Class<?> dataClass = array.elementClass();
            return dataClass == UInt8.class || dataClass == UInt16.class;
        }
        
        @Override
        public void setupCalibration(Image image)
        {
            image.calibration.channelAxis = new CategoricalAxis("Grayscale", new String[] { "Value" });
        }

        @Override
        public void setupDisplaySettings(Image image)
        {
            image.displaySettings.displayRange = switch (image.data.sampleElement())
            {
                case UInt8 uint -> new double[] { 0, 255 };
                case UInt16 uint -> new double[] { 0, 65535 };
                case Scalar<?> scalar -> new double[] { 0, 1.0 };
                default -> throw new IllegalArgumentException(
                        "Grayscale or intensity images require scalar array for data");
            };
        }

        @Override
        public String toString()
        {
            return "Grayscale";
        }
    };

    /**
     * Intensity image type, corresponding to data with scalar values that can
     * be positive or negative. Images are rendered using a linear variation
     * from black to white. Values are rescaled according to the display range.
     */
    public final static ImageType INTENSITY = new ImageType()
    {
        @Override
        public BufferedImage createAwtImage(Image image)
        {
            // Check adequacy of array type with image type
            Array<?> array = image.getData();
            checkDimensionalityIs2(array);
            
            // Check if the array contains scalar data
            if (!array.elementInstanceOf(Scalar.class))
            {
                throw new RuntimeException("Grayscale or intensity images must refer to an array of UInt8");
            }
            
            @SuppressWarnings({ "unchecked", "rawtypes" })
            ScalarArray2D<?> array2d = ScalarArray2D.wrapScalar2d(ScalarArray.wrap((Array<Scalar>) array));
            
            return createAwtImage_scalar(array2d, image.getDisplaySettings());
        }
        
        @Override
        public boolean isCompatibleWith(Array<?> array)
        {
            return array.elementInstanceOf(Scalar.class);
        }

        @Override
        public void setupCalibration(Image image)
        {
            image.calibration.channelAxis = new CategoricalAxis("Intensity", new String[] { "Value" });
        }

        @Override
        public void setupDisplaySettings(Image image)
        {
            Array<?> array = image.getData();
            if (array.elementInstanceOf(Int.class))
            {
                // for integer arrays, use range defined by type
                Int<?> sample = (Int<?>) array.sampleElement();
                double minVal = sample.typeMin().value();
                double maxVal = sample.typeMax().value();
                image.displaySettings.displayRange = new double[] { minVal, maxVal};
            }
            else
            {
                // default value range for floating point values
                image.displaySettings.displayRange = new double[] { 0.0, 1.0};
            }
        }

        @Override
        public String toString()
        {
            return "Intensity";
        }
    };


    /**
     * Distance image type, corresponding to data with scalar positive values.
     * For floating point values, NaN values are considered as background.
     */
    public final static ImageType DISTANCE = new ImageType()
    {
        @Override
        public BufferedImage createAwtImage(Image image)
        {
            // Check adequacy of array type with image type
            Array<?> array = image.getData();
            if (array.ndims() != 2)
            {
                throw new RuntimeException("Requires an image with array dimensionality equal to 2");
            }
            if (!array.elementInstanceOf(Scalar.class))
            {
                throw new RuntimeException("Distance maps requires images containing an array of Scalars");
            }
            @SuppressWarnings({ "unchecked", "rawtypes" })
            ScalarArray2D<?> array2d = ScalarArray2D.wrapScalar2d(ScalarArray.wrap((Array<Scalar>) array));
            
            // Computes the color model from image LUT, creating a default one if necessary
            DisplaySettings settings = image.getDisplaySettings();
            ColorMap cmap = getColorMap(settings, ColorMaps.JET);
            IndexColorModel cm = createIndexColorModel(cmap, settings.getBackgroundColor());  
    
            // Create the AWT image
            int sizeX = array.size(0);
            int sizeY = array.size(1);
            BufferedImage bufImg = new BufferedImage(sizeX, sizeY, BufferedImage.TYPE_BYTE_INDEXED, cm);
           
            // Populate the raster
            WritableRaster raster = bufImg.getRaster();
            double distMax = settings.displayRange[1];
            for (int y = 0; y < sizeY; y++)
            {
                for (int x = 0; x < sizeX; x++)
                {
                    double value = array2d.getValue(x, y);
                    int index = (value == 0) ? 0 : (int) Math.floor((value * 254 / (distMax+0.001)) + 1);
                    raster.setSample(x, y, 0, index);
                }
            }
    
            return bufImg;
        }
        
        @Override
        public boolean isCompatibleWith(Array<?> array)
        {
            return Scalar.class.isAssignableFrom(array.elementClass());
        }

        @Override
        public void setupCalibration(Image image)
        {
            image.calibration.channelAxis = new CategoricalAxis("Distance", new String[] { "Distance" });
        }
        
        @Override
        public void setupDisplaySettings(Image image)
        {
            DisplaySettings settings = image.getDisplaySettings();
            
            // updates display range
            settings.displayRange = new double[] {0.0, 255.0};
            
            // compute JET lut by default
            settings.setColorMap(ColorMaps.JET.createColorMap(255));
            settings.setBackgroundColor(RGB8.WHITE);
        }

        @Override
        public String toString()
        {
            return "Distance";
        }
    };

    /**
     * Image type with values that vary above and below zero. Examples are
     * deviations from a standard value, components of gradient vectors...
     * 
     * For floating point values, NaN values are considered as background.
     */
    public final static ImageType DIVERGING = new ImageType()
    {
        @Override
        public BufferedImage createAwtImage(Image image)
        {
            // Check adequacy of array type with image type
            Array<?> array = image.getData();
            if (array.ndims() != 2)
            {
                throw new RuntimeException("Requires an image with array dimensionality equal to 2");
            }
            // Check if the array contains scalar data
            if (!array.elementInstanceOf(Scalar.class))
            {
                throw new RuntimeException("Divergent images must contain scalar elements, not " + array.elementClass());
            }
            @SuppressWarnings({ "unchecked", "rawtypes" })
            ScalarArray2D<?> array2d = ScalarArray2D.wrapScalar2d(ScalarArray.wrap((Array<Scalar>) array));
            
            // extract LUT from image, or create one otherwise
            DisplaySettings settings = image.getDisplaySettings();
            ColorMap cmap = getColorMap(settings, ColorMaps.BLUE_WHITE_RED);

            // Computes the color model
            IndexColorModel cm = createIndexColorModel(cmap, settings.backgroundColor);
            
            // Create the AWT image
            int sizeX = array.size(0);
            int sizeY = array.size(1);
            BufferedImage bufImg = new BufferedImage(sizeX, sizeY, BufferedImage.TYPE_BYTE_INDEXED, cm);
           
            // Populate the raster
            WritableRaster raster = bufImg.getRaster();
            double v0 = settings.getDisplayRange()[0];
            double v1 = settings.getDisplayRange()[1];
            double range = (v1 - v0); 
            for (int y = 0; y < sizeY; y++)
            {
                for (int x = 0; x < sizeX; x++)
                {
                    double value = array2d.getValue(x, y);
                    int index = Double.isFinite(value) ? (int) Math.clamp((value - v0) * 255.0 / range, 0, 254) + 1 : 0;
                    raster.setSample(x, y, 0, index);
                }
            }

            return bufImg;
        }

        @Override
        public boolean isCompatibleWith(Array<?> array)
        {
            return Scalar.class.isAssignableFrom(array.elementClass());
        }

        @Override
        public void setupCalibration(Image image)
        {
            image.getCalibration().setChannelAxis(new CategoricalAxis("Value", new String[] { "Value" }));
        }

        @Override
        public void setupDisplaySettings(Image image)
        {
            DisplaySettings settings = image.getDisplaySettings();
            
            // updates display range
            Array<?> array = image.getData();
            if (array.elementInstanceOf(Int.class))
            {
                // for integer arrays, use range defined by type
                double maxVal = ((Int<?>) array.sampleElement()).typeMax().value();
                image.displaySettings.displayRange = new double[] { -maxVal, maxVal};
            }
            else
            {
                // default value range for floating point values
                image.displaySettings.displayRange = new double[] { 0.0, 1.0};
            }
            
            // compute JET lut by default
            settings.setColorMap(ColorMaps.BLUE_WHITE_RED.createColorMap(256));
            // Display NaN values as green.
            settings.setBackgroundColor(RGB8.GREEN);
        }

        @Override
        public String toString()
        {
            return "Value";
        }
    };

    /**
     * Image type containing angle values. Values range within a finite
     * interval, with a periodic or cyclic behavior: the minimal and maximal
     * bounds of the interval correspond to the same value.
     * 
     * For floating point values, NaN values are considered as background.
     */
    public final static ImageType ANGLE = new ImageType()
    {
        @Override
        public BufferedImage createAwtImage(Image image)
        {
            // Check adequacy of array type with image type
            Array<?> array = image.getData();
            if (array.ndims() != 2)
            {
                throw new RuntimeException("Requires an image with array dimensionality equal to 2");
            }
            // Check if the array contains scalar data
            if (!array.elementInstanceOf(Scalar.class))
            {
                throw new RuntimeException("Angle images must contain scalar elements, not " + array.elementClass());
            }
            @SuppressWarnings({ "unchecked", "rawtypes" })
            ScalarArray2D<?> array2d = ScalarArray2D.wrapScalar2d(ScalarArray.wrap((Array<Scalar>) array));
            
            // extract LUT from image, or create one otherwise
            DisplaySettings settings = image.getDisplaySettings();
            ColorMap cmap = getColorMap(settings, ColorMaps.HSV);
            IndexColorModel cm = createIndexColorModel(cmap, settings.backgroundColor);

            // Create the AWT image
            int sizeX = array.size(0);
            int sizeY = array.size(1);
            BufferedImage bufImg = new BufferedImage(sizeX, sizeY, BufferedImage.TYPE_BYTE_INDEXED, cm);
           
            // Populate the raster
            WritableRaster raster = bufImg.getRaster();
            double v0 = settings.getDisplayRange()[0];
            double v1 = settings.getDisplayRange()[1];
            double range = (v1 - v0); 
            for (int y = 0; y < sizeY; y++)
            {
                for (int x = 0; x < sizeX; x++)
                {
                    double value = array2d.getValue(x, y);
                    int index = Double.isFinite(value) ? (int) Math.clamp((value - v0) * 255.0 / range, 0, 254) + 1 : 0;
                    raster.setSample(x, y, 0, index);
                }
            }

            return bufImg;
        }

        @Override
        public boolean isCompatibleWith(Array<?> array)
        {
            return array.elementInstanceOf(Scalar.class);
        }

        @Override
        public void setupCalibration(Image image)
        {
            image.getCalibration().setChannelAxis(new CategoricalAxis("Value", new String[] { "Angle" }));
        }

        @Override
        public void setupDisplaySettings(Image image)
        {
            DisplaySettings settings = image.getDisplaySettings();
            
            // default value range for floating point values
            image.displaySettings.displayRange = new double[] { 0.0, 1.0};
            
            // compute HSV lut by default
            settings.setColorMap(ColorMaps.HSV.createColorMap(255));
            // Display NaN values as black.
            settings.setBackgroundColor(RGB8.BLACK);
        }

        @Override
        public String toString()
        {
            return "Value";
        }
    };

    /**
     * Binary image type, containing array of @code Binary} data type.
     * 
     * Represented with two colors, usually Red for foreground and white for
     * background.
     */
    public final static ImageType BINARY = new ImageType()
    {
        @Override
        public BufferedImage createAwtImage(Image image)
        {
            // Check adequacy of array type with image type
            Array<?> array = image.getData();
            checkDimensionalityIs2(array);
            if (array.elementClass() != Binary.class)
            {
                throw new RuntimeException("Binary images must refer to an array of Binary");
            }

            // ensure array is binary class
            BinaryArray2D binaryArray = BinaryArray2D.wrap(BinaryArray.wrap(array)); 

            RGB8 bgColor = RGB8.WHITE;
            RGB8 fgColor = RGB8.RED;

            // Computes the color model
            byte[] red = new byte[256];
            byte[] green = new byte[256];
            byte[] blue = new byte[256];
            red[0]      = (byte) (bgColor.red() * 255);
            green[0]    = (byte) (bgColor.green() * 255);
            blue[0]     = (byte) (bgColor.blue() * 255);
            red[255]    = (byte) (fgColor.red() * 255);
            green[255]  = (byte) (fgColor.green() * 255);
            blue[255]   = (byte) (fgColor.blue() * 255);
            IndexColorModel cm = new IndexColorModel(8, 256, red, green, blue);  

            int sizeX = array.size(0);
            int sizeY = array.size(1);

            // Create the AWT image
            int type = java.awt.image.BufferedImage.TYPE_BYTE_INDEXED ;
            BufferedImage bufImg = new BufferedImage(sizeX, sizeY, type, cm);

            // Populate the raster
            WritableRaster raster = bufImg.getRaster();
            for (int y = 0; y < sizeY; y++)
            {
                for (int x = 0; x < sizeX; x++)
                {
                    int value = binaryArray.getBoolean(x, y) ? 255 : 0;
                    raster.setSample(x, y, 0, value); 
                }
            }

            return bufImg;
        }
        
        @Override
        public boolean isCompatibleWith(Array<?> array)
        {
            return array.elementClass() == Binary.class;
        }

        @Override
        public void setupCalibration(Image image)
        {
            image.calibration.channelAxis = new CategoricalAxis("Value", new String[] { "Value" });
        }

        @Override
        public void setupDisplaySettings(Image image)
        {
            image.displaySettings.displayRange = new double[]{0, 1};
        }

        @Override
        public String toString()
        {
            return "Binary";
        }
    };
    
    /**
     * Label image type. Image data can be integers, of floating point values
     * restricted to integers.
     * 
     * Labels are represented with colors, using a cyclic colormap. The value 0
     * correspond to the background and is represented with a specific color.
     */
    public final static ImageType LABEL = new ImageType()
    {
        @Override
        public BufferedImage createAwtImage(Image image)
        {
            // Check adequacy of array type with image type
            Array<?> array = image.getData();
            checkDimensionalityIs2(array);
            if (!(array instanceof IntArray))
            {
                throw new RuntimeException("Label images assume inner array implements IntArray");
            }
            IntArray2D<?> intArray = IntArray2D.wrap((IntArray<?>) array);

            // extract LUT from image, or create one otherwise
            ColorMap cmap = getColorMap(image.getDisplaySettings(), ColorMaps.GLASBEY_DARK);

            // Computes the color model
            IndexColorModel cm = createIndexColorModel(cmap, image.getDisplaySettings().getBackgroundColor());  
            
            int sizeX = array.size(0);
            int sizeY = array.size(1);
            
            // Create the AWT image
            int type = java.awt.image.BufferedImage.TYPE_BYTE_INDEXED ;
            BufferedImage bufImg = new BufferedImage(sizeX, sizeY, type, cm);
            
            // Populate the raster
            WritableRaster raster = bufImg.getRaster();
            int nColors = cmap.size() - 1;
            for (int y = 0; y < sizeY; y++)
            {
                for (int x = 0; x < sizeX; x++)
                {
                    int index = intArray.getInt(x, y);
                    if (index > 0)
                    {
                        index = ((index - 1) % nColors) + 1;
                    }
                    raster.setSample(x, y, 0, index); 
                }
            }

            return bufImg;
        }
        
        @Override
        public boolean isCompatibleWith(Array<?> array)
        {
            return array instanceof IntArray;
        }

        @Override
        public void setupCalibration(Image image)
        {
            image.calibration.channelAxis = new CategoricalAxis("Label", new String[] { "Label" });
        }

        @Override
        public void setupDisplaySettings(Image image)
        {
            // check array type
            if (!(image.data instanceof IntArray))
            {
                throw new RuntimeException("Label images require int array for data");
            }
        
            image.displaySettings.displayRange = new double[]{0, 255};
            
            // default display of label maps: Glasbey DARK LUT and white background
            image.displaySettings.backgroundColor = RGB8.WHITE;
            ColorMap colorMap = ColorMaps.GLASBEY_DARK.createColorMap(255);
            image.displaySettings.colorMap = colorMap;
        }

        @Override
        public String toString()
        {
            return "Label";
        }
    };

    /**
     * Color image type, usually containing either RGB8 or RGB16 data.
     */
    public final static ImageType COLOR = new ImageType()
    {
        @Override
        public BufferedImage createAwtImage(Image image)
        {
            // Check adequacy of array type with image type
            Array<?> array = image.getData();
            checkDimensionalityIs2(array);
            // Check if the array contains RGB8 data
            if (array.elementClass() == RGB8.class)
            {
                 return createAwtImageRGB8(RGB8Array.wrap(array));
            }
            
            // convert RBG16 image to AWT image, using display range
            if (array.elementClass() == RGB16.class)
            {
                double[] displayRange = image.getDisplaySettings().getDisplayRange();
                return createAwtImageRGB16(RGB16Array.wrap(array), displayRange);
            }
            
            throw new RuntimeException("Could not process color image with array of class " + array.getClass().getName());
        }
        
        public static final java.awt.image.BufferedImage createAwtImageRGB8(RGB8Array array)
        {
            // retrieve array size
            int sizeX = array.size(0);
            int sizeY = array.size(1);
            
            BufferedImage bufImg = new BufferedImage(sizeX, sizeY, BufferedImage.TYPE_INT_RGB);
            WritableRaster raster = bufImg.getRaster();
            
            int[] pos = new int[2];
            for (int y = 0; y < sizeY; y++)
            {
                pos[1] = y;
                for (int x = 0; x < sizeX; x++)
                {
                    pos[0] = x;
                    RGB8 rgb = array.get(pos);
                    for (int c = 0; c < 3; c++)
                    {
                        raster.setSample(x, y, c, rgb.getSample(c));
                    }
                }
            }
            
            return bufImg;
        }

        /**
         * Converts the RGB16 array into an instance of BufferedImage, by converting all
         * color components into 0 and 255, taking into account the specified display
         * range.
         * 
         * @param array        the array to convert, only the first two dimensions are
         *                     processed.
         * @param displayRange the values that will be mapped to 0 and 255 in each
         *                     channel.
         * @return an instance of BufferedImage that can be easily displayed.
         */
        private static final java.awt.image.BufferedImage createAwtImageRGB16(RGB16Array array, double displayRange[])
        {
            // compute color adjustment factor
            if (displayRange.length < 2)
            {
                throw new IllegalArgumentException("Display range must have two elements");
            }
            double v0 = displayRange[0];
            double k = 255.0 / (displayRange[1] - v0);
     
            // retrieve array size
            int sizeX = array.size(0);
            int sizeY = array.size(1);
            
            // allocate memory for result AWT image
            BufferedImage bufImg = new BufferedImage(sizeX, sizeY, BufferedImage.TYPE_INT_RGB);
            WritableRaster raster = bufImg.getRaster();
            
            // prepare for iteration
            int[] pos = new int[2];
            int[] samples = new int[3];
            
            // iterate over positions within array
            for (int y = 0; y < sizeY; y++)
            {
                pos[1] = y;
                for (int x = 0; x < sizeX; x++)
                {
                    pos[0] = x;
                    array.getSamples(pos, samples);

                    // process each channel of current pixel
                    for (int c = 0; c < 3; c++)
                    {
                        int v = (int) Math.min(Math.max((samples[c] - v0) * k, 0), 255);
                        raster.setSample(x, y, c, v);
                    }
                }
            }
            
            return bufImg;
        }
        
        @Override
        public boolean isCompatibleWith(Array<?> array)
        {
            Class<?> dataClass = array.elementClass();
            return dataClass == RGB8.class || dataClass == RGB16.class;
        }

        @Override
        public void setupCalibration(Image image)
        {
            // update calibration
            String[] channelNames = new String[]{"Red", "Green", "Blue"};
            image.calibration.channelAxis = new CategoricalAxis("Channels", channelNames);
        }
        
        @Override
        public String toString()
        {
            return "Color";
        }

        @Override
        public void setupDisplaySettings(Image image)
        {
            // For color images, display range is applied to each channel identically.
            if (image.data.elementClass() == RGB8.class)
            {
                // (in theory not used)
                image.displaySettings.displayRange = new double[] { 0, 255 };
            }
            else if (image.data.elementClass() == RGB16.class)
            {
                // can be later adjusted
                image.displaySettings.displayRange = new double[] { 0, 65535 };
            }
        }
    };
    
    /**
     * Complex image type, composed of two components (real and imaginary).
     * Represented with the module if the complex values.
     */
    public final static ImageType COMPLEX = new ImageType()
    {
        @Override
        public BufferedImage createAwtImage(Image image)
        {
            // Check adequacy of array type with image type
            Array<?> array = image.getData();
            checkDimensionalityIs2(array);

            // Check if the array contains Vector data
            if (!array.elementInstanceOf(Vector.class)) 
            { 
                throw new RuntimeException("Vector images must refer to a VectorArray");
            }
            @SuppressWarnings({ "unchecked", "rawtypes" })
            VectorArray vectorArray = VectorArray.wrap((Array<Vector>) array); 
            ScalarArray2D<?> norm = ScalarArray2D.wrapScalar2d(VectorArray.norm(vectorArray));
            
            return createAwtImage_scalar(norm, image.getDisplaySettings());
        }
        
        @Override
        public boolean isCompatibleWith(Array<?> array)
        {
            return array.elementInstanceOf(Vector.class); 
        }

        @Override
        public void setupCalibration(Image image)
        {
            // update calibration
            String[] channelNames = new String[]{"Real", "Imag"};
            image.calibration.channelAxis = new CategoricalAxis("Parts", channelNames);
        }
        
        @Override
        public void setupDisplaySettings(Image image)
        {
            image.displaySettings.displayRange = new double[] { 0.0, 1.0 };
        }
        
        @Override
        public String toString()
        {
            return "Complex";
        }
    };

    /**
     * Gradient image type, containing values with Vector type. The difference
     * with the vector type is the initialization of the channel names.
     * 
     * Represented with the norm of the vectors.
     */
    public final static ImageType GRADIENT = new ImageType()
    {
        @Override
        public BufferedImage createAwtImage(Image image)
        {
            // Check adequacy of array type with image type
            Array<?> array = image.getData();
            checkDimensionalityIs2(array);
            
            // Check if the array contains Vector data
            if (!array.elementInstanceOf(Vector.class)) 
            { 
                throw new RuntimeException("Vector images must refer to a VectorArray");
            }
            @SuppressWarnings({ "unchecked", "rawtypes" })
            VectorArray vectorArray = VectorArray.wrap((Array<Vector>) array); 
            
            ScalarArray2D<?> norm = ScalarArray2D.wrapScalar2d(VectorArray.norm(vectorArray));
            return createAwtImage_scalar(norm, image.getDisplaySettings());
        }
        
        @Override
        public boolean isCompatibleWith(Array<?> array)
        {
            return array.elementInstanceOf(Vector.class); 
        }

        @Override
        public void setupCalibration(Image image)
        {
            // check image data type
            Array<?> array = image.getData();
            if (!array.elementInstanceOf(Vector.class)) 
            { 
                throw new RuntimeException("Vector images must refer to a VectorArray");
            }
            
            // compute channel names
            @SuppressWarnings("rawtypes")
            int nChannels = ((Vector) array.sampleElement()).size();
            String[] channelNames = buildChannelNames(nChannels, "G%%0%dd");
            
            // update calibration
            image.calibration.channelAxis = new CategoricalAxis("Dimensions", channelNames);
        }
        
        @Override
        public void setupDisplaySettings(Image image)
        {
            image.displaySettings.displayRange = new double[] { 0.0, 1.0 };
        }
        
        @Override
        public String toString()
        {
            return "Gradient";
        }
    };

    /**
     * Gradient image type, containing values with Vector type.
     * 
     * Represented with the norm of the vectors.
     */
    public final static ImageType VECTOR = new ImageType()
    {
        @Override
        public BufferedImage createAwtImage(Image image)
        {
            // Check adequacy of array type with image type
            Array<?> array = image.getData();
            checkDimensionalityIs2(array);
            // Check if the array contains Vector data
            if (!array.elementInstanceOf(Vector.class)) 
            {
                throw new RuntimeException("Vector images must refer to a VectorArray");
            }
            @SuppressWarnings({ "unchecked", "rawtypes" })
            VectorArray vectorArray = VectorArray.wrap((Array<Vector>) array); 

            ScalarArray2D<?> norm = ScalarArray2D.wrapScalar2d(VectorArray.norm(vectorArray));
            return createAwtImage_scalar(norm, image.getDisplaySettings());
        }
        
        @Override
        public void setupDisplaySettings(Image image)
        {
            image.displaySettings.displayRange = new double[] { 0.0, 1.0 };
        }
        
        @Override
        public boolean isCompatibleWith(Array<?> array)
        {
            return array.elementInstanceOf(Vector.class); 
        }

        @Override
        public void setupCalibration(Image image)
        {
            // check image data type
            Array<?> array = image.getData();
            if (!array.elementInstanceOf(Vector.class))
            {
                throw new RuntimeException("Image to calibrate must refer to an array of Vector");
            }
            
            // compute channel names
            int nChannels = ((Vector<?,?>) array.sampleElement()).size();
            String[] channelNames = buildChannelNames(nChannels, "C%%0%dd");
            
            // update calibration
            image.calibration.channelAxis = new CategoricalAxis("Channels", channelNames);
        }
        
        @Override
        public String toString()
        {
            return "Vector";
        }
    };
    
    /**
     * An Unknown image type.
     */
    public final static ImageType UNKNOWN = new ImageType()
    {
        @Override
        public BufferedImage createAwtImage(Image image)
        {
            // Check adequacy of array type with image type
            Array<?> array = image.getData();
            checkDimensionalityIs2(array);
            
            // Computes default color model
            ColorMap lut = ColorMaps.GRAY.createColorMap(256);
            IndexColorModel cm = createIndexColorModel(lut);
            
            // Create the AWT image
            int sizeX = array.size(0);
            int sizeY = array.size(1);
            BufferedImage bufImg = new BufferedImage(sizeX, sizeY, BufferedImage.TYPE_BYTE_INDEXED, cm);

            // Populate the raster with value 0
            WritableRaster raster = bufImg.getRaster();
            for (int y = 0; y < sizeY; y++)
            {
                for (int x = 0; x < sizeX; x++)
                {
                    raster.setSample(x, y, 0, 0); 
                }
            }

            return bufImg;
        }

        @Override
        public boolean isCompatibleWith(Array<?> array)
        {
            return true;
        }

        @Override
        public void setupCalibration(Image image)
        {
        }
        
        @Override
        public void setupDisplaySettings(Image image)
        {
        }
        
        @Override
        public String toString()
        {
            return "Unknown";
        }
    };
    
        
    // =============================================================
    // Declaration of interface methods

    /**
     * Converts the input (2D) image into an instance of AWT BufferedImage that
     * can be easily displayed. The type and representation of the raster are
     * managed by ImageType specializations.
     * 
     * @param image
     *            the image to convert (must have dimensionality 2).
     * @return an instance of BufferedImage the same size as the input image.
     */
    public java.awt.image.BufferedImage createAwtImage(Image image);
    
    /**
     * Checks if the array specified as parameter is compatible with this image
     * type.
     * 
     * @param array
     *            an array containing image data
     * @return true if the array class is compatible with this image type.
     */
    public boolean isCompatibleWith(Array<?> array);
    
    /**
     * Updates the image calibration from array size and data type. This
     * method is intended to be called during initialization of Image class.
     * Updates some settings such as channel names.
     * 
     * @param image
     *            the image to calibrate
     */
    public void setupCalibration(Image image);
    
    /**
     * Setup some default settings for the display of the image. Could iterate
     * over image values to determine value range.
     * 
     * @param image the image whose display settings need update
     */
    public void setupDisplaySettings(Image image);
    
    
    // =============================================================
    // Static utility methods

    private static void checkDimensionalityIs2(Array<?> array)
    {
        if (array.ndims() != 2)
        {
            throw new RuntimeException("Requires an image with array dimensionality equal to 2");
        }
    }
    
    /**
     * Creates an array of {@code String} describing channel names, based on the
     * number of channels and a string pattern. The base String pattern is
     * intended to be combined with channel name to generate a valid string
     * pattern. For example, the base pattern {@code "C%%0%dd"} is a valid
     * pattern, as it may generate "secondary" patterns {@code "C%02d"} or
     * {@code "C%03d"}, depending on the number of channels.
     * 
     * 
     * @param nChannels
     *            the number of channels
     * @param basePattern
     *            the string pattern used to build the pattern for channel
     *            names, such as {@code "C%%0%dd"} or {@code "channel-%%0%dd"}
     * @return an array of channel names
     */
    private static  String[] buildChannelNames(int nChannels, String basePattern)
    {
        int nDigits = (int) Math.ceil(Math.log10(nChannels));
        String pattern = String.format(basePattern, nDigits);
        return IntStream.range(0, nChannels)
                .mapToObj(c -> String.format(pattern, c))
                .toArray(String[]::new);
    }
    
    /**
     * Factorization of the method used by various intensity images types. Also
     * used by vector image after computation of norm. Uses a special processing
     * to associated non-finite values with first color in the colormap.
     * 
     * @param array
     *            the image to convert
     * @param settings
     *            the display settings containing display range and colormap
     * @return and instance of AWT BufferedImage that can be displayed
     */
    private static BufferedImage createAwtImage_scalar(ScalarArray2D<?> array, DisplaySettings settings)
    {
        // extract LUT from settings, or create one otherwise
        ColorMap lut = getColorMap(settings, ColorMaps.GRAY);

        // Computes the color model
        IndexColorModel cm = createIndexColorModel(lut);  

        // scalar images use display range and current LUT
        double[] displayRange = settings.getDisplayRange();

        // compute slope for intensity conversions
        double extent = displayRange[1] - displayRange[0];

        // Create the AWT image
        int sizeX = array.size(0);
        int sizeY = array.size(1);
        BufferedImage bufImg = new BufferedImage(sizeX, sizeY, BufferedImage.TYPE_BYTE_INDEXED, cm);

        // Populate the raster
        WritableRaster raster = bufImg.getRaster();
        for (int y = 0; y < sizeY; y++)
        {
            for (int x = 0; x < sizeX; x++)
            {
                double value = array.getValue(x, y);
                if (Double.isFinite(value))
                {
                    int index = (int) Math.min(Math.max(255 * (value - displayRange[0]) / extent, 0), 255);
                    raster.setSample(x, y, 0, index); 
                }
            }
        }

        return bufImg;
    }

    /**
     * Returns the colormap associated to the specified display settings, or
     * create a new one if the colormap is null.
     * 
     * @param settings
     *            the display settings to retrieve the colormap from
     * @param defaultColorMap
     *            the factory used to create a default colormap
     * @return a valid colormap
     */
    private static ColorMap getColorMap(DisplaySettings settings, ColorMapFactory defaultColorMap)
    {
        ColorMap lut = settings.getColorMap();
        return lut != null ? lut : defaultColorMap.createColorMap(256);
    }
    
    /**
     * Convert the specified colormap into an IndexColorModel.
     * 
     * @param colormap the colormap as 256 array of 3 components
     * @return the corresponding IndexColorModel
     */
    private static IndexColorModel createIndexColorModel(ColorMap colormap)
    {
        // Computes the color model
        byte[] red = new byte[256];
        byte[] green = new byte[256];
        byte[] blue = new byte[256];
        int nColors = colormap.size();
        for(int i = 0; i < 256; i++) 
        {
            Color color = colormap.getColor(i % nColors);
            red[i]      = (byte) (color.red() * 255);
            green[i]    = (byte) (color.green() * 255);
            blue[i]     = (byte) (color.blue() * 255);
        }
        IndexColorModel cm = new IndexColorModel(8, 256, red, green, blue);  
        return cm;
    }
    
    /**
     * Convert the colormap given as N-by-3 array into an IndexColorModel.
     * 
     * @param colormap the colormap instance
     * @param background the background color
     * @return the corresponding IndexColorModel, with 256 colors max.
     */
    private static IndexColorModel createIndexColorModel(ColorMap colormap, Color background)
    {
        // allocate color components arrays
        byte[] red = new byte[256];
        byte[] green = new byte[256];
        byte[] blue = new byte[256];

        // first color corresponds to background
        red[0] = (byte) (background.red() * 255);
        green[0] = (byte) (background.green() * 255);
        blue[0] = (byte) (background.blue() * 255);

        // convert colormap colors
        int nColors = Math.min(colormap.size(), 255);
        for(int i = 0; i < nColors; i++) 
        {
            Color color = colormap.getColor(i);
            red[i+1]    = (byte) (color.red() * 255);
            green[i+1]  = (byte) (color.green() * 255);
            blue[i+1]   = (byte) (color.blue() * 255);
        }
        IndexColorModel cm = new IndexColorModel(8, 256, red, green, blue);  
        return cm;
    }
}
