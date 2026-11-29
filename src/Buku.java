import java.util.Locale;

public abstract class Buku {
    private final String judul;
    private final String penulis;
    private final int harga;

    public Buku(String judul, String penulis, int harga) {
        this.judul = judul;
        this.penulis = penulis;
        this.harga = harga;
    }

    public String getJudul() {
        return judul;
    }

    public String getPenulis() {
        return penulis;
    }

    public int getHarga() {
        return harga;
    }

    /** Harga yang dibayar pembeli untuk buku ini; tiap subclass punya aturan sendiri. */
    public abstract int hitungHargaAkhir();

    /** Keterangan singkat buku untuk struk. */
    public abstract String keterangan();

    protected String slug() {
        return judul.toLowerCase().replace(' ', '-');
    }

    protected static String formatRupiah(int angka) {
        return String.format(Locale.US, "Rp%,d", angka).replace(',', '.');
    }
}