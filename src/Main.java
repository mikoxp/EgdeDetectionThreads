import prewitt.Prewitt;
import prewitt.PrewittAbstract;
import prewitt.PrewittMask;
import prewitt.PrewittMultiThread;
import prewitt.PrewittVirtualThread;

import java.awt.image.BufferedImage;


private static Map<Integer, Long> test(PrewittAbstract prewittMultiThread, BufferedImage bufferedImage, PrewittMask p1_large) {
    long startTime;
    long endTime;
    Map<Integer, Long> times = new HashMap<>();
    for (int i = 0; i < 10; i++) {
        waitAndClearThreads();
        System.out.println("Wykonanie watków: " + (i + 1));
        startTime = System.currentTimeMillis();
        prewittMultiThread.transformation(bufferedImage, p1_large, i + 1);
        endTime = System.currentTimeMillis();
        times.put(i + 1, endTime - startTime);
    }
    return times;
}

private static void waitAndClearThreads() {
    try {
        Thread.sleep(1000);
    } catch (InterruptedException e) {
        e.printStackTrace();
    }
    System.gc();
}

private static void writeTimes(Map<Integer, Long> times, String text) {
    times.keySet().stream().sorted().forEach(key -> {
        System.out.println(text + key + ": " + (times.get(key) / 1000.0) + " s");
    });
}

void main() throws IOException {
    String input = "image.jpg";
//    String input = "foto.jpg";
    String output = "output.jpg";
    PrewittMask p1 = PrewittMask.createHorizontalMask(3);

    PrewittMask p1_large = PrewittMask.createHorizontalMask(9);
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
    writeTimes(times, "Czas wykonania watków ");

    Map<Integer, Long> timesVirtual = test(prewittVirtualThread, bufferedImage, p1_large);
    writeTimes(timesVirtual, "Czas wykonania virtualnych watków ");

    Chart chart = new Chart("Czas wykonania transformacji Prewitta");
    chart.addSeries("Wątki platformowe", times);
    chart.addSeries("Wątki wirtualne", timesVirtual);
    chart.showChart();

}

