public class ProsesCheckout {
    private final StrukPrinter printer = new StrukPrinter();
    private final EmailSender email = new EmailSender();
    private final FileRiwayat riwayat = new FileRiwayat();

    public void checkout(String pelanggan, String alamatEmail, Keranjang keranjang,
                         MetodeBayar metode, BisaDikirim[] dikirim, BisaDiunduh[] diunduh) {
        int bayar = metode.totalBayar(keranjang.hitungTotal());

        printer.cetakKepala(pelanggan);
        printer.cetakKeranjang(keranjang);
        printer.cetakPembayaran(metode.nama(), bayar);
        printer.cetakBerat(hitungBerat(dikirim));
        printer.cetakLinkUnduh(diunduh);

        riwayat.simpan(pelanggan + ";" + keranjang.getIsi().size() + " buku;" + Buku.formatRupiah(bayar));
        email.kirim(alamatEmail, "Terima kasih " + pelanggan + ", total bayar " + Buku.formatRupiah(bayar));
    }

    private int hitungBerat(BisaDikirim[] dikirim) {
        int total = 0;
        for (BisaDikirim d : dikirim) {
            total += d.getBeratGram();
        }
        return total;
    }
}