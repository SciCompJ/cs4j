package net.sci.array.impl;

import net.sci.array.PositionIterator;

/**
 * Iterator over the positions of a three-dimensional array.
 * 
 */
public final class PositionIterator3D implements PositionIterator
{
    private final int maxX;
    private final int maxY;
    private final int maxZ;
    
    private int x = -1;
    private int y = 0;
    private int z = 0;

    public PositionIterator3D(int sizeX, int sizeY, int sizeZ)
    {
        if (sizeX <= 0 || sizeY <= 0 || sizeZ <= 0)
        {
            this.maxX = -1;
            this.maxY = -1;
            this.maxZ = -1;
        }
        else
        {
            this.maxX = sizeX - 1;
            this.maxY = sizeY - 1;
            this.maxZ = sizeZ - 1;
        }
    }

    @Override
    public void forward()
    {
        // Fast path: 99%+ of calls only increment dimension 0
        if (x < maxX)
        {
            x++;
            return;
        }

        x = 0;
        if (y < maxY)
        {
            y++;
            return;
        }
        
        y = 0;
        z++;
    }

    @Override
    public boolean hasNext()
    {
        return x < maxX || y < maxY || z < maxZ;
    }

    @Override
    public int[] get()
    {
        return new int[] { x, y, z };
    }

    @Override
    public int[] get(int[] pos)
    {
        pos[0] = x;
        pos[1] = y;
        pos[2] = z;
        return pos;
    }

    @Override
    public int get(int dim)
    {
        return switch (dim)
        {
            case 0 -> x;
            case 1 -> y;
            case 2 -> z;
            default -> throw new IndexOutOfBoundsException("Dimension out of bounds for 3D: " + dim);
        };
    }

    @Override
    public int[] next()
    {
        forward();
        return new int[] { x, y, z };
    }
}
