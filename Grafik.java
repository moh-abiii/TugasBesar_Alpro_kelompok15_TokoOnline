import java.awt.*;
import java.io.*;
import java.nio.file.*;
import java.util.*;
import javax.swing.*;

// Menampilkan 4 grafik langsung dari hasil pengujian (tanpa file gambar)
public class Grafik extends JPanel {
    private final String judul;
    private final String[] nama;
    private final long[][] nilai; // [algoritma][ukuran]
    private final boolean log;
    private final String sumbuY;

    private Grafik(String judul, String file, String[] nama, int kolomKondisi,
                   String kondisi, int kolomNilai, boolean log) throws IOException {
        this.judul = judul;
        this.sumbuY = (kolomNilai == 3 || kolomNilai == 5 ? "Waktu (ns)" : "Perbandingan")
                + (log ? " (skala log)" : "");
        this.nama = nama;
        this.log = log;
        nilai = new long[2][4];
        for (String baris : Files.readAllLines(Paths.get(file))) {
            String[] k = baris.split(",");
            int a = Arrays.asList(nama).indexOf(k[0]);
            if (a < 0 || !k[kolomKondisi].equals(kondisi)) continue;
            int u = Arrays.asList("100", "1000", "5000", "10000").indexOf(k[1]);
            nilai[a][u] = Long.parseLong(k[kolomNilai]);
        }
        setBackground(Color.WHITE);
    }

    // teks rata tengah pada posisi x
    private static void tengah(Graphics2D g, String t, int x, int y) {
        g.drawString(t, x - g.getFontMetrics().stringWidth(t) / 2, y);
    }

    private static String angka(long v) {
        return String.format(Locale.forLanguageTag("id-ID"), "%,d", v);
    }

    @Override
    protected void paintComponent(Graphics g0) {
        super.paintComponent(g0);
        Graphics2D g = (Graphics2D) g0;
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        Color[] warna = {new Color(154, 169, 188), new Color(23, 63, 107)};
        String[] ukuran = {"100", "1.000", "5.000", "10.000"};
        int kiri = 90, atas = 100, dasar = getHeight() - 65;
        int lebarArea = getWidth() - kiri - 30, tinggi = dasar - atas, lebar = lebarArea / 4;

        long maks = 1;
        for (long[] a : nilai) for (long v : a) maks = Math.max(maks, v);
        // batas atas sumbu Y yang bulat
        double pangkat = Math.pow(10, Math.floor(Math.log10(maks)));
        double batas = log ? pangkat * 10 : Math.ceil(maks * 1.1 / pangkat) * pangkat;

        g.setColor(Color.BLACK);
        g.setFont(new Font("SansSerif", Font.BOLD, 19));
        tengah(g, judul, getWidth() / 2, 34);
        g.setFont(new Font("SansSerif", Font.PLAIN, 14));
        for (int a = 0; a < 2; a++) {
            int x = getWidth() / 2 - 170 + a * 190;
            g.setColor(warna[a]);
            g.fillRect(x, 54, 32, 12);
            g.setColor(Color.BLACK);
            g.drawString(nama[a], x + 42, 65);
        }

        // garis horizontal dan angka sumbu Y
        int jumlah = log ? (int) Math.round(Math.log10(batas)) : 5;
        g.setFont(new Font("SansSerif", Font.PLAIN, 12));
        for (int i = 0; i <= jumlah; i++) {
            int y = dasar - i * tinggi / jumlah;
            long v = log ? Math.round(Math.pow(10, i)) : Math.round(batas * i / jumlah);
            g.setColor(new Color(203, 213, 225));
            g.drawLine(kiri, y, kiri + lebarArea, y);
            g.setColor(Color.BLACK);
            String t = angka(v);
            g.drawString(t, kiri - 8 - g.getFontMetrics().stringWidth(t), y + 4);
        }
        g.drawLine(kiri, dasar, kiri + lebarArea, dasar);

        for (int u = 0; u < 4; u++) {
            int pusat = kiri + u * lebar + lebar / 2;
            int batang = (int) (lebar * 0.36);
            for (int a = 0; a < 2; a++) {
                long v = nilai[a][u];
                double bagian = log ? Math.log10(Math.max(v, 1)) / Math.log10(batas) : v / batas;
                int h = (int) (bagian * tinggi);
                int x = a == 0 ? pusat - batang - 3 : pusat + 3;
                g.setColor(warna[a]);
                g.fillRect(x, dasar - h, batang, h);
                g.setColor(Color.BLACK);
                tengah(g, angka(v), x + batang / 2, dasar - h - 6);
            }
            tengah(g, ukuran[u], pusat, dasar + 20);
        }
        tengah(g, "Ukuran data (n)", kiri + lebarArea / 2, dasar + 46);
        Graphics2D putar = (Graphics2D) g.create();
        putar.rotate(-Math.PI / 2);
        tengah(putar, sumbuY, -(atas + tinggi / 2), 20);
        putar.dispose();
    }

    // jalankan class ini untuk menampilkan grafik: java Grafik
    public static void main(String[] args) throws IOException {
        tampilkan();
    }

    private static JFrame jendela;

    public static void tampilkan() throws IOException {
        if (jendela != null && jendela.isDisplayable()) return; // sudah terbuka
        String[] s = {"Quick Sort", "Merge Sort"};
        String[] c = {"Linear Search", "Interpolation Search"};
        Grafik[] g = {
            new Grafik("Grafik 1. Waktu Sorting Data Random", "hasil_sorting.csv", s, 2, "Random", 3, false),
            new Grafik("Grafik 2. Jumlah Perbandingan Sorting Data Random", "hasil_sorting.csv", s, 2, "Random", 4, false),
            new Grafik("Grafik 3. Waktu Searching (Target Tidak Ditemukan)", "hasil_searching.csv", c, 2, "Tidak ditemukan", 5, true),
            new Grafik("Grafik 4. Perbandingan Searching (Target Tidak Ditemukan)", "hasil_searching.csv", c, 2, "Tidak ditemukan", 6, true)
        };
        jendela = new JFrame("Grafik Kelompok 15 - Toko Online");
        JTabbedPane tab = new JTabbedPane();
        for (int i = 0; i < g.length; i++) tab.addTab("Grafik " + (i + 1), g[i]);
        jendela.add(tab);
        jendela.setSize(1000, 650);
        jendela.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        jendela.setLocationRelativeTo(null);
        jendela.setVisible(true);
    }
}