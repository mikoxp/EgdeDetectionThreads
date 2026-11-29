package prewitt;

import java.awt.image.BufferedImage;

public abstract class PrewittAbstract {

    public abstract BufferedImage transformation(BufferedImage image, int[][] mask);

    public abstract BufferedImage transformation(BufferedImage image, int[][] mask, int numberOfThreads);

    protected int getWhiteBlackColor(BufferedImage image, int sampleX, int sampleY) {
        int pixel = image.getRGB(sampleX, sampleY);
        return getGray(pixel);
    }

    protected int getGray(int pixel) {
        return (pixel >> 16) & 0xff;
    }

    protected void checkThreads(int numberOfThreads) {
        if (numberOfThreads <= 0) {
            throw new IllegalArgumentException("Liczba wątków musi być większa od 0.");
        }
    }


    protected void checkNotNull(BufferedImage image, int[][] mask) {
        if (image == null || mask == null || mask.length == 0 || mask[0].length == 0) {
            throw new IllegalArgumentException("Obraz oraz maska nie mogą być puste.");
        }
    }


    protected void checkMask(BufferedImage image, int[][] mask) {

        int maskWidth = mask[0].length;

        for (int[] row : mask) {
            if (row.length != maskWidth) {
                throw new IllegalArgumentException("Wszystkie wiersze maski muszą mieć taką samą szerokość.");
            }
        }

    }

    //Funcion to clamp the value between min and max(corner cases)
    protected int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }
}
