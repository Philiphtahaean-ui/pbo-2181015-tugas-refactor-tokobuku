/** Abstraksi pengirim pemberitahuan ke pelanggan (email, SMS, dll). */
public interface Notifikasi {
    void kirim(String tujuan, String pesan);
}