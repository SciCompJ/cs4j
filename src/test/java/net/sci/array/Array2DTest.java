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

/**
 * @author dlegland
 *
 */
public class Array2DTest
{
    @Test
    public final void testNewInstance_String()
    {
        Array2D<String> array = Array2D.create(5, 4, "");
        
        Array<String> tmp = array.newInstance(new int[]{5, 4});
        assertNotNull(tmp);
    }
    
	/**
	 * Test method for {@link net.sci.array.Array2D#wrap(net.sci.array.Array)}.
	 */
	@Test
	public final void test_wrap_2D()
	{
		Array<UInt8> array = UInt8Array.create(new int[]{5, 4});
        array.fill(pos -> new UInt8(pos[1] * 10 + pos[0]));
		
		Array2D<UInt8> res = Array2D.wrap(array);
		assertEquals(5, res.size(0));
		assertEquals(4, res.size(1));
		
		assertEquals(new UInt8(34), res.get(4, 3));
	}

    /**
     * Test method for {@link net.sci.array.Array2D#wrap(net.sci.array.Array)}.
     */
    @Test
    public final void test_wrap_duplicate_2D()
    {
        Array<UInt8> array = UInt8Array.create(new int[]{5, 4});
        array.fill(pos -> new UInt8(pos[1] * 10 + pos[0]));
        
        Array2D<UInt8> res = Array2D.wrap(array).duplicate();
        assertEquals(5, res.size(0));
        assertEquals(4, res.size(1));
        
        assertEquals(new UInt8(34), res.get(4, 3));
    }

    /**
     * Test method for {@link net.sci.array.Array3D#wrap(net.sci.array.Array)}.
     */
    @Test
    public final void test_wrap_StringArray_2D()
    {
        int[] dims = new int[]{5, 4};
        ArrayND<String> array = new BufferedGenericArrayND<String>(dims, "");
        String[] digits = {"A", "B", "C", "D", "E", "F"};  
        array.fill(pos -> digits[pos[1]] + digits[pos[0]]);
        
        Array2D<String> res = Array2D.wrap(array);
        assertEquals(5, res.size(0));
        assertEquals(4, res.size(1));
        
        assertEquals("DE", res.get(new int[] { 4, 3 }));
    }
    
    /**
     * Test method for {@link net.sci.array.Array2D#wrap(net.sci.array.Array)}.
     */
    @Test
    public final void test_wrap_duplicate_StringArray_2D()
    {
        int[] dims = new int[]{5, 4, 3};
        ArrayND<String> array = new BufferedGenericArrayND<String>(dims, "");
        String[] digits = {"A", "B", "C", "D", "E", "F"};  
        array.fill(pos -> digits[pos[1]] + digits[pos[0]]);
        
        Array2D<String> res = Array2D.wrap(array).duplicate();
        assertEquals(5, res.size(0));
        assertEquals(4, res.size(1));
        
        assertEquals("DE", res.get(new int[] { 4, 3 }));
    }
    

    /**
     * Test method for {@link net.sci.array.Array2D#fill(java.util.function.BiFunction)}.
     */
    @Test
    public final void testFill()
    {
        Array2D<String> array = Array2D.create(5, 4, "");
        String[] digits = {"A", "B", "C", "D", "E", "F"};  
        
        array.fill((x,y) -> digits[x] + digits[y]);
        
        assertEquals(array.get(0, 0), "AA");
        assertEquals(array.get(4, 3), "ED");
    }
}
