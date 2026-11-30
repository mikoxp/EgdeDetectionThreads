package prewitt;

import java.util.Arrays;

/**
 * Prewitt mask stored internally as int[][].
 * Prewitt mask values are -1, 0 and 1, so an int array is
 * sufficient and no double arithmetic is needed.
 */
public class PrewittMask {

    private final int[][] values;

    /** Creates a mask from the given array (the array is copied). */
    public PrewittMask(int[][] values) {
        if (values == null || values.length == 0 || values[0] == null || values[0].length == 0) {
            throw new IllegalArgumentException("Mask must not be empty.");
        }
        int width = values[0].length;
        for (int[] row : values) {
            if (row == null || row.length != width) {
                throw new IllegalArgumentException("All mask rows must have the same width.");
            }
        }
        this.values = new int[values.length][];
        for (int i = 0; i < values.length; i++) {
            this.values[i] = values[i].clone();
        }
    }

    /**
     * Horizontal mask (stimulus along the X axis):
     * columns left of the centre are -1, the centre is 0, right of it is 1.
     * For n=3 it yields the classic Prewitt mask [-1, 0, 1].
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
     * Vertical mask (stimulus along the Y axis):
     * rows above the centre are -1, the centre is 0, below it is 1.
     * For n=3 it yields the classic Prewitt mask [-1, 0, 1]^T.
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
            throw new IllegalArgumentException("Prewitt mask size must be an odd number >= 3.");
        }
    }

    public static void printMask(String title, PrewittMask mask) {
        if (mask == null) {
            throw new IllegalArgumentException("Mask must not be null.");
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
