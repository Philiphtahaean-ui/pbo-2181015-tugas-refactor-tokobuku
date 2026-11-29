# Laporan Refactor Toko Buku

Program awal `TokoBukuKotor.java` berjalan benar tetapi melanggar kelima prinsip SOLID. Saya refactor secara
bertahap (satu prinsip per commit) menjadi satu berkas per class/interface, dengan `main` di `TokoBukuSolid`.
Setelah setiap commit, program dijalankan dan keluarannya dibandingkan dengan `keluaran-awal.txt`
(keluaran program awal); hasilnya identik di setiap langkah.

Urutan commit: kode awal → ISP → LSP → OCP → SRP → DIP → laporan → `TokoBukuSolid` + hapus `TokoBukuKotor.java`.

---

## S — Single Responsibility Principle

**(a) Bagian kode awal yang melanggar**

```java
class Toko {
    ArrayList<Buku> keranjang = new ArrayList<>();
    EmailSender email = new EmailSender();
    FileRiwayat riwayat = new FileRiwayat();
    ...
    void checkout(String pelanggan, String alamatEmail, String metode) {
        System.out.println("================ STRUK =================");
        ...
        riwayat.simpan(pelanggan + ";" + keranjang.size() + " buku;" + formatRupiah(bayar));
        email.kirim(alamatEmail, "Terima kasih " + pelanggan + ", total bayar " + formatRupiah(bayar));
    }

    String formatRupiah(int angka) { ... }
}
```

**(b) Masalahnya**

Class `Toko` mengerjakan terlalu banyak hal sekaligus: menyimpan isi keranjang, menghitung harga dan ongkir,
menentukan biaya metode bayar, mencetak struk, menyimpan riwayat, mengirim email, dan memformat rupiah.
Artinya ada banyak alasan untuk mengubahnya: format struk berubah, aturan diskon berubah, atau cara kirim
notifikasi berubah, semuanya memaksa kita membuka dan mengedit class yang sama. Perubahan di satu bagian
juga berisiko merusak bagian lain karena semuanya tercampur dalam satu method `checkout`.

**(c) Perbaikan**

- `Keranjang`: hanya menyimpan buku dan menghitung total.
- `StrukPrinter`: satu-satunya tempat yang mencetak struk.
- `ProsesCheckout`: hanya mengatur alur (hitung, cetak, simpan riwayat, kirim notifikasi) dan mendelegasikan kerjanya.
- `Buku.formatRupiah`: format rupiah berada di satu tempat bersama class yang memakainya.
- Perhitungan harga pindah ke subclass `Buku`; perhitungan bayar pindah ke implementasi `MetodeBayar`.

---

## O — Open/Closed Principle

**(a) Bagian kode awal yang melanggar**

```java
int hargaAkhir(Buku b) {
    switch (b.jenis) {
        case "CETAK":
            return b.getHarga() + hitungOngkir(b);
        case "DIGITAL":
            return b.getHarga() * 80 / 100;
        case "AUDIO":
            return b.getHarga() * 90 / 100;
        default:
            return b.getHarga();
    }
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
```

**(b) Masalahnya**

Setiap kali ada jenis buku baru atau metode bayar baru, saya harus kembali membuka `Toko` dan menambah `case`
atau `else if` di beberapa method sekaligus (`hargaAkhir`, `keterangan`, `namaMetode`, `totalBayar`). Kalau satu
tempat terlupa, program diam-diam jatuh ke cabang `default` atau mengembalikan `"?"` tanpa ada pemberitahuan.
Kode yang sudah berjalan benar dibongkar lagi setiap ada fitur baru, sehingga class ini terbuka untuk diubah
dan tidak tertutup.

**(c) Perbaikan**

- Buku: `Buku` menjadi abstract dengan `hitungHargaAkhir()` dan `keterangan()`, lalu `BukuCetak`, `BukuDigital`,
  dan `BukuAudio` masing-masing memberi aturannya sendiri. Jenis buku baru cukup berupa class baru.
- Metode bayar: interface `MetodeBayar` (`nama()` dan `totalBayar(int)`) dengan `Tunai`, `Transfer`, dan `EWallet`.
  Menambah metode (misalnya voucher) cukup membuat class baru, tanpa menyentuh `ProsesCheckout`.

---

## L — Liskov Substitution Principle

**(a) Bagian kode awal yang melanggar**

```java
public int getBeratGram() {
    if (!jenis.equals("CETAK")) {
        throw new UnsupportedOperationException(judul + " tidak punya berat");
    }
    return beratGram;
}

public String linkUnduh() {
    ...
    throw new UnsupportedOperationException(judul + " tidak bisa diunduh");
}

public int getDurasiMenit() {
    if (!jenis.equals("AUDIO")) {
        throw new UnsupportedOperationException(judul + " bukan buku audio");
    }
    return durasiMenit;
}
```

**(b) Masalahnya**

`Buku` mengaku bisa dipakai sebagai `Produk` yang lengkap, tetapi kenyataannya sebagian method-nya melempar
exception tergantung nilai `jenis`. Kode yang menerima `Buku` tidak bisa memanggil `getBeratGram()` dengan aman
kecuali lebih dulu memeriksa jenisnya. Itulah sebabnya `checkout` terpaksa menulis `if (b.jenis.equals("CETAK"))`
sebelum menghitung berat. Objek yang seharusnya bisa saling menggantikan ternyata tidak bisa, karena
pemanggil harus tahu detail objek mana yang aman dipanggil.

