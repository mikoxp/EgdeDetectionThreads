package prewitt;

import java.awt.image.BufferedImage;

public abstract class PrewittAbstract {

    public abstract BufferedImage transformation(BufferedImage image, PrewittMask mask);

//    public abstract BufferedImage transformation(BufferedImage image, PrewittMask mask, int numberOfThreads);

    protected abstract void transformationFromThreads(BufferedImage image, int width,int height, PrewittMask mask, int actualThreads, int remainderRows, int rowsPerThread, int radiusY,  int radiusX, BufferedImage outputImage);

    public BufferedImage transformation(BufferedImage image, PrewittMask mask, int numberOfThreads) {
        checkNotNull(image, mask);
        checkThreads(numberOfThreads);

        int maskHeight = mask.getHeight();
        int maskWidth = mask.getWidth();

        int width = image.getWidth();
        int height = image.getHeight();
        BufferedImage outputImage = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);

        if (height == 0 || width == 0) {
            return outputImage;
        }

        int radiusY = maskHeight / 2;
        int radiusX = maskWidth / 2;

        int actualThreads = Math.min(numberOfThreads, height);
        int rowsPerThread = height / actualThreads;
        int remainderRows = height % actualThreads;

        transformationFromThreads(image, width, height, mask, actualThreads, remainderRows, rowsPerThread, radiusY, radiusX, outputImage);

        return outputImage;
    }
    protected int getWhiteBlackColor(BufferedImage image, int sampleX, int sampleY) {
        int pixel = image.getRGB(sampleX, sampleY);
        return getGray(pixel);
    }

    protected int getGray(int pixel) {
        return (pixel >> 16) & 0xff;
    }

    protected void checkThreads(int numberOfThreads) {
        if (numberOfThreads <= 0) {
            throw new IllegalArgumentException("Number of threads must be greater than 0.");
        }
    }


    protected void checkNotNull(BufferedImage image, PrewittMask mask) {
        if (image == null || mask == null) {
            throw new IllegalArgumentException("Image and mask must not be null.");
        }
    }

    //Function to clamp the value between min and max(corner cases)
    protected int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }

    protected void transformationPart(BufferedImage image, PrewittMask mask, int startY, int endY, int width, int radiusY, int height, int radiusX, BufferedImage outputImage) {
        for (int y = startY; y < endY; y++) {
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
                        sumY += (long) gray * mask.get(maskX, maskY);

                    }
                }
                double mag =
                        Math.sqrt((double) sumX * sumX + (double) sumY * sumY);


                int magnitude = (int) Math.min(255, Math.round(mag));
                int rgb = (magnitude << 16) | (magnitude << 8) | magnitude;
                outputImage.setRGB(x, y, rgb);
            }
        }
    }

}
