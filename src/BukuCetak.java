public class BukuCetak extends Buku implements BisaDikirim {
    private static final int ONGKIR_PER_500_GRAM = 5000;

    private final int beratGram;

    public BukuCetak(String judul, String penulis, int harga, int beratGram) {
        super(judul, penulis, harga);
        this.beratGram = beratGram;
    }

    @Override
    public int getBeratGram() {
        return beratGram;
    }

    private int hitungOngkir() {
        int kelipatan = (beratGram + 499) / 500;
        return kelipatan * ONGKIR_PER_500_GRAM;
    }

    @Override
    public int hitungHargaAkhir() {
        return getHarga() + hitungOngkir();
    }

    @Override
    public String keterangan() {
        return beratGram + " gram, ongkir " + formatRupiah(hitungOngkir());
    }
}