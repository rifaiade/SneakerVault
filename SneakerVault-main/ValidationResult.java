/**
 * Class ValidationResult
 * -----------------------------------------------------------
 * Objek pembungkus hasil pengecekan deskripsi produk.
 * Dipisah jadi class sendiri (bukan sekadar boolean) supaya
 * Frontend bisa langsung menampilkan ALASAN penolakan ke user,
 * tanpa harus menebak-nebak kata terlarang mana yang terdeteksi.
 */
public class ValidationResult {

    private final boolean valid;
    private final String rejectedKeyword; // null jika valid / jika penolakan bukan karena kata terlarang
    private final String customMessage;   // jika diisi, dipakai langsung sebagai pesan (mis. untuk kasus ID duplikat)

    // Dipakai oleh hasil pengecekan kata terlarang
    public ValidationResult(boolean valid, String rejectedKeyword) {
        this.valid = valid;
        this.rejectedKeyword = rejectedKeyword;
        this.customMessage = null;
    }

    // Dipakai untuk kasus penolakan lain di luar kata terlarang (mis. ID duplikat)
    public ValidationResult(boolean valid, String rejectedKeyword, String customMessage) {
        this.valid = valid;
        this.rejectedKeyword = rejectedKeyword;
        this.customMessage = customMessage;
    }

    public boolean isValid() {
        return valid;
    }

    public String getRejectedKeyword() {
        return rejectedKeyword;
    }

    /**
     * Pesan siap pakai untuk ditampilkan Frontend.
     */
    public String getMessage() {
        if (valid) {
            return "Deskripsi aman, produk dapat ditambahkan ke katalog.";
        }
        if (customMessage != null) {
            return customMessage;
        }
        return "Produk DITOLAK! Deskripsi mengandung kata terlarang: \"" + rejectedKeyword + "\"";
    }
}
