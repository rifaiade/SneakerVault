import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Class ProductManager
 * -----------------------------------------------------------
 * Core logic untuk aplikasi SneakerVault. Bertanggung jawab atas:
 *  1. Penyimpanan & pengindeksan produk berdasarkan kategori.
 *  2. Filter otomatis kata terlarang (anti barang tiruan/KW).
 *  3. Penyajian produk dalam urutan tertentu (harga / rating).
 *
 * Class ini TIDAK mengandung Scanner atau System.out untuk menu —
 * murni logika yang nanti dipanggil oleh layer Frontend (CLI).
 */
public class ProductManager {

    // ----------------------------------------------------------------
    // STRUKTUR DATA UTAMA
    // ----------------------------------------------------------------

    // Index utama: Key = nama kategori, Value = daftar produk di kategori itu.
    // Dipilih HashMap<String, List<Product>> karena pencarian produk
    // berdasarkan kategori menjadi O(1) untuk menemukan bucket-nya,
    // dibanding harus scan seluruh data (O(n)) kalau hanya pakai 1 List besar.
    private Map<String, List<Product>> catalogByCategory;

    // Index sekunder: Key = ID produk, Value = objek Product.
    // Tujuannya supaya pengecekan ID duplikat & pencarian by-ID jadi O(1),
    // bukan O(n) seperti kalau harus looping semua produk.
    private Map<String, Product> productsById;

    // HashSet kata terlarang. Dipilih HashSet (bukan ArrayList) karena
    // operasi contains() pada HashSet rata-rata O(1), sedangkan kalau
    // pakai List, contains() butuh O(m) (m = jumlah kata terlarang).
    // Karena pengecekan ini dilakukan untuk SETIAP kata di deskripsi,
    // perbedaan O(1) vs O(m) sangat berpengaruh ke performa filter.
    private Set<String> forbiddenKeywords;

    public ProductManager() {
        this.catalogByCategory = new HashMap<>();
        this.productsById = new HashMap<>();
        this.forbiddenKeywords = new HashSet<>(Arrays.asList(
            "KW", "REPLIKA", "GRADE ORI", "GRADE ORIGINAL", "BUKAN ORI",
            "TIRUAN", "PALSU", "FAKE", "SUPER COPY", "KW SUPER"
        ));
    }

    // ----------------------------------------------------------------
    // FITUR 1: DATA MODEL & PENGINDEKSAN
    // ----------------------------------------------------------------

    /**
     * Menambahkan produk baru ke katalog setelah lolos 2 pengecekan:
     * (a) ID belum pernah dipakai, (b) deskripsi lolos filter kata terlarang.
     *
     * Kompleksitas Waktu: O(k) — dominan dari pengecekan kata terlarang
     * di validateDescription(), dengan k = jumlah kata dalam deskripsi.
     * Pengecekan ID duplikat (HashMap.containsKey) sendiri hanya O(1),
     * begitu juga penyisipan ke HashMap/List yang juga O(1) amortized.
     *
     * @return ValidationResult — berisi status sukses/gagal beserta pesannya.
     */
    public ValidationResult addProduct(Product product) {
        // (a) Cek ID duplikat dulu — lebih murah (O(1)) daripada scan deskripsi.
        if (productsById.containsKey(product.getId())) {
            return new ValidationResult(false, null,
                "Produk DITOLAK! ID \"" + product.getId() + "\" sudah terdaftar di katalog.");
        }

        // (b) Cek deskripsi terhadap kata terlarang.
        ValidationResult check = validateDescription(product.getDeskripsi());
        if (!check.isValid()) {
            return check; // langsung balikkan alasan penolakannya ke Frontend
        }

        // Lolos semua validasi -> simpan ke kedua index.
        productsById.put(product.getId(), product);
        catalogByCategory
            .computeIfAbsent(product.getKategori(), key -> new ArrayList<>())
            .add(product);

        return new ValidationResult(true, null);
    }

    /**
     * Mengambil seluruh produk dalam satu kategori tertentu.
     * Kompleksitas Waktu: O(1) untuk mengakses bucket kategori di HashMap.
     * (Tidak menghitung biaya membaca isi List-nya, karena itu hanya
     * referensi, bukan penyalinan data.)
     */
    public List<Product> getProductsByCategory(String kategori) {
        return catalogByCategory.getOrDefault(kategori, new ArrayList<>());
    }

    /**
     * Mengambil semua produk dari seluruh kategori (gabungan).
     * Kompleksitas Waktu: O(n) karena harus menggabungkan isi semua bucket,
     * dengan n = total jumlah produk di seluruh katalog.
     */
    public List<Product> getAllProducts() {
        List<Product> all = new ArrayList<>();
        for (List<Product> kategoriList : catalogByCategory.values()) {
            all.addAll(kategoriList);
        }
        return all;
    }

    /** Mengambil satu produk berdasarkan ID. Kompleksitas: O(1) via HashMap. */
    public Product getProductById(String id) {
        return productsById.get(id);
    }

    /** Mengambil daftar nama semua kategori yang sudah ada di katalog. */
    public Set<String> getAllCategories() {
        return catalogByCategory.keySet();
    }

    // ----------------------------------------------------------------
    // FITUR 2: FILTER KATA TERLARANG
    // ----------------------------------------------------------------

