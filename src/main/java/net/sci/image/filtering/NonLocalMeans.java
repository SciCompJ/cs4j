package net.sci.image.filtering;

import net.sci.algo.AlgoStub;
import net.sci.array.numeric.ScalarArray;
import net.sci.array.numeric.ScalarArray2D;
import net.sci.array.numeric.process.ScalarArrayOperator;

/**
 * Non-local means image restoration. Non-local means filtering takes a mean of
 * all the pixels within the image, weighted by how similar these pixels are to
 * the target pixel. This results in much greater post-filtering clarity, and
 * less loss of detail in the image compared with local mean algorithms.
 * 
 * @see <a href="https://doi.org/10.1109%2FCVPR.2005.38"> Buades, Antoni (2005).
 *      "A Non-Local Algorithm for Image Denoising". 2005 IEEE Computer Society
 *      Conference on Computer Vision and Pattern Recognition (CVPR'05). Vol. 2.
 *      pp. 60–65</a>
 * 
 */
public class NonLocalMeans extends AlgoStub implements ScalarArrayOperator
{
    private final int patchRadius;
    private final int searchRadius;
    private final double h;
    private final double sigma;

    /**
     * Creates a new NonLocalMeans operator for noise reduction in 2D array of
     * scalar elements.
     * 
     * @param patchRadius
     *            Half-size of the comparison patch (e.g., 3 for a 7x7 patch)
     * @param searchRadius
     *            Half-size of the search window (e.g., 10 for a 21x21 window)
     * @param h
     *            Filtering degree / decay parameter (typically ~1.0 to 1.5 * sigma)
     * @param sigma
     *            Estimated standard deviation of Gaussian noise (0 if unknown)
     */
    public NonLocalMeans(int patchRadius, int searchRadius, double h, double sigma)
    {
        this.patchRadius = patchRadius;
        this.searchRadius = searchRadius;
        this.h = h;
        this.sigma = sigma;
    }

    @Override
    public ScalarArray<?> processScalar(ScalarArray<?> array)
    {
        if (array.ndims() != 2)
        {
            throw new IllegalArgumentException("NonLocalMeans2D requires a 2D scalar array.");
        }

        ScalarArray2D<?> array2d = ScalarArray2D.wrapScalar2d(array);
        int sizeX = array2d.size(0);
        int sizeY = array2d.size(1);

        // allocate output array with the same concrete type
        ScalarArray2D<?> res = ScalarArray2D.wrapScalar2d(array2d.newInstance(sizeX, sizeY));

        // precompute Gaussian kernel for patch distance weighting
        double[][] kernel = createGaussianKernel(patchRadius);
        double h2 = h * h;
        double twoSigma2 = 2.0 * sigma * sigma;

        // cache input values in a primitive double[][] for fast random patch
        // access
        double[][] img = new double[sizeX][sizeY];
        for (int y = 0; y < sizeY; y++)
        {
            for (int x = 0; x < sizeX; x++)
            {
                img[x][y] = array2d.getValue(x, y);
            }
        }

        // iterate over pixels
        for (int y = 0; y < sizeY; y++)
        {
            this.fireProgressChanged(this, y, sizeY);

            int yMin = Math.max(0, y - searchRadius);
            int yMax = Math.min(sizeY - 1, y + searchRadius);

            for (int x = 0; x < sizeX; x++)
            {
                int xMin = Math.max(0, x - searchRadius);
                int xMax = Math.min(sizeX - 1, x + searchRadius);

                double weightSum = 0.0;
                double weightedValueSum = 0.0;
                double maxWeight = 0.0;

                // iterate over neighbors
                for (int qy = yMin; qy <= yMax; qy++)
                {
                    for (int qx = xMin; qx <= xMax; qx++)
                    {
                        if (qx == x && qy == y)
                        {
                            // handle center pixel separately via maxWeight
                            continue; 
                        }

                        double dist2 = computePatchDistance(img, sizeX, sizeY, x, y, qx, qy, kernel);
                        // subtract expected noise variance (Buades et al. correction)
                        double correctedDist2 = Math.max(0.0, dist2 - twoSigma2);
                        double weight = Math.exp(-correctedDist2 / h2);

                        if (weight > maxWeight)
                        {
                            maxWeight = weight;
                        }

                        weightSum += weight;
                        weightedValueSum += weight * img[qx][qy];
                    }
                }

                // assign self-weight equal to maxWeight (or 1.0 if isolated)
                double selfWeight = (maxWeight > 0.0) ? maxWeight : 1.0;
                weightSum += selfWeight;
                weightedValueSum += selfWeight * img[x][y];

                res.setValue(x, y, weightedValueSum / weightSum);
            }
        }

        this.fireProgressChanged(this, sizeY, sizeY);
        return res;
    }

    private double computePatchDistance(double[][] img, int sizeX, int sizeY, int px, int py,
            int qx, int qy, double[][] kernel)
    {
        double dist2 = 0.0;
        for (int dy = -patchRadius; dy <= patchRadius; dy++)
        {
            int pyClamped = Math.clamp(py + dy, 0, sizeY - 1);
            int qyClamped = Math.clamp(qy + dy, 0, sizeY - 1);
            double[] kRow = kernel[dy + patchRadius];

            for (int dx = -patchRadius; dx <= patchRadius; dx++)
            {
                int pxClamped = Math.clamp(px + dx, 0, sizeX - 1);
                int qxClamped = Math.clamp(qx + dx, 0, sizeX - 1);

                double diff = img[pxClamped][pyClamped] - img[qxClamped][qyClamped];
                dist2 += kRow[dx + patchRadius] * diff * diff;
            }
        }
        return dist2;
    }

    /**
     * Pre-computes the coefficients of the Gaussian kernel use to weight the
     * neighbor values.
     * 
     * @param radius
     *            the radius of the kernel
     * @return the pre-computed kernel
     */
    private double[][] createGaussianKernel(int radius)
    {
        int size = 2 * radius + 1;
        double[][] kernel = new double[size][size];
        double a = Math.max(1.0, radius / 2.0);
        double sum = 0.0;

        // iterate over pixel around origin
        for (int dy = -radius; dy <= radius; dy++)
        {
            for (int dx = -radius; dx <= radius; dx++)
            {
                double val = Math.exp(-(dx * dx + dy * dy) / (2.0 * a * a));
                kernel[dy + radius][dx + radius] = val;
                sum += val;
            }
        }

        // normalize kernel so weights sum to 1
        for (int y = 0; y < size; y++)
        {
            for (int x = 0; x < size; x++)
            {
                kernel[y][x] /= sum;
            }
        }
        return kernel;
    }
}
