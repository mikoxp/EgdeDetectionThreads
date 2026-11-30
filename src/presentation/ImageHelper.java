package presentation;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

public class ImageHelper {

    public static BufferedImage loadImage(String path) throws IOException {
        File file = new File(path);
        if (!file.exists()) {
            throw new IOException("File does not exist: " + path);
        }

        BufferedImage image = ImageIO.read(file);
        if (image == null) {
            throw new IOException("Could not load image (unsupported or corrupted JPG file): " + path);
        }

        return image;
    }

    public static void saveImage(BufferedImage image, String path) throws IOException {
        if (image == null) {
            throw new IllegalArgumentException("Image must not be null.");
        }
        BufferedImage bufferedImage = new BufferedImage(
                image.getWidth(),
                image.getHeight(),
                BufferedImage.TYPE_INT_RGB
        );
        bufferedImage.getGraphics().drawImage(image, 0, 0, null);

        File outFile = new File(path);

        File parentFile = outFile.getParentFile();
        if (parentFile != null && !parentFile.exists()) {
            parentFile.mkdirs();
        }

        boolean saved = ImageIO.write(bufferedImage, "jpg", outFile);
        if (!saved) {
            throw new IOException("No writer found for the JPG format.");
        }
    }
}
