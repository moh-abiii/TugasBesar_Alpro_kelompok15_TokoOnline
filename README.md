# Tugas Besar Algoritma Pemrograman: Toko Online

**Kelompok 15 (ALPRO B)**

```
Adrian Ramli              202510370110026
Moh. Abdillah Rumasilan   202510370110010
```

Perbandingan **Quick Sort vs Merge Sort** dan **Linear Search vs Interpolation Search** pada data harga produk (Rp5.000 - Rp20.000.000).

## Struktur
- `DataGenerator.java` : membangkitkan 10.000 data (`Random(42)`)
- `Sorting.java` : Quick Sort dan Merge Sort
- `Searching.java` : Linear Search dan Interpolation Search
- `Main.java` : pengujian, pengukuran, dan pencarian manual
- `Grafik.java` : menampilkan 4 grafik dari file CSV
- `hasil_sorting.csv`, `hasil_searching.csv` : hasil pengujian

## Cara menjalankan (JDK 17+)
```
javac *.java
java DataGenerator
java Main
```
Di `Main`, ketik harga yang dicari, atau huruf untuk keluar.

## Cara melihat grafik
1. Pastikan `hasil_sorting.csv` dan `hasil_searching.csv` sudah ada. Kalau belum, jalankan `Main` dulu.
2. Jalankan `Grafik.java`: klik tombol **Run** di VS Code, atau ketik:
   ```
   java Grafik
   ```
3. Jendela grafik akan terbuka. Klik tab di atasnya untuk berpindah:
   - **Grafik 1**: waktu sorting (data random)
   - **Grafik 2**: jumlah perbandingan sorting (data random)
   - **Grafik 3**: waktu searching (target tidak ditemukan)
   - **Grafik 4**: jumlah perbandingan searching (target tidak ditemukan)

## Catatan
- Setiap `Main` dijalankan, kedua file CSV ditimpa dengan hasil baru.
- Waktu eksekusi bisa berbeda dengan laporan karena pengaruh JVM dan kondisi komputer. Jumlah perbandingan tetap sama.