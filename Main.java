import java.io.FileNotFoundException;
import java.io.PrintWriter;
import java.util.Arrays;
import java.util.Scanner;

public class Main {
    static final int[] UKURAN = {100, 1000, 5000, 10000};
    static final int ULANG = 5;
    static final int BATCH = 1000; // pencarian sangat cepat, diukur per 1000 panggilan
    static int sink;

    static String garis(int... lebar) {
        StringBuilder g = new StringBuilder("+");
        for (int n : lebar) g.append("-".repeat(n + 2)).append("+");
        return g.toString();
    }

    static final String GARIS_SORT = garis(12, 7, 11, 12, 13);
    static final String GARIS_CARI = garis(20, 6, 15, 10, 6, 10, 12);

    public static void main(String[] args) throws FileNotFoundException {
        java.util.Locale.setDefault(java.util.Locale.forLanguageTag("id-ID")); // 10.000
        int[] data = DataGenerator.generate(10000);
        System.out.println("STUDI KASUS: Toko Online (Harga Produk, Rp)");
        System.out.println("\n=== LANGKAH 1: MEMBANGKITKAN DATA ===");
        System.out.println("Jumlah data: " + data.length);
        tampil("Sebelum sorting", data);

        System.out.println("\n=== LANGKAH 2: PROSES SORTING 10.000 DATA ===");
        int[] urut = data.clone();
        for (String nama : new String[]{"Quick", "Merge"}) {
            urut = data.clone();
            Sorting.perbandingan = 0;
            if (nama.equals("Quick")) Sorting.quickSort(urut, 0, urut.length - 1);
            else Sorting.mergeSort(urut, 0, urut.length - 1);
            System.out.println("\n" + nama + " Sort, perbandingan: " + Sorting.perbandingan);
            tampil("Hasilnya", urut);
        }
        System.out.println("\nSedang menguji semua skenario, mohon tunggu...");

        // pemanasan JVM: seluruh eksperimen dijalankan 2x tanpa dicetak
        java.io.PrintStream layar = System.out;
        System.setOut(new java.io.PrintStream(java.io.OutputStream.nullOutputStream()));
        for (int i = 0; i < 2; i++) {
            ujiSorting(data);
            ujiSearching(data);
        }
        System.setOut(layar);
        ujiSorting(data);
        ujiSearching(data);
        System.out.println("\n=== LANGKAH 5: CARI HARGA ===");
        cariManual(urut);
        System.out.println("\nUntuk melihat grafik, jalankan: java Grafik");
    }

    static void tampil(String judul, int[] a) {
        System.out.println(judul + " (10 pertama): "
                + Arrays.toString(Arrays.copyOf(a, 10)));
    }

    // hasil: {waktu ns, jumlah perbandingan}
    static long[] ukurSort(String nama, int[] asal) {
        int[] a = asal.clone();
        Sorting.perbandingan = 0;
        long mulai = System.nanoTime();
        if (nama.equals("Quick")) Sorting.quickSort(a, 0, a.length - 1);
        else Sorting.mergeSort(a, 0, a.length - 1);
        long waktu = System.nanoTime() - mulai;
        for (int i = 1; i < a.length; i++) {
            if (a[i - 1] > a[i]) throw new IllegalStateException("Sorting salah");
        }
        return new long[]{waktu, Sorting.perbandingan};
    }

