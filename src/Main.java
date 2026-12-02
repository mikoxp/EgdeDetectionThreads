import presentation.Chart;
import presentation.ImageHelper;
import presentation.ValuesDoc;
import prewitt.*;

import java.awt.image.BufferedImage;


private static Map<Integer, Long> test(int numberOfThreads, PrewittMultiThreadAbstract prewittMultiThread, BufferedImage bufferedImage, PrewittMask p1_large) {
    long startTime;
    long endTime;
    if (numberOfThreads <= 0) {
        throw new IllegalArgumentException("Number of threads must be greater than 0.");
    }
    Map<Integer, Long> times = new HashMap<>();
    for (int i = 0; i < numberOfThreads; i++) {
        waitAndClearThreads();
        System.out.println("Thread run: " + (i + 1));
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

private static void createChart(Map<Integer, Long> noThreadsTimes, Map<Integer, Long> times, Map<Integer, Long> timesVirtual, int maskSize, int numberOfT) throws IOException {
    Chart chart = new Chart("Prewitt transformation execution time");
    chart.addSeries("Without threads", noThreadsTimes);
    chart.addSeries("Platform threads", times);
    chart.addSeries("Virtual threads", timesVirtual);

    String baseName = "chart_t" + numberOfT + "_m" + maskSize;

    try {
        chart.saveToFile(baseName + ".jpg");
        System.out.println("presentation.Chart saved: " + baseName + ".jpg");
    } catch (IOException e) {
        System.err.println("Failed to save chart: " + e.getMessage());
    }

    ValuesDoc doc = new ValuesDoc("Prewitt transformation execution time");
    doc.addSeries("Without threads", noThreadsTimes);
    doc.addSeries("Platform threads", times);
    doc.addSeries("Virtual threads", timesVirtual);
    try {
        doc.saveToFile(baseName + ".doc");
        System.out.println("Values table saved: " + baseName + ".doc");
    } catch (IOException e) {
        System.err.println("Failed to save table: " + e.getMessage());
    }

    chart.showChart();
}

void main() throws IOException {
    String input = "image.jpg";
    input = "photo.jpg";
    String output = "output.jpg";
    int numberOfThreads = 2;
    numberOfThreads = Runtime.getRuntime().availableProcessors();
//    numberOfThreads=15;
    int maskSize = 3;

    PrewittMask p1 = PrewittMask.createHorizontalMask(maskSize);
    BufferedImage bufferedImage = ImageHelper.loadImage(input);
    Prewitt prewitt = new Prewitt();
    PrewittMultiThread prewittMultiThread = new PrewittMultiThread();
    PrewittVirtualThread prewittVirtualThread = new PrewittVirtualThread();


    long startTime;
    long endTime;
    startTime = System.currentTimeMillis();
    BufferedImage transformation = prewitt.transformation(bufferedImage, p1);
    endTime = System.currentTimeMillis();
    ImageHelper.saveImage(transformation, output);
    Map<Integer, Long> noThreadsTimes = new HashMap<>();
    long l = endTime - startTime;
    noThreadsTimes.put(1, l);
    System.out.println("Time without multithreading: " + l / 1000.0 + " s");

    Map<Integer, Long> times = test(numberOfThreads, prewittMultiThread, bufferedImage, p1);
    writeTimes(times, "Platform thread time ");

    Map<Integer, Long> timesVirtual = test(numberOfThreads, prewittVirtualThread, bufferedImage, p1);
    writeTimes(timesVirtual, "Virtual thread time ");

    createChart(noThreadsTimes, times, timesVirtual, maskSize, numberOfThreads);

}

