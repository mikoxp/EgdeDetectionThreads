package prewitt;

import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

public class PrewittVirtualThread extends PrewittAbstract {

    @Override
    public BufferedImage transformation(BufferedImage image, PrewittMask mask) {
        return transformation(image,mask,1);
    }

    @Override
    public BufferedImage transformation(BufferedImage image, PrewittMask mask, int numberOfThreads) {
        checkNotNull(image, mask);
        checkThreads(numberOfThreads);

        int maskHeight = mask.getHeight();
        int maskWidth = mask.getWidth();
        boolean isSquare = mask.isSquare();


        int width = image.getWidth();
        int height = image.getHeight();
        BufferedImage outputImage = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);

        if (height == 0 || width == 0) {
            return outputImage;
        }

        int radiusY = maskHeight / 2;
        int radiusX = maskWidth / 2;

        int actualTasks = Math.min(numberOfThreads, height);
        int rowsPerTask = height / actualTasks;
        int remainderRows = height % actualTasks;

        List<Future<?>> futures = new ArrayList<>(actualTasks);
        int currentStartY = 0;

        try (ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor()) {
            for (int i = 0; i < actualTasks; i++) {
                int extraRow = (i < remainderRows) ? 1 : 0;
                int startY = currentStartY;
                int endY = startY + rowsPerTask + extraRow; // range [startY, endY)
                currentStartY = endY;

                Future<?> future = executor.submit(() -> {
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
                });

                futures.add(future);
            }

            for (Future<?> future : futures) {
                try {
                    future.get();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    throw new RuntimeException("Interrupted while waiting for virtual threads to finish.", e);
                } catch (ExecutionException e) {
                    throw new RuntimeException("Error while processing the image in a virtual thread.", e.getCause());
                }
            }
        }

        return outputImage;
    }
}