**(c) Perbaikan**

`Buku` dipecah menjadi hierarki `Buku` → `BukuCetak`, `BukuDigital`, `BukuAudio`. Field `jenis` dihapus dan
tidak ada lagi `UnsupportedOperationException`. Method yang hanya masuk akal untuk satu jenis (berat, link
unduh) hanya dimiliki class yang memang sanggup menjalankannya. `MetodeBayar.totalBayar` juga punya kontrak
tertulis (hasil tidak pernah negatif) yang dipatuhi semua implementasinya.

---

## I — Interface Segregation Principle

**(a) Bagian kode awal yang melanggar**

```java
interface Produk {
    String getJudul();
    String getPenulis();
    int getHarga();
    int getBeratGram();      // hanya masuk akal untuk buku cetak
    String linkUnduh();      // hanya masuk akal untuk buku digital & audio
    int getDurasiMenit();    // hanya masuk akal untuk buku audio
}
```

**(b) Masalahnya**

`Produk` adalah interface gemuk: tiga method terakhir hanya relevan untuk sebagian jenis buku, padahal setiap
implementasi dipaksa menyediakan semuanya. Komentar di samping method sudah mengakui hal itu. Akibatnya buku
cetak dipaksa punya `linkUnduh()` dan buku digital dipaksa punya `getBeratGram()`, dan satu-satunya cara
memenuhinya adalah dengan melempar exception (yang memicu pelanggaran LSP di atas).

**(c) Perbaikan**

`Produk` dipecah menjadi dua role interface kecil:

- `BisaDikirim` (`getBeratGram()`), diimplementasikan `BukuCetak`.
- `BisaDiunduh` (`linkUnduh()`), diimplementasikan `BukuDigital` dan `BukuAudio`.

`getDurasiMenit()` hanya dipakai di `BukuAudio`, jadi tidak perlu interface sama sekali. `ProsesCheckout` hanya
bergantung pada peran yang ia butuhkan (`BisaDikirim[]` untuk berat, `BisaDiunduh[]` untuk link).

---

## D — Dependency Inversion Principle

**(a) Bagian kode awal yang melanggar**

```java
class Toko {
    ArrayList<Buku> keranjang = new ArrayList<>();
    EmailSender email = new EmailSender();
    FileRiwayat riwayat = new FileRiwayat();
```

**(b) Masalahnya**

`Toko` (aturan bisnis, tingkat tinggi) membuat sendiri `EmailSender` dan `FileRiwayat` (detail teknis, tingkat
rendah) dengan `new`. Akibatnya `Toko` terikat pada cara kirim dan cara simpan yang konkret: mengganti email
dengan SMS, atau berkas dengan database, berarti mengedit `Toko`. Class ini juga tidak bisa diuji tanpa benar-benar
memicu email dan berkas, karena tidak ada celah untuk menggantinya dengan tiruan.

**(c) Perbaikan**

- Interface `Notifikasi` (diimplementasikan `EmailNotifikasi`) dan interface `Riwayat` (diimplementasikan `FileRiwayat`).
- `ProsesCheckout` menerima `StrukPrinter`, `Riwayat`, dan `Notifikasi` lewat constructor (`private final`), bukan
  membuatnya sendiri. Tipe parameter riwayat dan notifikasi adalah interface.
- Hanya `main` (di `TokoBukuSolid`) yang memanggil `new` untuk menyusun class-class itu, sehingga seluruh keputusan
  "pakai implementasi yang mana" terkumpul di satu tempat. Mengganti email dengan SMS cukup mengubah satu baris di `main`.

---

## Catatan desain

`Keranjang` sengaja tidak mengecek tipe buku (tidak memakai `instanceof` maupun `jenis`). Karena itu `main` yang
menyusun array peran `BisaDikirim[]` dan `BisaDiunduh[]` sambil menambah buku ke keranjang, lalu menyerahkannya ke
`ProsesCheckout.checkout`. Konsekuensinya, kalau ada buku baru yang bisa dikirim, `main` harus memasukkannya ke
array yang sesuai; itu harga yang saya terima supaya pengecekan tipe tidak muncul lagi di dalam logika.

## Bagian yang tidak perlu diberi abstraksi (YAGNI/KISS)

Tidak semua hal perlu dijadikan interface. `StrukPrinter` tetap class konkret karena hanya ada satu cara mencetak
struk dan belum ada kebutuhan lain, sehingga membuat interface `Printer` hanya menambah berkas tanpa manfaat
nyata. `Keranjang` juga class biasa karena hanya pembungkus `ArrayList`. Diskon 20% dan 10% saya simpan sebagai
konstanta di `BukuDigital` dan `BukuAudio`; membuat `DiskonPolicy` atau pola Strategy untuk dua angka tetap akan
berlebihan. Begitu pula ongkir, yang cukup menjadi method `private` di `BukuCetak` dan bukan interface `Ongkir`.
`Buku.formatRupiah` tetap method static biasa; `StrukPrinter` dan `Transfer` memanggilnya langsung, dan itu ketergantungan
kecil yang saya terima karena fungsi itu murni dan tidak punya efek samping. Abstraksi hanya saya buat di titik
yang memang punya lebih dari satu bentuk atau akan berubah: jenis buku, metode bayar, notifikasi, dan penyimpan riwayat.