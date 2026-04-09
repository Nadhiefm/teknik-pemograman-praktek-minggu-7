
import java.util.Scanner;

public class PenjumlahanParalel {

    // totalSum adalah resource bersama (shared state)
    // volatile memastikan perubahan nilai terlihat oleh semua thread
    // (tanpa volatile, thread bisa membaca nilai lama dari cache CPU)
    private static volatile long totalSum = 0;

    // Object khusus untuk lock, dipakai di synchronized block
    private static final Object lock = new Object();

    public static void main(String[] args) throws InterruptedException {
        Scanner scanner = new Scanner(System.in);

        // ── Input ──────────────────────────────────────────────
        System.out.print("Masukkan jumlah thread : ");
        int jumlahThread = scanner.nextInt();

        System.out.print("Masukkan angka akhir   : ");
        long angkaAkhir = scanner.nextLong();
        scanner.close();

        // ── Validasi ───────────────────────────────────────────
        if (jumlahThread <= 0 || angkaAkhir <= 0) {
            System.out.println("Input harus lebih besar dari 0!");
            return;
        }
        if (jumlahThread > angkaAkhir) {
            // Tidak perlu lebih banyak thread dari elemen yang ada
            jumlahThread = (int) angkaAkhir;
            System.out.println("Jumlah thread disesuaikan menjadi: " + jumlahThread);
        }

        System.out.println("\n=== Penjumlahan Paralel 1 sampai " + angkaAkhir
                + " dengan " + jumlahThread + " thread ===\n");

        // ── Hitung ukuran chunk per thread ────────────────────
        // Setiap thread mendapat bagian range yang kira-kira sama rata
        long chunkSize = angkaAkhir / jumlahThread;

        // ── Buat dan jalankan semua thread ────────────────────
        Thread[] threads = new Thread[jumlahThread];

        for (int i = 0; i < jumlahThread; i++) {
            // Tentukan batas bawah dan atas untuk thread ke-i
            final long batasBawah = (i * chunkSize) + 1;
            // Thread terakhir mengambil sisa jika angkaAkhir tidak habis dibagi
            final long batasAtas = (i == jumlahThread - 1) ? angkaAkhir : (i + 1) * chunkSize;
            final int nomorThread = i + 1;

            threads[i] = new Thread(() -> {
                // ── Komputasi parsial (tidak perlu synchronized) ──
                // Setiap thread menghitung di variabel lokalnya sendiri
                // → tidak ada konflik antar thread di bagian ini
                long partialSum = 0;
                System.out.println("Thread-" + nomorThread
                        + " mulai menjumlahkan " + batasBawah + " sampai " + batasAtas);

                for (long j = batasBawah; j <= batasAtas; j++) {
                    partialSum += j;
                }

                System.out.println("Thread-" + nomorThread
                        + " selesai. Hasil parsial = " + partialSum);

                // ── Gabungkan hasil ke totalSum (perlu synchronized) ──
                // Hanya 1 thread yang boleh masuk blok ini sekaligus
                // agar operasi += pada totalSum tidak terjadi secara bersamaan
                // (race condition) yang bisa menghasilkan nilai salah
                synchronized (lock) {
                    totalSum += partialSum;
                }
            }, "Thread-" + nomorThread);

            threads[i].start(); // Mulai eksekusi thread
        }

        // ── Tunggu semua thread selesai ───────────────────────
        // join() memblokir main thread sampai thread tersebut selesai
        for (Thread t : threads) {
            t.join();
        }

        // ── Tampilkan hasil ───────────────────────────────────
        System.out.println("\n=== HASIL AKHIR ===");
        System.out.println("Total penjumlahan 1 sampai " + angkaAkhir + " = " + totalSum);

        // Verifikasi dengan rumus matematika: n*(n+1)/2
        long expected = angkaAkhir * (angkaAkhir + 1) / 2;
        System.out.println("Verifikasi (rumus n*(n+1)/2)          = " + expected);
        System.out.println("Hasil " + (totalSum == expected ? "BENAR" : "SALAH") + "!");
    }
}
