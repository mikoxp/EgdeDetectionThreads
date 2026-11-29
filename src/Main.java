import prewitt.Prewitt;
import prewitt.PrewittAbstract;
import prewitt.PrewittMultiThread;
import prewitt.PrewittVirtualThread;

import java.awt.image.BufferedImage;


private static Map<Integer, Long> test(PrewittAbstract prewittMultiThread, BufferedImage bufferedImage, int[][] p1_large) {
    long startTime;
    long endTime;
    Map<Integer, Long> times = new HashMap<>();
    for (int i = 0; i < 10; i++) {
        System.out.println("Wykonanie watków: " + (i + 1));
        startTime = System.currentTimeMillis();
        prewittMultiThread.transformation(bufferedImage, p1_large, i + 1);
        endTime = System.currentTimeMillis();
        times.put(i + 1, endTime - startTime);
    }
    return times;
}

private static void extracted(Map<Integer, Long> times, Map<Integer, Long> times1, String x) {
    times.keySet().stream().sorted().forEach(key -> {
        System.out.println(x + key + ": " + (times1.get(key) / 1000.0) + " s");
    });
}

void main() throws IOException {
    String input = "image.jpg";
    String output = "output.jpg";
    int[][] p1 = {
            {-1, 0, 1},
            {-1, 0, 1},
            {-1, 0, 1}
    };

    int[][] p1_large = {
            {-1, 0, 0, 0, 0, 0, 0, 0, 1},
            {-1, 0, 0, 0, 0, 0, 0, 0, 1},
            {-1, 0, 0, 0, 0, 0, 0, 0, 1},
            {-1, 0, 0, 0, 0, 0, 0, 0, 1},
            {-1, 0, 0, 0, 0, 0, 0, 0, 1},
            {-1, 0, 0, 0, 0, 0, 0, 0, 1},
            {-1, 0, 0, 0, 0, 0, 0, 0, 1},
            {-1, 0, 0, 0, 0, 0, 0, 0, 1},
            {-1, 0, 0, 0, 0, 0, 0, 0, 1}
    };
    BufferedImage bufferedImage = ImageHelper.loadImage(input);
    Prewitt prewitt = new Prewitt();
    PrewittMultiThread prewittMultiThread = new PrewittMultiThread();
    PrewittVirtualThread prewittVirtualThread = new PrewittVirtualThread();


    long startTime;
    long endTime;
    startTime = System.currentTimeMillis();
    BufferedImage transformation = prewitt.transformation(bufferedImage, p1_large);
    endTime = System.currentTimeMillis();
    ImageHelper.saveImage(transformation, output);

    System.out.println("Czas wykonania bez wielowatkowosci: " + (endTime - startTime) / 1000.0 + " s");

    Map<Integer, Long> times = test(prewittMultiThread, bufferedImage, p1_large);
    extracted(times, times, "Czas wykonania watków ");

    Map<Integer, Long> timesLite = test(prewittVirtualThread, bufferedImage, p1_large);
    extracted(timesLite, times, "Czas wykonania virtualnych watków ");

}

