class EmailSender {
    void kirim(String alamat, String isi) {
        System.out.println("[EMAIL " + alamat + "] " + isi);
    }
}

class FileRiwayat {
    void simpan(String baris) {
        System.out.println("[FILE riwayat.txt] " + baris);
    }
}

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

        ProsesCheckout proses = new ProsesCheckout();
        proses.checkout("Sari", "sari@mail.com", keranjang, new EWallet(), dikirim, diunduh);
    }
}