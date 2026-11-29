package prewitt;

import java.awt.image.BufferedImage;

public class Prewitt extends PrewittAbstract{

    public BufferedImage transformation(BufferedImage image, int[][] mask) {
        checkNotNull(image, mask);
        checkMask(image, mask);

        int maskHeight = mask.length;
        int maskWidth = mask[0].length;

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

                        sumX += (long) gray * mask[maskY][maskX];
                        if (maskHeight == maskWidth) {
                            sumY += (long) gray * mask[maskX][maskY];
                        }
                    }
                }

                double mag = (maskHeight == maskWidth)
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
    public BufferedImage transformation(BufferedImage image, int[][] mask, int numberOfThreads) {
        throw new RuntimeException("Not implemented");
    }
}
