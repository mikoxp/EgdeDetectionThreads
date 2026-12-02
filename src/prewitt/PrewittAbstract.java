package prewitt;

import java.awt.image.BufferedImage;

public abstract class PrewittAbstract {

    public abstract BufferedImage transformation(BufferedImage image, PrewittMask mask);

    protected int getWhiteBlackColor(BufferedImage image, int sampleX, int sampleY) {
        int pixel = image.getRGB(sampleX, sampleY);
        return getGray(pixel);
    }

    protected int getGray(int pixel) {
        return (pixel >> 16) & 0xff;
    }

    protected void checkNotNull(BufferedImage image, PrewittMask mask) {
        if (image == null || mask == null) {
            throw new IllegalArgumentException("Image and mask must not be null.");
        }
    }

    //Function to clamp the value between min and max(corner cases)
    public int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }
}
