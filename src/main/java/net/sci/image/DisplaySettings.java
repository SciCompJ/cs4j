/**
 * 
 */
package net.sci.image;

import net.sci.array.color.Color;
import net.sci.array.color.ColorMap;
import net.sci.array.color.RGB8;

/**
 * Encapsulates information necessary for representing and interpreting
 * intensity values.
 * 
 * @author dlegland
 *
 */
public class DisplaySettings
{
    // =============================================================
    // Class fields

    /**
     * The min and max displayable values of scalar images. Default is [0, 255].
     * 
     * Can be used for color images as well. In that case, display range is applied
     * to each channel identically.
     */
    double[] displayRange = new double[]{0, 255};

    /**
     * For multi-channel images, can store the min and max displayable values
     * for each channel. If set to {@code null}, uses the global
     * {@code displayRange} for all channels.
     */
    double[][] channelDisplayRanges = null;
    
    /**
     * The color map for representing grayscale/intensity images, or label images. 
     */
    ColorMap colorMap = null;
    
    /**
     * The background color used to represent label or binary images.
     */
    Color backgroundColor = RGB8.BLACK;
    

    // =============================================================
    // Constructor

    /**
     * Empty constructor.
     */
    public DisplaySettings()
    {
    }
    
    
    // =============================================================
    // Accessor and modifiers

    /**
     * Returns the range of values used for displaying this image.
     * 
     * @return an array containing the min and max values to display as black an
     *         white.
     */
    public double[] getDisplayRange()
    {
        return displayRange;
    }

    /**
     * Sets the display range used to render scalar values.
     * 
     * @param displayRange
     *            the range of values that will be mapped to the min and max
     *            colors.
     */
    public void setDisplayRange(double[] displayRange)
    {
        this.displayRange = displayRange;
    }

    /**
     * Retrieves the display ranges associated to each channel of the
     * (multi-channel) image, or null if the display ranges have not been set.
     * 
     * @return the display ranges associated to each channel of the
     *         (multi-channel) image.
     */
    public double[][] getDisplayRanges()
    {
        return channelDisplayRanges;
    }

    /**
     * Returns the display range associated to the specified channel index. If
     * the channel display ranges are not specified, returns the global display
     * range.
     * 
     * @param channelIndex
     *            the index of the channel to display
     * @return the display range associated to the specified channel
     */
    public double[] getDisplayRange(int channelIndex)
    {
        return channelDisplayRanges != null ? channelDisplayRanges[channelIndex] : displayRange;
    }

    /**
     * Sets the display ranges associated to each channel of the multi-channel
     * image. Should be a nChannels-by-2 array of double, or {@code null} to
     * reset display range of each channel to the global {@code displayRange}
     * value.
     * 
     * @param displayRange
     *            the display ranges associated to each channel, as a
     *            nChannels-by-2 array of double
     */
    public void setDisplayRanges(double[][] displayRange)
    {
        this.channelDisplayRanges = displayRange;
    }
    
    /**
     * Sets the display ranges associated to the specified channel of the
     * multi-channel image.
     * 
     * @param channelIndex
     *            the index of the channel to update
     * @param displayRange
     *            the display ranges associated to each channel, as an array of
     *            double with two elements
     * @throws RuntimeException
     *             if the inner field {@code channelDisplayRanges} is not
     *             initialized or is too small
     */
    public void setDisplayRange(int channelIndex, double[] displayRange)
    {
        if (channelDisplayRanges == null) throw new RuntimeException("Display range of channels must have been initialized");
        if (channelDisplayRanges.length <= channelIndex) throw new RuntimeException("Channel index larger than size of display range array: " + channelIndex);
        this.channelDisplayRanges[channelIndex] = displayRange;
    }
    
    public ColorMap getColorMap()
    {
        return this.colorMap;
    }
    
    /**
     * Sets the color map of this {@code DisplaySettings}.
     * 
     * @param map
     *            the ColorMap to set
     */
    public void setColorMap(ColorMap map)
    {
        this.colorMap = map;
    }
    
    /**
     * Returns the background color of this {@code DisplaySettings}. The
     * background color can be used to render binary images, label map images,
     * or {@code NaN} values of intensity images.
     * 
     * @return the backgroundColor
     */
    public Color getBackgroundColor()
    {
        return backgroundColor;
    }

    /**
     * Sets the background color of this {@code DisplaySettings}.
     * 
     * @param backgroundColor
     *            the backgroundColor to set
     */
    public void setBackgroundColor(Color backgroundColor)
    {
        this.backgroundColor = backgroundColor;
    }

    
    // =============================================================
    // Methods
    
    /**
     * Duplicates these display settings
     * 
     * @return a new instance of {@code DisplaySettings} with same values
     */
    public DisplaySettings duplicate()
    {
        DisplaySettings result = new DisplaySettings();
        result.displayRange = new double[] {this.displayRange[0], this.displayRange[1]};
        result.channelDisplayRanges = null;
        if (this.channelDisplayRanges != null)
        {
            int nc = this.channelDisplayRanges.length;
            double[][] cdr = new double[nc][2];
            for (int c = 0; c < nc; c++)
            {
                cdr[c][0] = this.channelDisplayRanges[c][0];
                cdr[c][1] = this.channelDisplayRanges[c][1];
            }
            result.channelDisplayRanges = cdr;
        }
        result.colorMap = this.colorMap; 
        result.backgroundColor = this.backgroundColor;
        return result;
    }

}
