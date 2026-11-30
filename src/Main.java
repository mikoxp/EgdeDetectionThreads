import prewitt.Prewitt;
import prewitt.PrewittAbstract;
import prewitt.PrewittMask;
import prewitt.PrewittMultiThread;
import prewitt.PrewittVirtualThread;

import java.awt.image.BufferedImage;


private static Map<Integer, Long> test(int numberOfThreads,PrewittAbstract prewittMultiThread, BufferedImage bufferedImage, PrewittMask p1_large) {
    long startTime;
    long endTime;
    if(numberOfThreads<=0){
        throw new IllegalArgumentException("Liczba wątków musi być większa od 0.");
    }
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
    int numberOfThreads = 2;
    int maskSize = 9;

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
    noThreadsTimes.put(1,l );
    System.out.println("Czas wykonania bez wielowatkowosci: " + l/ 1000.0 + " s");

    Map<Integer, Long> times = test(numberOfThreads,prewittMultiThread, bufferedImage, p1);
    writeTimes(times, "Czas wykonania watków ");

    Map<Integer, Long> timesVirtual = test(numberOfThreads,prewittVirtualThread, bufferedImage, p1);
    writeTimes(timesVirtual, "Czas wykonania virtualnych watków ");

    createChart(noThreadsTimes,times, timesVirtual);

}

private static void createChart(Map<Integer, Long> noThreadsTimes, Map<Integer, Long> times, Map<Integer, Long> timesVirtual) throws IOException {
    Chart chart = new Chart("Czas wykonania transformacji Prewitta");
    chart.addSeries("Bez wątków", noThreadsTimes);
    chart.addSeries("Wątki platformowe", times);
    chart.addSeries("Wątki wirtualne", timesVirtual);

    // nazwa pliku od maksymalnej liczby wątków w danych, np. chart_t10.jpg
    List<Map<Integer, Long>> allSeries = new ArrayList<>();
    allSeries.add(noThreadsTimes);
    allSeries.add(times);
    allSeries.add(timesVirtual);
    String baseName = "chart_t" + maxThreads(allSeries);

    try {
        chart.saveToFile(baseName + ".jpg");
        System.out.println("Zapisano wykres: " + baseName + ".jpg");
    } catch (IOException e) {
        System.err.println("Nie udało się zapisać wykresu: " + e.getMessage());
    }

    ValuesDoc doc = new ValuesDoc("Czas wykonania transformacji Prewitta");
    doc.addSeries("Bez wątków", noThreadsTimes);
    doc.addSeries("Wątki platformowe", times);
    doc.addSeries("Wątki wirtualne", timesVirtual);
    try {
        doc.saveToFile(baseName + ".doc");
        System.out.println("Zapisano tabelę wartości: " + baseName + ".doc");
    } catch (IOException e) {
        System.err.println("Nie udało się zapisać tabeli: " + e.getMessage());
    }

    chart.showChart();
}

/** Maksymalny klucz (liczba wątków) spośród podanych serii. */
private static int maxThreads(List<Map<Integer, Long>> series) {
    int max = 0;
    for (Map<Integer, Long> map : series) {
        for (Integer key : map.keySet()) {
            if (key != null && key > max) {
                max = key;
            }
        }
    }
    return max;
}

