import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

public class ImageHelper {

    public static BufferedImage loadImage(String path) throws IOException {
        File file = new File(path);
        if (!file.exists()) {
            throw new IOException("Plik nie istnieje: " + path);
        }

        BufferedImage obraz = ImageIO.read(file);
        if (obraz == null) {
            throw new IOException("Nie udało się wczytać obrazu (nieobsługiwany lub uszkodzony file JPG): " + path);
        }

        return obraz;
    }

    public static void saveImage(BufferedImage image, String path) throws IOException {
        if (image == null) {
            throw new IllegalArgumentException("Obraz nie może być pusty (null).");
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

        boolean zapisano = ImageIO.write(bufferedImage, "jpg", outFile);
        if (!zapisano) {
            throw new IOException("Nie znaleziono writer'a dla formatu JPG.");
        }
    }
}
