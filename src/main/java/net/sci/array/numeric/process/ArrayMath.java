/**
 * 
 */
package net.sci.array.numeric.process;

import java.util.function.BiFunction;

import net.sci.array.ArrayUtils;
import net.sci.array.numeric.Scalar;
import net.sci.array.numeric.ScalarArray;

/**
 * Collection of static methods for math operations on scalar arrays.
 * 
 * @author dlegland
 *
 */
public class ArrayMath
{
    // =============================================================
    // Operations involving an array and a scalar value

	/**
	 * Adds the specified value to each element of the input array, and returns
	 * the result in a new array.
	 * 
	 * @param array
	 *            the input array
	 * @param value
	 *            the value to add
     * @return the result of the element-wise addition
	 */
	public static final ScalarArray<? extends Scalar<?>> add(ScalarArray<? extends Scalar<?>> array, double value)
	{
	    return add(array, value, array.newInstance(array.shape()));
	}
	
    /**
     * Adds the specified value to each element of the input array, and returns
     * the result in a new array.
     * 
     * @param array
     *            the input array
     * @param value
     *            the value to add
     * @param result
     *            the array used to store the computation result
     * @return the reference to the result array.
     */
    public static final ScalarArray<? extends Scalar<?>> add(
            ScalarArray<? extends Scalar<?>> array, double value,
            ScalarArray<? extends Scalar<?>> result)
    {
        // iterate over elements of each array
        for (int[] pos : result.positions())
        {
            result.setValue(pos, array.getValue(pos) + value);
        }
        
        // returns the created array
        return result;
    }
    
    /**
     * Subtracts the specified value to each element of the input array, and returns
     * the result in a new array.
     * 
     * @param array
     *            the input array
     * @param value
     *            the value to subtract
     * @return the result of the element-wise subtraction
     */
    public static final ScalarArray<? extends Scalar<?>> subtract(
            ScalarArray<? extends Scalar<?>> array, double value)
    {
        return subtract(array, value, array.newInstance(array.shape()));
    }
    
	/**
     * Subtracts the specified value to each element of the input array, and
     * returns the result in a new array.
     * 
     * @param array
     *            the input array
     * @param value
     *            the value to subtract
     * @param result
     *            the array used to store the computation result
     * @return the reference to the result array.
     */
    public static final ScalarArray<? extends Scalar<?>> subtract(
            ScalarArray<? extends Scalar<?>> array, double value,
            ScalarArray<? extends Scalar<?>> result)
	{
        // iterate over elements of each array
        for (int[] pos : result.positions())
        {
            result.setValue(pos, array.getValue(pos) - value);
        }
		
		// returns the created array
		return result;
	}
	
	/**
	 * Multiplies the specified value to each element of the input array, and returns
	 * the result in a new array.
	 * 
	 * @param array
	 *            the input array
	 * @param value
	 *            the value to multiply by
     * @return the result of the element-wise multiplication
	 */
	public static final ScalarArray<? extends Scalar<?>> multiply(ScalarArray<? extends Scalar<?>> array, double value)
	{
		return multiply(array, value, array.newInstance(array.shape()));
	}
	
    /**
     * Multiplies the specified value to each element of the input array, and returns
     * the result in a new array.
     * 
     * @param array
     *            the input array
     * @param value
     *            the value to multiply by
     * @param result
     *            the array used to store the computation result
     * @return the reference to the result array.
     */
    public static final ScalarArray<? extends Scalar<?>> multiply(
            ScalarArray<? extends Scalar<?>> array, double value,
            ScalarArray<? extends Scalar<?>> result)
    {
        // iterate over elements of each array
        for (int[] pos : result.positions())
        {
            result.setValue(pos, array.getValue(pos) * value);
        }
        
        // returns the created array
        return result;
    }
    
    /**
     * Divides the specified value to each element of the input array, and returns
     * the result in a new array.
     * 
     * @param array
     *            the input array
     * @param value
     *            the value to divide by
     * @return the result of the element-wise division
     */
    public static final ScalarArray<? extends Scalar<?>> divide(ScalarArray<? extends Scalar<?>> array, double value)
    {
        return divide(array, value, array.newInstance(array.shape()));
    }

    /**
	 * Divides the specified value to each element of the input array, and returns
	 * the result in a new array.
	 * 
	 * @param array
	 *            the input array
	 * @param value
	 *            the value to divide by
     * @param result
     *            the array used to store the computation result
     * @return the reference to the result array.
	 */
    public static final ScalarArray<? extends Scalar<?>> divide(
            ScalarArray<? extends Scalar<?>> array, double value,
            ScalarArray<? extends Scalar<?>> result)
	{
        // iterate over elements of each array
        for (int[] pos : result.positions())
        {
            result.setValue(pos, array.getValue(pos) / value);
        }
        
		// returns the created array
		return result;
	}

