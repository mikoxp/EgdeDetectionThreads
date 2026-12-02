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
        return transformation(image, mask, 1);
    }
    
    @Override
    protected void transformationFromThreads(BufferedImage image, int width, int height, PrewittMask mask, int actualThreads, int remainderRows, int rowsPerThread, int radiusY, int radiusX, BufferedImage outputImage) {
        List<Future<?>> futures = new ArrayList<>(actualThreads);
        int currentStartY = 0;

        try (ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor()) {
            for (int i = 0; i < actualThreads; i++) {
                int extraRow = (i < remainderRows) ? 1 : 0;
                int startY = currentStartY;
                int endY = startY + rowsPerThread + extraRow; // range [startY, endY)
                currentStartY = endY;

                Future<?> future = executor.submit(() -> {
                    transformationPart(image, mask, startY, endY, width, radiusY, height, radiusX, outputImage);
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
    }

}
