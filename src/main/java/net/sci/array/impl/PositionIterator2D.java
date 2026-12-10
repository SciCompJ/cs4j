/**
 * 
 */
package net.sci.array.impl;

import net.sci.array.PositionIterator;

/**
 * Iterator over the positions of a two-dimensional array.
 * 
 */
public class PositionIterator2D implements PositionIterator
{
    private final int maxX;
    private final int maxY;

    int x = -1;
    int y = 0;
    
    public PositionIterator2D(int sizeX, int sizeY)
    {
        this.maxX = sizeX - 1;
        this.maxY = sizeY - 1;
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
        y++;
    }
    
    @Override
    public int[] get()
    {
        return new int[] { x, y };
    }
    
    @Override
    public int get(int dim)
    {
        return switch (dim)
        {
            case 0 -> x;
            case 1 -> y;
            default -> throw new IllegalArgumentException("Requires dimension beween 0 and 1");
        };
    }
    
    @Override
    public boolean hasNext()
    {
        return x < maxX || y < maxY;
    }
    
    @Override
    public int[] next()
    {
        forward();
        return new int[] { x, y };
    }

    @Override
    public int[] get(int[] pos)
    {
        pos[0] = x;
        pos[1] = y;
        return pos;
    }
}
