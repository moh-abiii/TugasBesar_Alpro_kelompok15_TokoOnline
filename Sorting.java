public class Sorting {
    public static long perbandingan;

    // Quick Sort, pivot elemen tengah (aman untuk data ascending/descending)
    public static void quickSort(int[] a, int low, int high) {
        while (low < high) {
            int p = partisi(a, low, high);
            // rekursi pada bagian yang lebih kecil agar stack tidak dalam
            if (p - low < high - p) {
                quickSort(a, low, p - 1);
                low = p + 1;
            } else {
                quickSort(a, p + 1, high);
                high = p - 1;
            }
        }
    }

    private static int partisi(int[] a, int low, int high) {
        tukar(a, low + (high - low) / 2, high);
        int pivot = a[high];
        int i = low - 1;
        for (int j = low; j < high; j++) {
            perbandingan++;
            if (a[j] <= pivot) tukar(a, ++i, j);
        }
        tukar(a, i + 1, high);
        return i + 1;
    }

    private static void tukar(int[] a, int i, int j) {
        int t = a[i];
        a[i] = a[j];
        a[j] = t;
    }

    // Merge Sort
    public static void mergeSort(int[] a, int low, int high) {
        if (low >= high) return;
        int mid = low + (high - low) / 2;
        mergeSort(a, low, mid);
        mergeSort(a, mid + 1, high);
        merge(a, low, mid, high);
    }

    private static void merge(int[] a, int low, int mid, int high) {
        int[] kiri = new int[mid - low + 1];
        int[] kanan = new int[high - mid];
        for (int i = 0; i < kiri.length; i++) kiri[i] = a[low + i];
        for (int j = 0; j < kanan.length; j++) kanan[j] = a[mid + 1 + j];
        int i = 0, j = 0, k = low;
        while (i < kiri.length && j < kanan.length) {
            perbandingan++;
            if (kiri[i] <= kanan[j]) a[k++] = kiri[i++];
            else a[k++] = kanan[j++];
        }
        while (i < kiri.length) a[k++] = kiri[i++];
        while (j < kanan.length) a[k++] = kanan[j++];
    }
}
