public class StrukPrinter {
    private static final String GARIS = "-----------------------------------------";

    public void cetakKepala(String pelanggan) {
        System.out.println("================ STRUK =================");
        System.out.println("Pelanggan : " + pelanggan);
    }

    public void cetakKeranjang(Keranjang keranjang) {
        for (Buku b : keranjang.getIsi()) {
            System.out.println(b.getJudul() + " (" + b.getPenulis() + ")");
            System.out.println("  Harga       : " + Buku.formatRupiah(b.getHarga()));
            System.out.println("  Keterangan  : " + b.keterangan());
            System.out.println("  Harga akhir : " + Buku.formatRupiah(b.hitungHargaAkhir()));
        }
        System.out.println(GARIS);
        System.out.println("Total belanja : " + Buku.formatRupiah(keranjang.hitungTotal()));
    }

    public void cetakPembayaran(String namaMetode, int totalBayar) {
        System.out.println("Metode bayar  : " + namaMetode);
        System.out.println("Total bayar   : " + Buku.formatRupiah(totalBayar));
    }

    public void cetakBerat(int totalGram) {
        System.out.println("Berat kiriman : " + totalGram + " gram");
    }

    public void cetakLinkUnduh(BisaDiunduh[] diunduh) {
        System.out.println("-------------- LINK UNDUH ---------------");
        for (BisaDiunduh d : diunduh) {
            System.out.println(d.linkUnduh());
        }
        System.out.println(GARIS);
    }
}