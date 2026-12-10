/**
 * 
 */
package net.sci.array;


/**
 * Base implementation for arrays of any dimensionality.
 * 
 * @param <T> the type of elements within the array
 *  
 * @see Array2D
 * @see Array3D
 * 
 * @author dlegland
 */
public abstract class ArrayND<T> implements Array<T>
{    
    // =============================================================
    // Class fields

    /**
     * The list of dimensions of this array.
     */
    protected int[] sizes;

    
    // =============================================================
    // Constructors

    protected ArrayND(int... sizes)
    {
        this.sizes = sizes;
    }

    
    // =============================================================
    // Utility methods

    /**
     * Converts a list of indices along each dimension into a linear index.
     * 
     * @param inds
     *            the list of indices for each dimension
     * @return a linear index
     */
    protected int subsToInd(int... inds)
    {
        int index = 0;
        int offset = 1;
        for (int d = 0; d < inds.length; d++)
        {
            index += inds[d] * offset;
            offset *= this.sizes[d];
        }
        return index;
    }

    
    // =============================================================
    // Specialization of the Array interface

    /*
     * (non-Javadoc)
     * 
     * @see net.sci.array.Array#getDimension()
     */
    @Override
    public int ndims()
    {
        return this.sizes.length;
    }

    /*
     * (non-Javadoc)
     * 
     * @see net.sci.array.Array#getSize()
     */
    @Override
    public int[] shape()
    {
        // return a defensive copy of the size array
        int[] res = new int[this.sizes.length];
        for (int d = 0; d < this.sizes.length; d++)
        {
            res[d] = this.sizes[d];
        }
        return res;
    }

    /*
     * (non-Javadoc)
     * 
     * @see net.sci.array.Array#getSize(int)
     */
    @Override
    public int size(int dim)
    {
        return this.sizes[dim];
    }

    
    // =============================================================
    // Override Object methods

    @Override
    public String toString()
    {
        StringBuilder sb = new StringBuilder("(" + this.size(0));
        for (int i = 1; i < this.ndims(); i++)
        {
            sb.append(" x " + this.size(i));
        }
        sb.append(") ").append(this.elementClass().getSimpleName()).append(" array");
        return sb.toString();
    }
    
}
