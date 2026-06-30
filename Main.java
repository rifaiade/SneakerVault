import java.util.List;
import java.util.Scanner;
import java.util.Set;

/**
 * Main.java — Frontend CLI untuk aplikasi SneakerVault.
 * Bertanggung jawab atas tampilan menu, input user, dan pemanggilan backend.
 *
 * Tidak mengandung logika bisnis — semua operasi didelegasikan ke ProductManager.
 */
public class Main {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        ProductManager manager = new ProductManager();

        int pilihan = -1;

        // Loop utama: terus tampilkan menu sampai user memilih 0 (Keluar)
        while (pilihan != 0) {
            tampilkanMenu();

            try {
                pilihan = Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("\n[!] Input tidak valid. Masukkan angka sesuai menu.");
                continue;
            }

            System.out.println();

            switch (pilihan) {
                case 1:
                    tambahProduk(scanner, manager);
                    break;
                case 2:
                    tampilkanSemuaProduk(manager);
                    break;
                case 3:
                    cariProdukById(scanner, manager);
                    break;
                case 4:
                    tampilkanProdukByKategori(scanner, manager);
                    break;
                case 5:
                    tampilkanSemuaKategori(manager);
                    break;
                case 6:
                    urutkanBerdasarkanHarga(manager);
                    break;
                case 7:
                    urutkanBerdasarkanRating(manager);
                    break;
                case 8:
                    tambahKataTerlarang(scanner, manager);
                    break;
                case 0:
                    System.out.println("Terima kasih telah menggunakan SneakerVault. Sampai jumpa!");
                    break;
                default:
                    System.out.println("[!] Pilihan tidak tersedia. Silakan pilih angka dari menu.");
            }

            if (pilihan != 0) {
                System.out.println();
            }
        }

