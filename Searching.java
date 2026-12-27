public class Searching {
    // Setiap pemeriksaan nilai array terhadap target dihitung 1
    public static long perbandingan;

    public static int linear(int[] a, int target) {
        for (int i = 0; i < a.length; i++) {
            perbandingan++;
            if (a[i] == target) return i;
        }
        return -1;
    }

    // Syarat: array sudah terurut ascending
    public static int interpolation(int[] a, int target) {
        int low = 0, high = a.length - 1;
        while (low <= high) {
            perbandingan++;
            if (target < a[low]) break;
            perbandingan++;
            if (target > a[high]) break;

            int pos = low;
            if (a[high] != a[low]) {
                // long agar perkalian tidak overflow
                pos = low + (int) (((long) target - a[low]) * (high - low)
                        / (a[high] - a[low]));
            }
            perbandingan++;
            if (a[pos] == target) return pos;
            perbandingan++;
            if (a[pos] < target) low = pos + 1;
            else high = pos - 1;
        }
        return -1;
    }
}
