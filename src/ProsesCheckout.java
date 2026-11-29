/**
 * Mengatur ALUR checkout saja: hitung, minta printer mencetak, simpan riwayat, kirim notifikasi.
 * Semua kolaborator disuntik lewat constructor; class ini tidak membuat object mereka sendiri (DIP).
 */
public class ProsesCheckout {
    private final StrukPrinter printer;
    private final Riwayat riwayat;
    private final Notifikasi notifikasi;

    public ProsesCheckout(StrukPrinter printer, Riwayat riwayat, Notifikasi notifikasi) {
        this.printer = printer;
        this.riwayat = riwayat;
        this.notifikasi = notifikasi;
    }

    public void checkout(String pelanggan, String alamatEmail, Keranjang keranjang,
                         MetodeBayar metode, BisaDikirim[] dikirim, BisaDiunduh[] diunduh) {
        int bayar = metode.totalBayar(keranjang.hitungTotal());

        printer.cetakKepala(pelanggan);
        printer.cetakKeranjang(keranjang);
        printer.cetakPembayaran(metode.nama(), bayar);
        printer.cetakBerat(hitungBerat(dikirim));
        printer.cetakLinkUnduh(diunduh);

        riwayat.simpan(pelanggan + ";" + keranjang.getIsi().size() + " buku;" + Buku.formatRupiah(bayar));
        notifikasi.kirim(alamatEmail, "Terima kasih " + pelanggan + ", total bayar " + Buku.formatRupiah(bayar));
    }

    private int hitungBerat(BisaDikirim[] dikirim) {
        int total = 0;
        for (BisaDikirim d : dikirim) {
            total += d.getBeratGram();
        }
        return total;
    }
}