    /**
     * Memindai teks deskripsi produk untuk mendeteksi kata terlarang.
     * Cara kerja: deskripsi dipecah per kata (tokenisasi), lalu setiap
     * token dicek ke dalam HashSet forbiddenKeywords secara case-insensitive.
     * Khusus untuk frasa 2 kata seperti "Grade Ori", dicek juga gabungan
     * 2 token berurutan.
     *
     * Kompleksitas Waktu: O(k), dengan k = jumlah kata dalam deskripsi.
     * Alasan: setiap kata hanya diperiksa SEKALI, dan pengecekan
     * "apakah kata ini terlarang" ke HashSet adalah O(1) rata-rata
     * (berbeda dengan kalau forbiddenKeywords berupa List/Array,
     * yang akan membuat kompleksitas total menjadi O(k*m)).
     *
     * @return ValidationResult — valid=true jika aman, atau valid=false
     *         beserta kata terlarang yang ditemukan.
     */
    public ValidationResult validateDescription(String deskripsi) {
        if (deskripsi == null || deskripsi.isBlank()) {
            return new ValidationResult(true, null);
        }

        String[] kataKata = deskripsi.trim().split("\\s+");

        for (int i = 0; i < kataKata.length; i++) {
            String kataBersih = bersihkanTandaBaca(kataKata[i]);
            String kataTunggal = kataBersih.toUpperCase();

            // Cek kata tunggal, mis. "KW", "Fake", "Palsu"
            if (forbiddenKeywords.contains(kataTunggal)) {
                return new ValidationResult(false, kataBersih);
            }

            // Cek frasa 2 kata berurutan, mis. "Grade Ori", "Super Copy"
            if (i < kataKata.length - 1) {
                String kataBersihBerikutnya = bersihkanTandaBaca(kataKata[i + 1]);
                String frasaDuaKata = (kataBersih + " " + kataBersihBerikutnya).toUpperCase();
                if (forbiddenKeywords.contains(frasaDuaKata)) {
                    return new ValidationResult(false, kataBersih + " " + kataBersihBerikutnya);
                }
            }
        }

        return new ValidationResult(true, null);
    }

    /** Helper: membuang tanda baca di tepi kata (dipakai untuk pengecekan & display pesan). */
    private String bersihkanTandaBaca(String kata) {
        return kata.replaceAll("[.,!?;:()\\[\\]]", "");
    }

    /** Memungkinkan Frontend/Admin menambah kata terlarang baru. Kompleksitas: O(1). */
    public void tambahKataTerlarang(String kataBaru) {
        forbiddenKeywords.add(kataBaru.toUpperCase());
    }

    // ----------------------------------------------------------------
    // FITUR 3: PENYAJIAN TERURUT (SORTING)
    // ----------------------------------------------------------------

    /**
     * Mengurutkan daftar produk berdasarkan HARGA TERMURAH (ascending).
     * Menggunakan Collections.sort() dengan Comparator, yang di balik
     * layar Java memakai algoritma TimSort (hybrid Merge Sort + Insertion Sort).
     *
     * Kompleksitas Waktu: O(n log n) pada kasus rata-rata maupun terburuk,
     * dengan n = jumlah produk yang diurutkan. Ini jauh lebih efisien
     * dibanding algoritma sederhana seperti Bubble/Selection Sort yang O(n^2),
     * apalagi jika katalog produk SneakerVault terus bertambah banyak.
     *
     * Catatan: dibuat salinan list (defensive copy) agar urutan asli
     * di dalam catalogByCategory / productsById tidak ikut berubah.
     */
    public List<Product> sortByPriceAsc(List<Product> products) {
        List<Product> hasil = new ArrayList<>(products);
        Collections.sort(hasil, Comparator.comparingDouble(Product::getHarga));
        return hasil;
    }

    /**
     * Mengurutkan daftar produk berdasarkan RATING TERTINGGI (descending).
     * Sama seperti sortByPriceAsc, memakai Collections.sort + Comparator.
     *
     * Kompleksitas Waktu: O(n log n) — TimSort, n = jumlah produk.
     * Comparator.comparingDouble(...).reversed() hanya membalik urutan
     * perbandingan, tidak menambah kompleksitas asimptotik algoritmanya.
     */
    public List<Product> sortByRatingDesc(List<Product> products) {
        List<Product> hasil = new ArrayList<>(products);
        Collections.sort(hasil, Comparator.comparingDouble(Product::getRating).reversed());
        return hasil;
    }

    /**
     * Method sorting generik — memungkinkan Frontend mengirim Comparator
     * custom sendiri (misal urut berdasarkan nama A-Z, atau kombinasi
     * kategori lalu harga) tanpa perlu menambah method baru di backend.
     *
     * Kompleksitas Waktu: O(n log n), sama seperti dua method di atas,
     * karena tetap memakai mesin sort bawaan Java (TimSort) yang sama;
     * yang berubah hanya aturan pembandingnya (Comparator).
     */
    public List<Product> sortCustom(List<Product> products, Comparator<Product> comparator) {
        List<Product> hasil = new ArrayList<>(products);
        Collections.sort(hasil, comparator);
        return hasil;
    }
}
