package prewitt;

import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;

public class PrewittMultiThread extends PrewittAbstract {

    @Override
    public BufferedImage transformation(BufferedImage image, int[][] mask) {
        return transformation(image,mask,1);
    }

    public BufferedImage transformation(BufferedImage image, int[][] mask, int numberOfThreads) {
        checkNotNull(image, mask);
        checkMask(image, mask);
        checkThreads(numberOfThreads);

        int maskHeight = mask.length;
        int maskWidth = mask[0].length;

        int width = image.getWidth();
        int height = image.getHeight();
        BufferedImage outputImage = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);

        if (height == 0 || width == 0) {
            return outputImage;
        }

        int radiusY = maskHeight / 2;
        int radiusX = maskWidth / 2;
        boolean isSquare = (maskHeight == maskWidth);

        int actualThreads = Math.min(numberOfThreads, height);
        int rowsPerThread = height / actualThreads;
        int remainderRows = height % actualThreads;

        List<Thread> threads = new ArrayList<>(actualThreads);
        final Throwable[] threadError = new Throwable[1];

        int currentStartY = 0;
        for (int i = 0; i < actualThreads; i++) {
            int extraRow = (i < remainderRows) ? 1 : 0;
            int startY = currentStartY;
            int endY = startY + rowsPerThread + extraRow; // zakres [startY, endY)
            currentStartY = endY;

            Thread thread = new Thread(() -> {
                try {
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

                                    sumX += (long) gray * mask[maskY][maskX];

                                    if (isSquare) {
                                        sumY += (long) gray * mask[maskX][maskY];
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
                } catch (Throwable t) {
                    synchronized (threadError) {
                        if (threadError[0] == null) {
                            threadError[0] = t;
                        }
                    }
                }
            }, "worker-" + i);

            threads.add(thread);
            thread.start();
        }

        for (Thread thread : threads) {
            try {
                thread.join();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new RuntimeException("Przerwano oczekiwanie na zakończenie wątków.", e);
            }
        }

        if (threadError[0] != null) {
            throw new RuntimeException("Błąd podczas przetwarzania obrazu w wątku.", threadError[0]);
        }

        return outputImage;
    }
}
