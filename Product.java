public class Main {
    public static void main(String[] args) {
        ProductManager manager = new ProductManager();

        Product produk1 = new Product("SV001", "Air Jordan Retro", "Basketball", 2500000, 4.8, "Sneaker original dari toko resmi.");
        ValidationResult hasil = manager.addProduct(produk1);
        System.out.println(hasil.getMessage());

        for (Product p : manager.getAllProducts()) {
            System.out.println(p);
        }
    }
}
/**
 * Class Product
 * -----------------------------------------------------------
 * Merepresentasikan satu entitas produk dalam katalog SneakerVault.
 * Class ini murni sebagai data model (POJO) — tidak mengandung
 * logika bisnis (validasi/filter/sorting ditangani oleh ProductManager).
 */
public class Product {

    private String id;
    private String nama;
    private String kategori;
    private double harga;
    private double rating;      // skala 0.0 - 5.0
    private String deskripsi;

    public Product(String id, String nama, String kategori, double harga, double rating, String deskripsi) {
        this.id = id;
        this.nama = nama;
        this.kategori = kategori;
        this.harga = harga;
        this.rating = rating;
        this.deskripsi = deskripsi;
    }

    // ----------------- Getter -----------------
    public String getId() {
        return id;
    }

    public String getNama() {
        return nama;
    }

    public String getKategori() {
        return kategori;
    }

    public double getHarga() {
        return harga;
    }

    public double getRating() {
        return rating;
    }

    public String getDeskripsi() {
        return deskripsi;
    }

    // ----------------- Setter -----------------
    // Setter disediakan untuk kebutuhan edit produk dari sisi Frontend.
    public void setNama(String nama) {
        this.nama = nama;
    }

    public void setKategori(String kategori) {
        this.kategori = kategori;
    }

    public void setHarga(double harga) {
        this.harga = harga;
    }

    public void setRating(double rating) {
        this.rating = rating;
    }

    public void setDeskripsi(String deskripsi) {
        this.deskripsi = deskripsi;
    }

    /**
     * Representasi String yang rapi untuk ditampilkan di CLI.
     * Frontend boleh memakai ini langsung via System.out.println(product),
     * atau mengambil getter satu-satu jika butuh format custom.
     */
    @Override
    public String toString() {
        return String.format(
            "[%s] %-20s | Kategori: %-12s | Harga: Rp%,.0f | Rating: %.1f/5.0",
            id, nama, kategori, harga, rating
        );
    }
}
