// Langkah DIP: EmailSender dan FileRiwayat lama sudah diganti interface Notifikasi dan Riwayat.
// main adalah satu-satunya tempat menyusun object.

public class TokoBukuKotor {
    public static void main(String[] args) {
        BukuCetak java = new BukuCetak("Pemrograman Java", "John Doe", 120000, 750);
        BukuCetak algoritma = new BukuCetak("Algoritma Dasar", "Jane Smith", 95000, 400);
        BukuDigital oop = new BukuDigital("Belajar OOP", "Ani Wijaya", 80000, 12.5);
        BukuAudio kisah = new BukuAudio("Kisah Programmer", "Budi Santoso", 60000, 240);

        BisaDikirim[] dikirim = { java, algoritma };
        BisaDiunduh[] diunduh = { oop, kisah };

        Keranjang keranjang = new Keranjang();
        keranjang.tambah(java);
        keranjang.tambah(algoritma);
        keranjang.tambah(oop);
        keranjang.tambah(kisah);

        StrukPrinter printer = new StrukPrinter();
        Riwayat riwayat = new FileRiwayat();
        Notifikasi notifikasi = new EmailNotifikasi();
        ProsesCheckout proses = new ProsesCheckout(printer, riwayat, notifikasi);

        proses.checkout("Sari", "sari@mail.com", keranjang, new EWallet(), dikirim, diunduh);
    }
}