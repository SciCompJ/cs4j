/**
 * 
 */
package net.sci.array.numeric.process;

import net.sci.algo.AlgoStub;
import net.sci.array.Array;
import net.sci.array.impl.ArrayWrapperStub;
import net.sci.array.numeric.Float32;
import net.sci.array.numeric.Float32Array;
import net.sci.array.numeric.Float64;
import net.sci.array.numeric.Float64Array;
import net.sci.array.numeric.Int;
import net.sci.array.numeric.IntArray;
import net.sci.array.numeric.ScalarArray;

/**
 * Increments the values within an array by the smallest possible amount. Can be
 * used to count elements and store counting results within an array.
 * 
 * Can be used either via the <code>process(...)</code> method, in that case a
 * new array is created, or via the <code>createView(...)</code> method, in that
 * case a view instance is created, that increments values on the fly.
 * 
 * Implemented for different types:
 * <ul>
 * <li>Int types (UInt8, UInt16, Int16, Int32): adds value 1 to the current
 * value</li>
 * <li>Float32 and Float64: uses Math.nextUp() to increment current value</li>
 * </ul>
 */
public class MinimalIncrement extends AlgoStub implements ScalarArrayOperator
{
    /**
     * Default empty constructor.
     */
    public MinimalIncrement()
    {
    }
    
    /**
     * Creates an incremented view on the input array. The incremented values
     * are computed only when required, without having to allocate memory for
     * result.
     * 
     * Implemented for <code>Int</code>, <code>Float32</code> and
     * <code>Float64</code> types.
     * 
     * @param array
     *            the array to increment.
     * @return a view on the original array that returns the smallest possible
     *         incremented values
     * @throws RuntimeException
     *             if the array does not contain element of managed types.
     */
    @SuppressWarnings({ "unchecked", "rawtypes" })
    public static final Array<?> createView(Array<?> array)
    {
        // dispatch processing according to type of element contained by array
        if (array.elementInstanceOf(Int.class))
        {
            return new IntView(IntArray.wrap((Array<? extends Int>) array));
        }
        else if (array.elementInstanceOf(Float32.class))
        {
            return new Float32View(Float32Array.wrap(array));
        }
        else if (array.elementInstanceOf(Float64.class))
        {
            return new Float64View(Float64Array.wrap(array));
        }
        else
        {
            throw new RuntimeException("Can not process array containing elements with class: " + array.elementClass());
        }
    }
    
    /**
     * Increments the values within the input array by the smallest possible
     * amount, and returns the newly created array.
     * 
     * Implemented for <code>Int</code>, <code>Float32</code> and
     * <code>Float64</code> types.
     * 
     * @param array
     *            the array to increment.
     * @return a new instance the same type as the input array containing the
     *         incremented values. incremented values
     * @throws RuntimeException
     *             if the array does not contain element of managed types.
     */
    @SuppressWarnings({ "unchecked", "rawtypes" })
    @Override
    public ScalarArray<?> processScalar(ScalarArray<?> array)
    {
        // dispatch processing according to type of element contained by array
        if (Int.class.isAssignableFrom(array.elementClass()))
        {
            return processInt(IntArray.wrap((Array<? extends Int>) array));
        }
        else if (Float32.class.isAssignableFrom(array.elementClass()))
        {
            return processFloat32(Float32Array.wrap(array));
        }
        else if (Float64.class.isAssignableFrom(array.elementClass()))
        {
            return processFloat64(Float64Array.wrap(array));
        }
        else
        {
            throw new RuntimeException("Can not process array containing elements with class: " + array.elementClass());
        }
    }
    
    /**
     * Specialized method for the processing of {@code IntArray} instances, that
     * adds the value 1.
     * 
     * @param array
     *            the array to process.
     * @return an array with the same type, containing values larger that in the
     *         input array
     */
    public IntArray<?> processInt(IntArray<?> array)
    {
        IntArray<?> res = array.newInstance(array.shape());
        for (int[] pos : array.positions())
        {
            res.setInt(pos, array.getInt(pos) + 1);
        }
        return res;
    }

