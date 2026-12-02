package prewitt;

import java.awt.image.BufferedImage;

public class Prewitt extends PrewittAbstract{

    @Override
    public BufferedImage transformation(BufferedImage image, PrewittMask mask) {
        checkNotNull(image, mask);

        int maskHeight = mask.getHeight();
        int maskWidth = mask.getWidth();
        boolean isSquare = mask.isSquare();

        int radiusY = maskHeight / 2;
        int radiusX = maskWidth / 2;

        int width = image.getWidth();
        int height = image.getHeight();
        BufferedImage outputImage = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);

        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                long sumX = 0;
                long sumY = 0;

                for (int ky = -radiusY; ky <= radiusY; ky++) {
                    int sampleY = clamp(y + ky, 0, height - 1);
                    int maskY = ky + radiusY;

                    for (int kx = -radiusX; kx <= radiusX; kx++) {
                        int sampleX = clamp(x + kx, 0, width - 1);
                        int maskX = kx + radiusX;

                        int gray = getWhiteBlackColor(image, sampleX, sampleY);

                        sumX += (long) gray * mask.get(maskY, maskX);

                        if (isSquare) {
                            sumY += (long) gray * mask.get(maskX, maskY);
                        }
                    }
                }

                double mag = isSquare
                        ? Math.sqrt((double) sumX * sumX + (double) sumY * sumY)
                        : Math.abs((double) sumX);

                int magnitude = (int) Math.min(255, Math.round(mag));
                int rgb = (magnitude << 16) | (magnitude << 8) | magnitude;
                outputImage.setRGB(x, y, rgb);
            }
        }

        return outputImage;
    }

    @Override
    public BufferedImage transformation(BufferedImage image, PrewittMask mask, int numberOfThreads) {
        throw new RuntimeException("Not implemented");
    }

    @Override
    protected void transformationFromThreads(BufferedImage image, int width, int height, PrewittMask mask, int actualThreads, int remainderRows, int rowsPerThread, int radiusY, int radiusX, BufferedImage outputImage) {
        throw new RuntimeException("Not implemented");
    }
}