    /**
     * Adds the specified value to each element of the input array, and returns
     * the result in a new array.
     * 
     * @param array
     *            the input array
     * @param value
     *            the value to compare with
     * @return the result of the element-wise comparison
     */
    public static final ScalarArray<? extends Scalar<?>> min(ScalarArray<? extends Scalar<?>> array, double value)
    {
        return add(array, value, array.newInstance(array.shape()));
    }
    
    /**
     * Keeps the minimum of each element compared with the given value.
     * 
     * @param array
     *            the input array
     * @param value
     *            the value to compare with
     * @param result
     *            the array used to store the computation result
     * @return the reference to the result array.
     */
    public static final ScalarArray<? extends Scalar<?>> min(
            ScalarArray<? extends Scalar<?>> array, double value,
            ScalarArray<? extends Scalar<?>> result)
    {
        // iterate over elements of each array
        for (int[] pos : result.positions())
        {
            result.setValue(pos, java.lang.Math.min(array.getValue(pos), value));
        }
        
        // returns the created array
        return result;
    }
    
    /**
     * Keeps the maximum of each element compared with the given value.
     * 
     * @param array
     *            the input array
     * @param value
     *            the value to compare with
     * @return the result of the element-wise comparison
     */
    public static final ScalarArray<? extends Scalar<?>> max(ScalarArray<? extends Scalar<?>> array, double value)
    {
        return max(array, value, array.newInstance(array.shape()));
    }
    
    /**
     * Keeps the maximum of each element compared with the given value.
     * 
     * @param array
     *            the input array
     * @param value
     *            the value to compare with
     * @param result
     *            the output array
     * @return the result of the element-wise comparison
     */
    public static final ScalarArray<? extends Scalar<?>> max(
            ScalarArray<? extends Scalar<?>> array, double value,
            ScalarArray<? extends Scalar<?>> result)
    {
        // iterate over elements of each array
        for (int[] pos : result.positions())
        {
            result.setValue(pos, java.lang.Math.min(array.getValue(pos), value));
        }
        
        // returns the created array
        return result;
    }
    
    
    // =============================================================
    // Operations involving two arrays

    /**
     * Computes element-wise addition of the elements between two arrays, and
     * uses the third array to store the results. All arrays must have the same
     * size.
     * 
     * @param array1
     *            the first array containing element to add
     * @param array2
     *            the second array containing element to add
     * @param output
     *            the array used to store the results
     * @return the reference to the output array
     */
    public static final ScalarArray<? extends Scalar<?>> add(
            ScalarArray<? extends Scalar<?>> array1,
            ScalarArray<? extends Scalar<?>> array2,
            ScalarArray<? extends Scalar<?>> output)
    {
        checkArrays(array1, array2, output);
        MathBinaryOperator op = new MathBinaryOperator((a, b) -> a + b);
        op.processScalar(array1, array2, output);
        return output;
    }
    
    /**
     * Computes element-wise subtraction of the elements between two arrays, and
     * uses the third array to store the results. All arrays must have the same
     * size.
     * 
     * @param array1
     *            the first array containing element to subtract
     * @param array2
     *            the second array containing element to subtract
     * @param output
     *            the array used to store the results
     * @return the reference to the output array
     */
    public static final ScalarArray<? extends Scalar<?>> subtract(
            ScalarArray<? extends Scalar<?>> array1,
            ScalarArray<? extends Scalar<?>> array2,
            ScalarArray<? extends Scalar<?>> output)
    {
        checkArrays(array1, array2, output);
        MathBinaryOperator op = new MathBinaryOperator((a, b) -> a - b);
        op.processScalar(array1, array2, output);
        return output;
    }
    
    /**
     * Computes element-wise multiplication of the elements between two arrays,
     * and uses the third array to store the results. All arrays must have the
     * same size.
     * 
     * @param array1
     *            the first array containing element to multiply
     * @param array2
     *            the second array containing element to multiply
     * @param output
     *            the array used to store the results
     * @return the reference to the output array
     */
    public static final ScalarArray<? extends Scalar<?>> multiply(
            ScalarArray<? extends Scalar<?>> array1,
            ScalarArray<? extends Scalar<?>> array2,
            ScalarArray<? extends Scalar<?>> output)
    {
        checkArrays(array1, array2, output);
        MathBinaryOperator op = new MathBinaryOperator((a, b) -> a * b);
        op.processScalar(array1, array2, output);
        return output;
    }
    
