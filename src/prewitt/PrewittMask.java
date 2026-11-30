package prewitt;

import java.util.Arrays;

/**
 * Maska Prewitta przechowywana wewnętrznie jako int[][].
 * Wartości w maskach Prewitta to -1, 0 i 1, dlatego tablica int
 * w zupełności wystarcza i nie wymaga operacji na double.
 */
public class PrewittMask {

    private final int[][] values;

    /** Tworzy maskę z podanej tablicy (tablica jest kopiowana). */
    public PrewittMask(int[][] values) {
        if (values == null || values.length == 0 || values[0] == null || values[0].length == 0) {
            throw new IllegalArgumentException("Maska nie może być pusta.");
        }
        int width = values[0].length;
        for (int[] row : values) {
            if (row == null || row.length != width) {
                throw new IllegalArgumentException("Wszystkie wiersze maski muszą mieć taką samą szerokość.");
            }
        }
        this.values = new int[values.length][];
        for (int i = 0; i < values.length; i++) {
            this.values[i] = values[i].clone();
        }
    }

    /**
     * Maskę poziomą (pobudzenie wzdłuż osi X):
     * kolumny po lewej od środka -1, w środku 0, po prawej 1.
     * Dla n=3 daje klasyczną maskę Prewitta [-1, 0, 1].
     */
    public static PrewittMask createHorizontalMask(int n) {
        checkSize(n);
        int[][] mask = new int[n][n];
        int center = n / 2;

        for (int row = 0; row < n; row++) {
            for (int col = 0; col < n; col++) {
                if (col < center) {
                    mask[row][col] = -1;
                } else if (col > center) {
                    mask[row][col] = 1;
                }
            }
        }
        return new PrewittMask(mask);
    }

    /**
     * Maskę pionową (pobudzenie wzdłuż osi Y):
     * wiersze powyżej środka -1, w środku 0, poniżej 1.
     * Dla n=3 daje klasyczną maskę Prewitta [-1, 0, 1]^T.
     */
    public static PrewittMask createVerticalMask(int n) {
        checkSize(n);
        int[][] mask = new int[n][n];
        int center = n / 2;

        for (int row = 0; row < n; row++) {
            int value;
            if (row < center) {
                value = -1;
            } else if (row > center) {
                value = 1;
            } else {
                value = 0;
            }
            Arrays.fill(mask[row], value);
        }
        return new PrewittMask(mask);
    }

    private static void checkSize(int n) {
        if (n < 3 || n % 2 == 0) {
            throw new IllegalArgumentException("Rozmiar maski Prewitta musi być liczbą nieparzystą >= 3.");
        }
    }

    public static void printMask(String title, PrewittMask mask) {
        if (mask == null) {
            throw new IllegalArgumentException("Maska nie może być null.");
        }
        System.out.println("=== " + title + " ===");
        for (int row = 0; row < mask.getHeight(); row++) {
            System.out.print("[ ");
            for (int col = 0; col < mask.getWidth(); col++) {
                System.out.printf("%4d ", mask.get(row, col));
            }
            System.out.println("]");
        }
    }

    public int getHeight() {
        return values.length;
    }

    public int getWidth() {
        return values[0].length;
    }

    public int get(int row, int col) {
        return values[row][col];
    }

    public boolean isSquare() {
        return getHeight() == getWidth();
    }
}
