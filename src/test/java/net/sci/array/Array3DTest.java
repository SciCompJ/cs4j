/**
 * 
 */
package net.sci.array;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

import org.junit.Test;

import net.sci.array.impl.BufferedGenericArrayND;
import net.sci.array.numeric.UInt8;
import net.sci.array.numeric.UInt8Array;
import net.sci.array.numeric.UInt8Array2D;
import net.sci.array.numeric.UInt8Array3D;

/**
 * @author dlegland
 *
 */
public class Array3DTest
{
    @Test
    public final void test_newInstance_StringArray()
    {
        Array3D<String> array = Array3D.create(5, 4, 3, "");
        
        Array<String> tmp = array.newInstance(new int[]{5, 4, 3});
        assertNotNull(tmp);
    }

    /**
     * Test method for {@link net.sci.array.Array3D#fill(net.sci.array.numeric.TriFunction)}.
     */
    @Test
    public final void test_fill_TriFunction_StringArray()
    {
        Array3D<String> array = Array3D.create(5, 4, 3, "");
        String[] digits = {"A", "B", "C", "D", "E", "F"};  
        
        array.fill((x,y,z) -> digits[z] + digits[y] + digits[x]);
        
        assertEquals(array.get(0, 0, 0), "AAA");
        assertEquals(array.get(4, 3, 2), "CDE");
    }
    
    /**
     * Test method for {@link net.sci.array.Array3D#setSlice(int, net.sci.array.Array2D)}.
     */
    @Test
    public final void test_setSlice_ArrayOfString()
    {
        Array3D<String> array = Array3D.create(5, 4, 3, "");
        String[] digits = {"A", "B", "C", "D", "E", "F"};  
        array.fill((x,y,z) -> digits[z] + digits[y] + digits[x]);
        
        Array2D<String> slice = Array2D.create(5, 4, "");
        slice.fill("ZZZ");
        
        array.setSlice(1, slice);
        
        // out of slice
        assertEquals("AAA", array.get(0, 0, 0));
        assertEquals("CDE", array.get(4, 3, 2));
        
        // within slice
        assertEquals("ZZZ", array.get(0, 0, 1));
        assertEquals("ZZZ", array.get(4, 0, 1));
        assertEquals("ZZZ", array.get(0, 3, 1));
        assertEquals("ZZZ", array.get(4, 3, 1));
    }

    /**
     * Test method for {@link net.sci.array.Array2D#wrap(net.sci.array.Array)}.
     */
    @Test
    public final void test_wrap_3D()
    {
        Array<UInt8> array = UInt8Array.create(new int[]{5, 4, 3});
        array.fill(pos -> new UInt8(pos[2] * 100 + pos[1] * 10 + pos[0]));
        
        Array3D<UInt8> res = Array3D.wrap(array);
        assertEquals(5, res.size(0));
        assertEquals(4, res.size(1));
        assertEquals(3, res.size(2));
        
        assertEquals(new UInt8(234), res.get(4, 3, 2));
    }
    
    /**
     * Test method for {@link net.sci.array.Array3D#wrap(net.sci.array.Array)}.
     */
    @Test
    public final void test_wrap_StringArray_3D()
    {
        int[] dims = new int[]{5, 4, 3};
        ArrayND<String> array = new BufferedGenericArrayND<String>(dims, "");
        String[] digits = {"A", "B", "C", "D", "E", "F"};  
        array.fill(pos -> digits[pos[2]] + digits[pos[1]] + digits[pos[0]]);
        
        Array3D<String> res = Array3D.wrap(array);
        assertEquals(5, res.size(0));
        assertEquals(4, res.size(1));
        assertEquals(3, res.size(2));
        
        assertEquals("CDE", res.get(new int[] { 4, 3, 2 }));
    }
    
    /**
     * Test method for {@link net.sci.array.Array3D#wrap(net.sci.array.Array)}.
     */
    @Test
    public final void test_wrap_duplicate_StringArray_3D()
    {
        int[] dims = new int[]{5, 4, 3};
        ArrayND<String> array = new BufferedGenericArrayND<String>(dims, "");
        String[] digits = {"A", "B", "C", "D", "E", "F"};  
        array.fill(pos -> digits[pos[2]] + digits[pos[1]] + digits[pos[0]]);
        
        Array3D<String> res = Array3D.wrap(array).duplicate();
        assertEquals(5, res.size(0));
        assertEquals(4, res.size(1));
        assertEquals(3, res.size(2));
        
        assertEquals("CDE", res.get(new int[] { 4, 3, 2 }));
    }
    

    
    /**
     * Test method for {@link net.sci.array.Array2D#wrap(net.sci.array.Array)}.
     */
    @Test
    public final void test_wrap_duplicate_3D()
    {
        Array<UInt8> array = UInt8Array.create(new int[]{5, 4, 3});
        array.fill(pos -> new UInt8(pos[2] * 100 + pos[1] * 10 + pos[0]));
        
        Array3D<UInt8> res = Array3D.wrap(array).duplicate();
        assertEquals(5, res.size(0));
        assertEquals(4, res.size(1));
        assertEquals(3, res.size(2));
        
        assertEquals(new UInt8(234), res.get(4, 3, 2));
    }
    
    /**
     * Test method for {@link net.sci.array.Array3D#setSlice(int, net.sci.array.Array2D)}.
     */
    @Test
    public final void test_setSlice_UInt8Array()
    {
        UInt8Array3D array = UInt8Array3D.create(10, 8, 6);
        array.fillInts((x,y,z) -> (x+y+z));
        UInt8Array2D slice = UInt8Array2D.create(10, 8);
        slice.fillInts((x,y) -> (y*10 + x));
        
        array.setSlice(3, slice);
        
        // out of slice
        assertEquals( 0, array.getInt(0,0,0));
        assertEquals(21, array.getInt(9, 7, 5));
        
        // within slice
        assertEquals( 0, array.getInt(0, 0, 3));
        assertEquals( 9, array.getInt(9, 0, 3));
        assertEquals(70, array.getInt(0, 7, 3));
        assertEquals(79, array.getInt(9, 7, 3));
    }


}
