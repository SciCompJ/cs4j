/**
 * 
 */
package net.sci.image.segmentation;

import static org.junit.Assert.*;

import org.junit.Test;

import net.sci.array.binary.BinaryArray;
import net.sci.array.binary.BinaryArray2D;
import net.sci.array.binary.BinaryArray3D;
import net.sci.array.numeric.Float32Array2D;
import net.sci.array.numeric.Float32Array3D;

/**
 * 
 */
public class ValueThresholdTest
{
    /**
     * Test method for {@link net.sci.image.segmentation.ValueThreshold#processScalar(net.sci.array.numeric.ScalarArray)}.
     */
    @Test
    public final void test_processScalar_scalar2d()
    {
        Float32Array2D array = Float32Array2D.create(10, 8);
        array.fillValues((x, y) -> y * 10.0 + x);
        
        ValueThreshold op = new ValueThreshold(40);
        BinaryArray res = op.processScalar(array);
        
        assertEquals(2, res.ndims());
        BinaryArray2D res2d = BinaryArray2D.wrap(res); 
        assertFalse(res2d.getBoolean(0, 0));
        assertFalse(res2d.getBoolean(9, 0));
        assertTrue(res2d.getBoolean(0, 7));
        assertTrue(res2d.getBoolean(9, 7));
        assertTrue(res2d.getBoolean(5, 4));
    }

    /**
     * Test method for {@link net.sci.image.segmentation.ValueThreshold#processScalar(net.sci.array.numeric.ScalarArray)}.
     */
    @Test
    public final void test_processScalar_scalar3d()
    {
        Float32Array3D array = Float32Array3D.create(10, 8, 6);
        array.fillValues((x, y, z) -> z * 600.0 + y * 10.0 + x);
        
        ValueThreshold op = new ValueThreshold(300);
        BinaryArray res = op.processScalar(array);
        
        assertEquals(3, res.ndims());
        BinaryArray3D res3d = BinaryArray3D.wrap(res); 
        assertFalse(res3d.getBoolean(0, 0, 0));
        assertFalse(res3d.getBoolean(9, 0, 0));
        assertFalse(res3d.getBoolean(0, 7, 0));
        assertFalse(res3d.getBoolean(9, 7, 0));
        assertTrue(res3d.getBoolean(0, 0, 5));
        assertTrue(res3d.getBoolean(9, 0, 5));
        assertTrue(res3d.getBoolean(0, 7, 5));
        assertTrue(res3d.getBoolean(9, 7, 5));
        assertTrue(res3d.getBoolean(5, 4, 3));
    }

}
