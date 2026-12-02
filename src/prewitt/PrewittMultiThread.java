package prewitt;

import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;

public class PrewittMultiThread extends PrewittAbstract {

    @Override
    public BufferedImage transformation(BufferedImage image, PrewittMask mask) {
        return transformation(image, mask, 1);
    }

    @Override
    protected void transformationFromThreads(BufferedImage image, int width,int height, PrewittMask mask, int actualThreads, int remainderRows, int rowsPerThread, int radiusY,  int radiusX, BufferedImage outputImage) {
        List<Thread> threads = new ArrayList<>(actualThreads);
        final Throwable[] threadError = new Throwable[1];

        int currentStartY = 0;
        for (int i = 0; i < actualThreads; i++) {
            int extraRow = (i < remainderRows) ? 1 : 0;
            int startY = currentStartY;
            int endY = startY + rowsPerThread + extraRow; // range [startY, endY)
            currentStartY = endY;

            Thread thread = new Thread(() -> {
                try {
                    transformationPart(image, mask, startY, endY, width, radiusY, height, radiusX, outputImage);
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
                throw new RuntimeException("Interrupted while waiting for threads to finish.", e);
            }
        }

        if (threadError[0] != null) {
            throw new RuntimeException("Error while processing the image in a thread.", threadError[0]);
        }
    }
}
