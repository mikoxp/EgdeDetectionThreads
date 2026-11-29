package prewitt;

import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

public class PrewittTransformation {

    public BufferedImage transformation(BufferedImage image, int[][] mask) {
        checkMask(image, mask);

        int maskHeight = mask.length;
        int maskWidth = mask[0].length;

        // Sprawdzenie, czy wszystkie wiersze maski mają tę samą długość
        for (int[] row : mask) {
            if (row.length != maskWidth) {
                throw new IllegalArgumentException("Wszystkie wiersze maski muszą mieć taką samą szerokość.");
            }
        }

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

                        int pixel = image.getRGB(sampleX, sampleY);
                        int gray = getGray(pixel);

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

    public BufferedImage transformationThread(BufferedImage image, int[][] mask, int numberOfThreads) {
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

                                    int pixel = image.getRGB(sampleX, sampleY);
                                    int gray = getGray(pixel);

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

    private static void checkThreads(int numberOfThreads) {
        if (numberOfThreads <= 0) {
            throw new IllegalArgumentException("Liczba wątków musi być większa od 0.");
        }
    }

    public BufferedImage transformationLittleThread(BufferedImage image, int[][] mask, int numberOfThreads) {
        checkMask(image,mask);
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

        int actualTasks = Math.min(numberOfThreads, height);
        int rowsPerTask = height / actualTasks;
        int remainderRows = height % actualTasks;

        List<Future<?>> futures = new ArrayList<>(actualTasks);
        int currentStartY = 0;

        try (ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor()) {
            for (int i = 0; i < actualTasks; i++) {
                int extraRow = (i < remainderRows) ? 1 : 0;
                int startY = currentStartY;
                int endY = startY + rowsPerTask + extraRow; // zakres [startY, endY)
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

                                    int pixel = image.getRGB(sampleX, sampleY);
                                    int gray = getGray(pixel);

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
                });

                futures.add(future);
            }

            for (Future<?> future : futures) {
                try {
                    future.get();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    throw new RuntimeException("Przerwano oczekiwanie na zakończenie lekkich wątków.", e);
                } catch (ExecutionException e) {
                    throw new RuntimeException("Błąd podczas przetwarzania obrazu w lekkim wątku.", e.getCause());
                }
            }
        }

        return outputImage;
    }

    private static int getGray(int pixel) {
        return (pixel >> 16) & 0xff;
    }

    private static void checkMask(BufferedImage image, int[][] mask) {
        if (image == null || mask == null || mask.length == 0 || mask[0].length == 0) {
            throw new IllegalArgumentException("Obraz oraz maska nie mogą być puste.");
        }

        int maskHeight = mask.length;
        int maskWidth = mask[0].length;

        for (int[] row : mask) {
            if (row.length != maskWidth) {
                throw new IllegalArgumentException("Wszystkie wiersze maski muszą mieć taką samą szerokość.");
            }
        }
    }

    //Funcion to clamp the value between min and max(corner cases)
    private int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }


}
