import java.util.ArrayList;

// Langkah LSP: class Buku lama sudah diganti hierarki Buku/BukuCetak/BukuDigital/BukuAudio.
// Sisanya masih dibersihkan di langkah berikutnya.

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

class Toko {
    ArrayList<Buku> keranjang = new ArrayList<>();
    EmailSender email = new EmailSender();
    FileRiwayat riwayat = new FileRiwayat();

    void tambah(Buku buku) {
        keranjang.add(buku);
    }

    String namaMetode(String metode) {
        if (metode.equals("TUNAI")) {
            return "Tunai";
        } else if (metode.equals("TRANSFER")) {
            return "Transfer (+Rp2.500)";
        } else if (metode.equals("EWALLET")) {
            return "E-Wallet (diskon 2%)";
        }
        return "?";
    }

    int totalBayar(String metode, int totalBelanja) {
        if (metode.equals("TUNAI")) {
            return totalBelanja;
        } else if (metode.equals("TRANSFER")) {
            return totalBelanja + 2500;
        } else if (metode.equals("EWALLET")) {
            return totalBelanja * 98 / 100;
        }
        return totalBelanja;
    }

    void checkout(String pelanggan, String alamatEmail, String metode,
                  BisaDikirim[] dikirim, BisaDiunduh[] diunduh) {
        System.out.println("================ STRUK =================");
        System.out.println("Pelanggan : " + pelanggan);
        int total = 0;
        for (Buku b : keranjang) {
            System.out.println(b.getJudul() + " (" + b.getPenulis() + ")");
            System.out.println("  Harga       : " + Buku.formatRupiah(b.getHarga()));
            System.out.println("  Keterangan  : " + b.keterangan());
            System.out.println("  Harga akhir : " + Buku.formatRupiah(b.hitungHargaAkhir()));
            total += b.hitungHargaAkhir();
        }
        int bayar = totalBayar(metode, total);
        System.out.println("-----------------------------------------");
        System.out.println("Total belanja : " + Buku.formatRupiah(total));
        System.out.println("Metode bayar  : " + namaMetode(metode));
        System.out.println("Total bayar   : " + Buku.formatRupiah(bayar));

        int totalBerat = 0;
        for (BisaDikirim d : dikirim) {
            totalBerat += d.getBeratGram();
        }
        System.out.println("Berat kiriman : " + totalBerat + " gram");

        System.out.println("-------------- LINK UNDUH ---------------");
        for (BisaDiunduh d : diunduh) {
            System.out.println(d.linkUnduh());
        }
        System.out.println("-----------------------------------------");

        riwayat.simpan(pelanggan + ";" + keranjang.size() + " buku;" + Buku.formatRupiah(bayar));
        email.kirim(alamatEmail, "Terima kasih " + pelanggan + ", total bayar " + Buku.formatRupiah(bayar));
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

        Toko toko = new Toko();
        toko.tambah(java);
        toko.tambah(algoritma);
        toko.tambah(oop);
        toko.tambah(kisah);
        toko.checkout("Sari", "sari@mail.com", "EWALLET", dikirim, diunduh);
    }
}