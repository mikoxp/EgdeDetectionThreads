import prewitt.PrewittTransformation;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;

//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
void main() throws IOException {
    String input="image.jpg";
    String output="output.jpg";
    int[][] p1 = {
            {-1,  0,  1},
            {-1,  0,  1},
            {-1,  0,  1}
    };

    int[][] p1_large = {
            {-1,  0, 0, 0, 0, 0, 0, 0,  1},
            {-1,  0, 0, 0, 0, 0, 0, 0,  1},
            {-1,  0, 0, 0, 0, 0, 0, 0,  1},
            {-1,  0, 0, 0, 0, 0, 0, 0,  1},
            {-1,  0, 0, 0, 0, 0, 0, 0,  1},
            {-1,  0, 0, 0, 0, 0, 0, 0,  1},
            {-1,  0, 0, 0, 0, 0, 0, 0,  1},
            {-1,  0, 0, 0, 0, 0, 0, 0,  1},
            {-1,  0, 0, 0, 0, 0, 0, 0,  1}
    };
    BufferedImage bufferedImage = loadImage(input);
    PrewittTransformation prewitt = new PrewittTransformation();
    long startTime;
    long endTime;
    startTime=System.currentTimeMillis();
    BufferedImage transformation = prewitt.transformation(bufferedImage, p1_large);
    endTime=System.currentTimeMillis();
    Map<Integer,Long> times=new HashMap<>();
    times.put(0, endTime-startTime);
    for(int i=0;i<10;i++){
        System.out.println("Wykonanie watków: " + (i+1));
        startTime=System.currentTimeMillis();
        transformation = prewitt.transformationThread(bufferedImage, p1_large,i+1);
        endTime=System.currentTimeMillis();
        times.put(i+1, endTime-startTime);
    }
    times.keySet().stream().sorted().forEach(key -> {
        System.out.println("Czas wykonania watków[base] " + key + ": " + (times.get(key) / 1000.0) + " s");
    });
    Map<Integer,Long> timesLite=new HashMap<>();
    for(int i=0;i<10;i++){
        System.out.println("Wykonanie watków: " + (i+1));
        startTime=System.currentTimeMillis();
        transformation = prewitt.transformationLittleThread(bufferedImage, p1_large,i+1);
        endTime=System.currentTimeMillis();
        timesLite.put(i+1, endTime-startTime);
    }
    times.keySet().stream().sorted().forEach(key -> {
        System.out.println("Czas wykonania watków[base] " + key + ": " + (times.get(key) / 1000.0) + " s");
    });
    saveImage(transformation, output);
}

public static BufferedImage loadImage(String sciezka) throws IOException {
    File plik = new File(sciezka);
    if (!plik.exists()) {
        throw new IOException("Plik nie istnieje: " + sciezka);
    }

    BufferedImage obraz = ImageIO.read(plik);
    if (obraz == null) {
        throw new IOException("Nie udało się wczytać obrazu (nieobsługiwany lub uszkodzony plik JPG): " + sciezka);
    }

    return obraz;
}

        public static void saveImage(BufferedImage obraz, String sciezka) throws IOException {
            if (obraz == null) {
                throw new IllegalArgumentException("Obraz nie może być pusty (null).");
            }

            // Dla formatu JPG najlepiej użyć obrazu bez kanału alfa (np. TYPE_INT_RGB),
            // aby uniknąć przekłamań kolorów przy niektórych plikach wejściowych.
            BufferedImage obrazRGB = new BufferedImage(
                    obraz.getWidth(),
                    obraz.getHeight(),
                    BufferedImage.TYPE_INT_RGB
            );
            obrazRGB.getGraphics().drawImage(obraz, 0, 0, null);

            File plikWyjsciowy = new File(sciezka);

            // Tworzy katalogi nadrzędne, jeśli jeszcze nie istnieją
            File katalogNadrzedny = plikWyjsciowy.getParentFile();
            if (katalogNadrzedny != null && !katalogNadrzedny.exists()) {
                katalogNadrzedny.mkdirs();
            }

            boolean zapisano = ImageIO.write(obrazRGB, "jpg", plikWyjsciowy);
            if (!zapisano) {
                throw new IOException("Nie znaleziono writer'a dla formatu JPG.");
            }
        }