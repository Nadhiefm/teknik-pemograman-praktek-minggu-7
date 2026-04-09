
class Account {
    // Setiap akun punya id unik untuk menentukan urutan penguncian
    final int id;
    int balance = 150;

    Account(int id) {
        this.id = id;
    }
}

public class TransferFulus {

    // Method transfer yang aman dari deadlock
    // Selalu mengunci akun dengan id lebih kecil terlebih dahulu
    static void transfer(Account dari, Account ke, int jumlah) {
        // Tentukan urutan penguncian berdasarkan id akun
        Account lockPertama = dari.id < ke.id ? dari : ke;
        Account lockKedua = dari.id < ke.id ? ke : dari;

        // Mengunci akun pertama (id lebih kecil)
        // synchronized memastikan hanya 1 thread yang bisa masuk blok ini
        synchronized (lockPertama) {
            System.out.println(Thread.currentThread().getName()
                    + " mengunci Akun-" + lockPertama.id);
            try {
                Thread.sleep(100);
            } catch (Exception e) {
                // InterruptedException perlu di-catch karena Thread.sleep()
                // bisa diinterupsi oleh thread lain. Jika tidak di-catch,
                // compiler akan error (checked exception).
            }

            // Mengunci akun kedua (id lebih besar) SETELAH akun pertama terkunci
            synchronized (lockKedua) {
                System.out.println(Thread.currentThread().getName()
                        + " mengunci Akun-" + lockKedua.id
                        + " → sedang melakukan transfer");
                // Lakukan transfer
                ke.balance += jumlah;
                dari.balance -= jumlah;
                System.out.println(Thread.currentThread().getName()
                        + " transfer Rp" + jumlah
                        + " dari Akun-" + dari.id
                        + " ke Akun-" + ke.id + " SELESAI");
            }
        }
    }

    public static void main(String[] args) throws InterruptedException {
        // Buat dua akun dengan id berbeda
        Account acc1 = new Account(1); // saldo awal 150
        Account acc2 = new Account(2); // saldo awal 150

        // Thread 1: transfer dari acc1 ke acc2
        // Urutan lock → acc1(id=1) dulu, baru acc2(id=2)
        Thread t1 = new Thread(() -> {
            transfer(acc1, acc2, 50);
        }, "Thread-1");

        // Thread 2: transfer dari acc2 ke acc1
        // Urutan lock → acc1(id=1) dulu, baru acc2(id=2) ← SAMA!
        // Inilah kuncinya: urutan konsisten → tidak ada deadlock
        Thread t2 = new Thread(() -> {
            transfer(acc2, acc1, 30);
        }, "Thread-2");

        t1.start(); // Mulai thread 1
        t2.start(); // Mulai thread 2

        t1.join(); // Main thread menunggu thread 1 selesai
        t2.join(); // Main thread menunggu thread 2 selesai

        System.out.println("\n--- HASIL AKHIR ---");
        System.out.println("Saldo Akhir Akun-1: " + acc1.balance); // 150-50+30 = 130
        System.out.println("Saldo Akhir Akun-2: " + acc2.balance); // 150+50-30 = 170
    }
}