    static void ujiSorting(int[] data) throws FileNotFoundException {
        try (PrintWriter csv = new PrintWriter("hasil_sorting.csv")) {
            csv.println("algoritma,ukuran,kondisi,waktu_ns,perbandingan");
            System.out.println("\n=== LANGKAH 3: HASIL SORTING (rata-rata " + ULANG + "x) ===");
            System.out.println(GARIS_SORT);
            System.out.printf("| %-12s | %7s | %-11s | %12s | %13s |%n", "Algoritma", "Ukuran", "Kondisi", "Waktu (ns)", "Perbandingan");
            System.out.println(GARIS_SORT);
            for (String nama : new String[]{"Quick", "Merge"}) {
                for (int n : UKURAN) {
                    int[] random = Arrays.copyOf(data, n);
                    int[] asc = random.clone();
                    Arrays.sort(asc);
                    int[] desc = new int[n];
                    for (int i = 0; i < n; i++) desc[i] = asc[n - 1 - i];
                    int[][] kondisi = {random, asc, desc};
                    String[] label = {"Random", "Ascending", "Descending"};
                    for (int k = 0; k < 3; k++) {
                        long total = 0, banding = 0;
                        for (int u = 0; u < ULANG; u++) {
                            long[] h = ukurSort(nama, kondisi[k]);
                            total += h[0];
                            banding = h[1];
                        }
                        String baris = nama + " Sort," + n + "," + label[k] + ","
                                + (total / ULANG) + "," + banding;
                        csv.println(baris);
                        System.out.printf("| %-12s | %,7d | %-11s | %,12d | %,13d |%n",
                                nama + " Sort", n, label[k], total / ULANG, banding);
                    }
                }
                System.out.println(GARIS_SORT);
            }
        }
    }

    static int cari(String nama, int[] a, int target) {
        return nama.equals("Linear") ? Searching.linear(a, target)
                : Searching.interpolation(a, target);
    }

    static void ujiSearching(int[] data) throws FileNotFoundException {
        try (PrintWriter csv = new PrintWriter("hasil_searching.csv")) {
            csv.println("algoritma,ukuran,posisi,target,indeks,waktu_ns,perbandingan");
            System.out.println("\n=== LANGKAH 4: HASIL SEARCHING (rata-rata " + ULANG + "x) ===");
            System.out.println(GARIS_CARI);
            System.out.printf("| %-20s | %6s | %-15s | %10s | %6s | %10s | %12s |%n", "Algoritma", "Ukuran",
                    "Posisi", "Target", "Indeks", "Waktu (ns)", "Perbandingan");
            System.out.println(GARIS_CARI);
            for (int n : UKURAN) {
                int[] a = Arrays.copyOf(data, n);
                Arrays.sort(a); // data dan target sama untuk kedua algoritma
                int hilang = a[n / 2] + 1;
                while (Arrays.binarySearch(a, hilang) >= 0) hilang++;
                int[] target = {a[0], a[n / 2], a[n - 1], hilang};
                String[] label = {"Awal", "Tengah", "Akhir", "Tidak ditemukan"};
                for (String nama : new String[]{"Linear", "Interpolation"}) {
                    for (int k = 0; k < 4; k++) {
                        for (int i = 0; i < 2000; i++) sink += cari(nama, a, target[k]);
                        long total = 0;
                        for (int u = 0; u < ULANG; u++) {
                            long mulai = System.nanoTime();
                            for (int i = 0; i < BATCH; i++) sink += cari(nama, a, target[k]);
                            total += (System.nanoTime() - mulai) / BATCH;
                        }
                        Searching.perbandingan = 0;
                        int indeks = cari(nama, a, target[k]);
                        String baris = nama + " Search," + n + "," + label[k] + ","
                                + target[k] + "," + indeks + "," + (total / ULANG)
                                + "," + Searching.perbandingan;
                        csv.println(baris);
                        System.out.printf("| %-20s | %,6d | %-15s | %,10d | %6d | %,10d | %,12d |%n", nama + " Search",
                                n, label[k], target[k], indeks, total / ULANG, Searching.perbandingan);
                    }
                }
                System.out.println(GARIS_CARI);
            }
        }
    }

    static void cariManual(int[] urut) {
        Scanner in = new Scanner(System.in);
        System.out.print("\nMasukkan harga yang dicari (bukan angka = keluar): ");
        while (in.hasNextInt()) {
            int target = in.nextInt();
            for (String nama : new String[]{"Linear", "Interpolation"}) {
                Searching.perbandingan = 0;
                long mulai = System.nanoTime();
                int indeks = cari(nama, urut, target);
                long waktu = System.nanoTime() - mulai;
                System.out.println(nama + " Search: "
                        + (indeks >= 0 ? "ditemukan di indeks " + indeks : "tidak ditemukan")
                        + " | perbandingan " + Searching.perbandingan + " | " + waktu + " ns");
            }
            System.out.print("\nMasukkan harga yang dicari (bukan angka = keluar): ");
        }
    }
}