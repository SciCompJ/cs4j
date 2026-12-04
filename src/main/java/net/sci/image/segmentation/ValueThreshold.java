/**
 * 
 */
package net.sci.image.segmentation;


import net.sci.algo.AlgoStub;
import net.sci.array.ArrayUtils;
import net.sci.array.binary.BinaryArray;
import net.sci.array.binary.BinaryArray2D;
import net.sci.array.binary.BinaryArray3D;
import net.sci.array.numeric.ScalarArray;
import net.sci.array.numeric.ScalarArray2D;
import net.sci.array.numeric.ScalarArray3D;
import net.sci.array.numeric.process.ScalarArrayOperator;
import net.sci.image.ImageArrayOperator;

/**
 * Thresholds an image, by retaining only values greater than or equal to a
 * given threshold value.
 * 
 * Can be replaced by the "ScalarToBinary" operator.
 * 
 * @see net.sci.array.binary.process.ScalarToBinary
 * 
 * @author dlegland
 *
 */
public class ValueThreshold extends AlgoStub implements ImageArrayOperator, ScalarArrayOperator
{
    /**
     * The value to use for thresholding.
     */
	double value;
	
	/**
     * The flag indicating whether values larger than threshold will be set to
     * true (default is true).
     */
	boolean upperThreshold = true;
	
    /**
     * Creates a new instance of ValueThreshold.
     * 
     * @param value
     *            the value for threshold.
     */
    public ValueThreshold(double value)
    {
        this.value = value;
    }

    /**
     * Creates a new instance of ValueThreshold.
     * 
     * @param value
     *            the value for threshold.
     * @param upperThreshold
     *            boolean flag indicating whether values larger than threshold
     *            will be set to true (default is true).
     */
    public ValueThreshold(double value, boolean upperThreshold)
    {
        this.value = value;
        this.upperThreshold = upperThreshold;
    }

    /**
     * Computes threshold on each element of the first array, puts the result in
     * the second input argument, and returns the reference to the binary array.
     * If second argument is null, a new array is created and returned.
     * 
     * @param source
     *            the array containing the scalar values to threshold
     * @param target
     *            the reference to the output array
     * @throws IllegalArgumentException
     *             if arrays do not have same number of dimensions
     * @throws IllegalArgumentException
     *             if arrays do not have same shape
     */
	public BinaryArray processScalar(ScalarArray<?> source, BinaryArray target)
	{
	    if (target == null)
	    {
	        target = BinaryArray.create(source.shape());
	    }
	    
	    // check input validity
        if (!ArrayUtils.isSameDimension(source, target))
        {
            throw new IllegalArgumentException("Input arrays must have same dimensionality");
        }
        if (!ArrayUtils.isSameShape(source, target))
        {
            throw new IllegalArgumentException("Input arrays must have same size");
        }
        
        // Dispatch to specialized methods depending on array dimensionality
	    switch (source.ndims())
	    {
            case 2 -> 
            {
                if (this.upperThreshold)
                {
                    upperThreshold2d(ScalarArray2D.wrapScalar2d(source), BinaryArray2D.wrap(target));
                }
                else
                {
                    lowerThreshold2d(ScalarArray2D.wrapScalar2d(source), BinaryArray2D.wrap(target));
                }
            }   
            case 3 ->
            {
                if (this.upperThreshold)
                {
                    upperThreshold3d(ScalarArray3D.wrapScalar3d(source), BinaryArray3D.wrap(target));
                }
                else
                {
                    lowerThreshold3d(ScalarArray3D.wrapScalar3d(source), BinaryArray3D.wrap(target));
                }
            }   
            default ->
            {
                if (this.upperThreshold)
                {
                    target.fillBooleans(pos -> source.getValue(pos) >= this.value);
                }
                else
                {
                    target.fillBooleans(pos -> source.getValue(pos) <= this.value);
                }
            }
	    }
	    
	    return target;
	}
	
    private void upperThreshold2d(ScalarArray2D<?> source, BinaryArray2D target)
    {
        int sizeX = source.size(0);
        int sizeY = source.size(1);
        
        for (int y = 0; y < sizeY; y++)
        {
            this.fireProgressChanged(this, y, sizeY);
            for (int x = 0; x < sizeX; x++)
            {
                target.setBoolean(x,  y, source.getValue(x, y) >= this.value);
            }
        }
        this.fireProgressChanged(this, sizeY, sizeY);
    }
    
    private void lowerThreshold2d(ScalarArray2D<?> source, BinaryArray2D target)
    {
        int sizeX = source.size(0);
        int sizeY = source.size(1);
        
        for (int y = 0; y < sizeY; y++)
        {
            this.fireProgressChanged(this, y, sizeY);
            for (int x = 0; x < sizeX; x++)
            {
                target.setBoolean(x,  y, source.getValue(x, y) <= this.value);
            }
        }
        this.fireProgressChanged(this, sizeY, sizeY);
    }
    
    private void upperThreshold3d(ScalarArray3D<?> source, BinaryArray3D target)
    {
        int sizeX = source.size(0);
        int sizeY = source.size(1);
        int sizeZ = source.size(2);
        
        for (int z = 0; z < sizeZ; z++)
        {
            this.fireProgressChanged(this, z, sizeZ);
            
            for (int y = 0; y < sizeY; y++)
            {
                for (int x = 0; x < sizeX; x++)
                {
                    target.setBoolean(x, y, z, source.getValue(x, y, z) >= this.value);
                }
            }
        }
        this.fireProgressChanged(this, sizeZ, sizeZ);
    }

    private void lowerThreshold3d(ScalarArray3D<?> source, BinaryArray3D target)
    {
        int sizeX = source.size(0);
        int sizeY = source.size(1);
        int sizeZ = source.size(2);
        
        for (int z = 0; z < sizeZ; z++)
        {
            this.fireProgressChanged(this, z, sizeZ);
            
            for (int y = 0; y < sizeY; y++)
            {
                for (int x = 0; x < sizeX; x++)
                {
                    target.setBoolean(x, y, z, source.getValue(x, y, z) <= this.value);
                }
            }
        }
        this.fireProgressChanged(this, sizeZ, sizeZ);
    }

    @Override
    public BinaryArray processScalar(ScalarArray<?> array)
    {
        BinaryArray result = BinaryArray.create(array.shape());
        processScalar(array, result);
        return result;
    }
}