        scanner.close();
    }

    // ----------------------------------------------------------------
    // TAMPILAN MENU
    // ----------------------------------------------------------------

    /** Mencetak menu utama ke layar. */
    private static void tampilkanMenu() {
        System.out.println("==============================");
        System.out.println("        SneakerVault          ");
        System.out.println("==============================");
        System.out.println();
        System.out.println("1. Tambah Produk");
        System.out.println("2. Tampilkan Semua Produk");
        System.out.println("3. Cari Produk berdasarkan ID");
        System.out.println("4. Tampilkan Produk berdasarkan Kategori");
        System.out.println("5. Tampilkan Semua Kategori");
        System.out.println("6. Urutkan Produk berdasarkan Harga");
        System.out.println("7. Urutkan Produk berdasarkan Rating");
        System.out.println("8. Tambah Kata Terlarang");
        System.out.println("0. Keluar");
        System.out.println();
        System.out.print("Pilih menu: ");
    }

    // ----------------------------------------------------------------
    // FITUR 1: TAMBAH PRODUK
    // ----------------------------------------------------------------

    /**
     * Mengumpulkan input dari user, membentuk objek Product,
     * lalu menyerahkan ke backend untuk validasi dan penyimpanan.
     */
    private static void tambahProduk(Scanner scanner, ProductManager manager) {
        System.out.println("--- Tambah Produk Baru ---");

        System.out.print("ID Produk  : ");
        String id = scanner.nextLine().trim();

        System.out.print("Nama       : ");
        String nama = scanner.nextLine().trim();

        System.out.print("Kategori   : ");
        String kategori = scanner.nextLine().trim();

        // Harga: harus angka valid, kembali ke menu jika salah
        double harga;
        try {
            System.out.print("Harga (Rp) : ");
            harga = Double.parseDouble(scanner.nextLine().trim());
        } catch (NumberFormatException e) {
            System.out.println("[!] Harga tidak valid. Produk tidak ditambahkan.");
            return;
        }

        // Rating: harus angka valid dalam rentang 0.0 - 5.0
        double rating;
        try {
            System.out.print("Rating (0-5): ");
            rating = Double.parseDouble(scanner.nextLine().trim());
        } catch (NumberFormatException e) {
            System.out.println("[!] Rating tidak valid. Produk tidak ditambahkan.");
            return;
        }

        System.out.print("Deskripsi  : ");
        String deskripsi = scanner.nextLine().trim();

        // Buat objek Product dan serahkan ke backend
        Product product = new Product(id, nama, kategori, harga, rating, deskripsi);
        ValidationResult result = manager.addProduct(product);

        if (result.isValid()) {
            System.out.println("[✓] Produk berhasil ditambahkan ke katalog.");
        } else {
            System.out.println("[✗] " + result.getMessage());
        }
    }

    // ----------------------------------------------------------------
    // FITUR 2: TAMPILKAN SEMUA PRODUK
    // ----------------------------------------------------------------

    /** Menampilkan seluruh produk dari semua kategori. */
    private static void tampilkanSemuaProduk(ProductManager manager) {
        System.out.println("--- Semua Produk ---");

        List<Product> semuaProduk = manager.getAllProducts();

        if (semuaProduk.isEmpty()) {
            System.out.println("Belum ada produk dalam katalog.");
            return;
        }

        System.out.println("Total: " + semuaProduk.size() + " produk");
        System.out.println();

        for (Product product : semuaProduk) {
            System.out.println(product);
        }
    }

    // ----------------------------------------------------------------
    // FITUR 3: CARI PRODUK BERDASARKAN ID
    // ----------------------------------------------------------------

    /** Mencari satu produk berdasarkan ID yang dimasukkan user. */
    private static void cariProdukById(Scanner scanner, ProductManager manager) {
        System.out.println("--- Cari Produk berdasarkan ID ---");
        System.out.print("Masukkan ID Produk: ");
        String id = scanner.nextLine().trim();

        Product product = manager.getProductById(id);

        if (product == null) {
            System.out.println("[!] Produk dengan ID \"" + id + "\" tidak ditemukan.");
        } else {
            System.out.println("Produk ditemukan:");
            System.out.println(product);
        }
    }

    // ----------------------------------------------------------------
    // FITUR 4: TAMPILKAN PRODUK BERDASARKAN KATEGORI
    // ----------------------------------------------------------------

    /** Menampilkan semua produk dalam kategori yang dipilih user. */
    private static void tampilkanProdukByKategori(Scanner scanner, ProductManager manager) {
        System.out.println("--- Tampilkan Produk berdasarkan Kategori ---");
        System.out.print("Masukkan nama Kategori: ");
        String kategori = scanner.nextLine().trim();

        List<Product> produkDiKategori = manager.getProductsByCategory(kategori);

        if (produkDiKategori.isEmpty()) {
            System.out.println("[!] Tidak ada produk dalam kategori \"" + kategori + "\".");
        } else {
            System.out.println("Produk dalam kategori \"" + kategori + "\" (" + produkDiKategori.size() + "):");
            System.out.println();
            for (Product product : produkDiKategori) {
                System.out.println(product);
            }
        }
    }

    // ----------------------------------------------------------------
    // FITUR 5: TAMPILKAN SEMUA KATEGORI
    // ----------------------------------------------------------------

    /** Menampilkan seluruh nama kategori yang ada dalam katalog. */
    private static void tampilkanSemuaKategori(ProductManager manager) {
        System.out.println("--- Semua Kategori ---");

        Set<String> semuaKategori = manager.getAllCategories();

        if (semuaKategori.isEmpty()) {
            System.out.println("Belum ada kategori terdaftar.");
            return;
        }

        System.out.println("Total: " + semuaKategori.size() + " kategori");
        System.out.println();

        int nomor = 1;
        for (String kategori : semuaKategori) {
            System.out.println(nomor + ". " + kategori);
            nomor++;
        }
    }

    // ----------------------------------------------------------------
    // FITUR 6: URUTKAN BERDASARKAN HARGA
    // ----------------------------------------------------------------

    /** Menampilkan semua produk diurutkan dari harga termurah ke termahal. */
    private static void urutkanBerdasarkanHarga(ProductManager manager) {
        System.out.println("--- Produk Diurutkan berdasarkan Harga (Termurah → Termahal) ---");

        // Sorting dilakukan oleh backend, bukan oleh frontend
        List<Product> terurut = manager.sortByPriceAsc(manager.getAllProducts());

        if (terurut.isEmpty()) {
            System.out.println("Belum ada produk dalam katalog.");
            return;
        }

        for (Product product : terurut) {
            System.out.println(product);
        }
    }

    // ----------------------------------------------------------------
    // FITUR 7: URUTKAN BERDASARKAN RATING
    // ----------------------------------------------------------------

    /** Menampilkan semua produk diurutkan dari rating tertinggi ke terendah. */
    private static void urutkanBerdasarkanRating(ProductManager manager) {
        System.out.println("--- Produk Diurutkan berdasarkan Rating (Tertinggi → Terendah) ---");

        // Sorting dilakukan oleh backend, bukan oleh frontend
        List<Product> terurut = manager.sortByRatingDesc(manager.getAllProducts());

        if (terurut.isEmpty()) {
            System.out.println("Belum ada produk dalam katalog.");
            return;
        }

        for (Product product : terurut) {
            System.out.println(product);
        }
    }

    // ----------------------------------------------------------------
    // FITUR 8: TAMBAH KATA TERLARANG
    // ----------------------------------------------------------------

    /** Menambahkan kata baru ke daftar kata terlarang di backend. */
    private static void tambahKataTerlarang(Scanner scanner, ProductManager manager) {
        System.out.println("--- Tambah Kata Terlarang ---");
        System.out.print("Masukkan kata terlarang baru: ");
        String kataBaru = scanner.nextLine().trim();

        if (kataBaru.isEmpty()) {
            System.out.println("[!] Kata terlarang tidak boleh kosong.");
            return;
        }

        manager.tambahKataTerlarang(kataBaru);
        System.out.println("[✓] Kata \"" + kataBaru.toUpperCase() + "\" berhasil ditambahkan ke daftar terlarang.");
    }
}