    /**
     * Computes element-wise division of the elements between two arrays, and
     * uses the third array to store the results. All arrays must have the same
     * size.
     * 
     * @param array1
     *            the first array containing element to divide
     * @param array2
     *            the second array containing element to divide
     * @param output
     *            the array used to store the results
     * @return the reference to the output array
     */
    public static final ScalarArray<? extends Scalar<?>> divide(
            ScalarArray<? extends Scalar<?>> array1,
            ScalarArray<? extends Scalar<?>> array2,
            ScalarArray<? extends Scalar<?>> output)
    {
        checkArrays(array1, array2, output);
        MathBinaryOperator op = new MathBinaryOperator((a, b) -> a / b);
        op.processScalar(array1, array2, output);
        return output;
    }
    
    /**
     * Computes element-wise modulo of the elements between two arrays, and uses
     * the third array to store the results. All arrays must have the same size.
     * 
     * @param array1
     *            the array containing first value of modulo
     * @param array2
     *            the array containing second value of modulo
     * @param output
     *            the array used to store the results
     * @return the reference to the output array
     */
    public static final ScalarArray<? extends Scalar<?>> modulo(
            ScalarArray<? extends Scalar<?>> array1,
            ScalarArray<? extends Scalar<?>> array2,
            ScalarArray<? extends Scalar<?>> output)
    {
        checkArrays(array1, array2, output);
        MathBinaryOperator op = new MathBinaryOperator((a, b) -> a % b);
        op.processScalar(array1, array2, output);
        return output;
    }
    
    /**
     * Computes element-wise minimum of the elements between two arrays, and uses
     * the third array to store the results. All arrays must have the same size.
     * 
     * @param array1
     *            the array containing first value to compare
     * @param array2
     *            the array containing second value to compare
     * @param output
     *            the array used to store the results
     * @return the reference to the output array
     */
    public static final ScalarArray<? extends Scalar<?>> min(
            ScalarArray<? extends Scalar<?>> array1,
            ScalarArray<? extends Scalar<?>> array2,
            ScalarArray<? extends Scalar<?>> output)
    {
        checkArrays(array1, array2, output);
        MathBinaryOperator op = new MathBinaryOperator(java.lang.Math::min);
        op.processScalar(array1, array2, output);
        return output;
    }
    
    /**
     * Computes element-wise maximum of the elements between two arrays, and uses
     * the third array to store the results. All arrays must have the same size.
     * 
     * @param array1
     *            the array containing first value to compare
     * @param array2
     *            the array containing second value to compare
     * @param output
     *            the array used to store the results
     * @return the reference to the output array
     */
    public static final ScalarArray<? extends Scalar<?>> max(
            ScalarArray<? extends Scalar<?>> array1,
            ScalarArray<? extends Scalar<?>> array2,
            ScalarArray<? extends Scalar<?>> output)
    {
        checkArrays(array1, array2, output);
        MathBinaryOperator op = new MathBinaryOperator(java.lang.Math::max);
        op.processScalar(array1, array2, output);
        return output;
    }
    
    /**
     * Applies a function to each pair of elements read from two arrays, and put
     * the result in a third array.
     * 
     * @param array1
     *            the first input array
     * @param array2
     *            the second input array
     * @param output
     *            the output array
     * @param fun
     *            the function to apply
     * @return the reference to the output array.
     */
    public static final ScalarArray<? extends Scalar<?>> apply(
            ScalarArray<? extends Scalar<?>> array1,
            ScalarArray<? extends Scalar<?>> array2,
            ScalarArray<? extends Scalar<?>> output, BiFunction<Double,Double,Double> fun)
    {
        checkArrays(array1, array2, output);
        MathBinaryOperator op = new MathBinaryOperator(fun);
        op.processScalar(array1, array2, output);
        return output;
    }
    
    private static final void checkArrays(ScalarArray<? extends Scalar<?>> array1,
            ScalarArray<? extends Scalar<?>> array2,
            ScalarArray<? extends Scalar<?>> output)
    {
        if (!ArrayUtils.isSameDimensionality(array1, array2) || !ArrayUtils.isSameDimensionality(array1, output))
        {
            throw new IllegalArgumentException("Arrays must have same dimension");
        }
        if (!ArrayUtils.isSameSize(array1, array2) || !ArrayUtils.isSameSize(array1, output))
        {
            throw new IllegalArgumentException("Arrays must have same size");
        }
    }

    
    // =============================================================
    // Constructor

    /**
     * Private constructor to prevent instantiation.
     */
    private ArrayMath()
    {
    }
}
