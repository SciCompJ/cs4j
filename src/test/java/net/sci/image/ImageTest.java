/**
 * 
 */
package net.sci.image;

import static org.junit.Assert.*;

import org.junit.Test;

import net.sci.array.numeric.Float32VectorArray2D;
import net.sci.axis.CategoricalAxis;

/**
 * 
 */
public class ImageTest
{

    /**
     * Test method for {@link net.sci.image.Image#Image(net.sci.array.Array, net.sci.image.Image)}.
     */
    @Test
    public final void test_Image_fromImage_copyChannelCalibration()
    {
        Float32VectorArray2D array = Float32VectorArray2D.create(30, 20, 4);
        Image image = new Image(array);
        
        String[] names = new String[] {"vect1", "vect2", "vect3", "vect4"};
        for (int i = 0; i < names.length; i++)
        {
            image.getCalibration().getChannelAxis().setItemName(i, names[i]);
        }
        
        Image dup = new Image(array.duplicate(), image);
        
        // check that channel axis have same channel names
        CategoricalAxis channelAxis = dup.getCalibration().getChannelAxis();
        assertEquals(names.length, channelAxis.length());
        assertEquals(names[0], channelAxis.itemName(0));
        assertEquals(names[1], channelAxis.itemName(1));
        assertEquals(names[2], channelAxis.itemName(2));
        assertEquals(names[3], channelAxis.itemName(3));
    }

}