    /**
     * Specialized method for the processing of {@code Float32Array} instances,
     * that uses the {@code Math.nextUp(float)} method.
     * 
     * @param array
     *            the array to process.
     * @return an array with the same type, containing values larger that in the
     *         input array
     */
    public Float32Array processFloat32(Float32Array array)
    {
        Float32Array res = array.newInstance(array.shape());
        for (int[] pos : array.positions())
        {
            res.setFloat(pos, Math.nextUp(array.getFloat(pos)));
        }
        return res;
    }
    
    /**
     * Specialized method for the processing of {@code Float64Array} instances,
     * that uses the {@code Math.nextUp(double)} method.
     * 
     * @param array
     *            the array to process.
     * @return an array with the same type, containing values larger that in the
     *         input array
     */
    public Float64Array processFloat64(Float64Array array)
    {
        Float64Array res = array.newInstance(array.shape());
        for (int[] pos : array.positions())
        {
            res.setValue(pos, Math.nextUp(array.getValue(pos)));
        }
        return res;
    }
    
    /**
     * Wrapper class for arrays of arrays of {@code Int}.
     * 
     * @param <I>
     *            the type of integer within the array
     */
    private static class IntView<I extends Int<I>> extends ArrayWrapperStub<I> implements IntArray<I>
    {
        /**
         * Creates a new wrapper on the array of int.
         * 
         * @param array
         *            the array to wrap.
         */
        protected IntView(IntArray<I> array)
        {
            super(array);
        }

        @SuppressWarnings("unchecked")
        @Override
        public Class<I> elementClass()
        {
            return ((IntArray<I>) array).elementClass();
        }

        @SuppressWarnings("unchecked")
        @Override
        public I get(int[] pos)
        {
            return ((IntArray<I>) array).createElement(((IntArray<I>) array).getInt(pos) + 1);
        }

        @Override
        public void set(int[] pos, I value)
        {
            throw new RuntimeException("Can not modify an Increment view");
        }

        @SuppressWarnings("unchecked")
        @Override
        public int getInt(int[] pos)
        {
            return ((IntArray<I>) array).getInt(pos) + 1;
        }

        @Override
        public void setInt(int[] pos, int value)
        {
            throw new RuntimeException("Can not modify an Increment view");
        }

        @SuppressWarnings("unchecked")
        @Override
        public IntArray<I> newInstance(int... dims)
        {
            return ((IntArray<I>) array).newInstance(dims);
        }

        @SuppressWarnings("unchecked")
        @Override
        public net.sci.array.numeric.IntArray.Factory<I> factory()
        {
            return ((IntArray<I>) array).factory();
        }
    }
    
    /**
     * Wrapper class for arrays of arrays of {@code Float32}.
     */
    private static class Float32View extends ArrayWrapperStub<Float32> implements Float32Array
    {
        protected Float32View(Float32Array array)
        {
            super(array);
        }

        @Override
        public float getFloat(int[] pos)
        {
            return Math.nextUp(((Float32Array) array).getFloat(pos));
        }

        @Override
        public void setFloat(int[] pos, float value)
        {
            throw new RuntimeException("Can not modify an Increment view");
        }
    }
    
    /**
     * Wrapper class for arrays of arrays of {@code Float64}.
     */
    private static class Float64View extends ArrayWrapperStub<Float64> implements Float64Array
    {
        protected Float64View(Float64Array array)
        {
            super(array);
        }

        @Override
        public double getValue(int[] pos)
        {
            return Math.nextUp(((Float64Array) array).getValue(pos));
        }

        @Override
        public void setValue(int[] pos, double value)
        {
            throw new RuntimeException("Can not modify an Increment view");
        }
    }
}
