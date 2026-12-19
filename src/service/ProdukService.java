package service;

import dao.KategoriDAO;
import dao.ProdukDAO;
import model.Kategori;
import model.Produk;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;

public class ProdukService {

    private final ProdukDAO produkDAO = new ProdukDAO();
    private final KategoriDAO kategoriDAO = new KategoriDAO();

    // ==================== PRODUK ====================

    public List<Produk> getAll() throws SQLException {
        return produkDAO.getAll();
    }

    public List<Produk> getAllAktif() throws SQLException {
        return produkDAO.getAllAktif();
    }

    public List<Produk> getStokMinimum() throws SQLException {
        return produkDAO.getStokMinimum();
    }

    public List<Produk> cariProduk(String keyword) throws SQLException {
        if (keyword == null || keyword.isBlank()) {
            return produkDAO.getAll();
        }
        return produkDAO.search(keyword.trim());
    }

    public Produk getById(int idProduk) throws SQLException {
        if (idProduk <= 0) {
            tampilkanPeringatan("ID produk tidak valid.");
            return null;
        }
        return produkDAO.getById(idProduk);
    }

    public boolean tambahProduk(Produk produk) throws SQLException {
        if (!validasiProduk(produk)) {
            return false;
        }

        if (kategoriDAO.getById(produk.getIdKategori()) == null) {
            tampilkanPeringatan("Kategori produk tidak ditemukan.");
            return false;
        }

        return produkDAO.insert(produk);
    }

    public boolean ubahProduk(Produk produk) throws SQLException {
        if (!validasiProduk(produk)) {
            return false;
        }

        if (produk.getIdProduk() <= 0) {
            tampilkanPeringatan("ID produk tidak valid.");
            return false;
        }

        if (kategoriDAO.getById(produk.getIdKategori()) == null) {
            tampilkanPeringatan("Kategori produk tidak ditemukan.");
            return false;
        }

        return produkDAO.update(produk);
    }

    public boolean nonaktifkanProduk(int idProduk) throws SQLException {
        if (idProduk <= 0) {
            tampilkanPeringatan("ID produk tidak valid.");
            return false;
        }
        return produkDAO.setStatusAktif(idProduk, false);
    }

    public boolean aktifkanProduk(int idProduk) throws SQLException {
        if (idProduk <= 0) {
            tampilkanPeringatan("ID produk tidak valid.");
            return false;
        }
        return produkDAO.setStatusAktif(idProduk, true);
    }

    public boolean hapusProduk(int idProduk) throws SQLException {
        if (idProduk <= 0) {
            tampilkanPeringatan("ID produk tidak valid.");
            return false;
        }
        return produkDAO.delete(idProduk);
    }

    // ==================== VALIDASI & STOK ====================

    public boolean isStokCukup(int idProduk, BigDecimal qty) throws SQLException {
        if (idProduk <= 0 || qty == null || qty.compareTo(BigDecimal.ZERO) <= 0) {
            return false;
        }

        Produk produk = produkDAO.getById(idProduk);
        if (produk == null || !produk.isStatusAktif()) {
            return false;
        }

        return produk.getStok().compareTo(qty) >= 0;
    }

    public boolean isStokMinimum(Produk produk) {
        if (produk == null) {
            return false;
        }
        return produk.isStokMinimum();
    }

    public boolean cekDanValidasiStok(int idProduk, BigDecimal qty) throws SQLException {
        if (idProduk <= 0) {
            tampilkanPeringatan("ID produk tidak valid.");
            return false;
        }
        if (qty == null || qty.compareTo(BigDecimal.ZERO) <= 0) {
            tampilkanPeringatan("Jumlah barang harus lebih dari 0.");
            return false;
        }

        Produk produk = produkDAO.getById(idProduk);
        if (produk == null) {
            tampilkanPeringatan("Produk tidak ditemukan.");
            return false;
        }
        if (!produk.isStatusAktif()) {
            tampilkanPeringatan("Produk \"" + produk.getNamaProduk() + "\" sedang tidak aktif.");
            return false;
        }
        if (produk.getStok().compareTo(qty) < 0) {
            tampilkanPeringatan(
                "Stok \"" + produk.getNamaProduk() + "\" tidak mencukupi. " +
                "Stok tersedia: " + produk.getStok() + " " + produk.getSatuan() + "."
            );
            return false;
        }
        return true;
    }

    public boolean tambahStok(int idProduk, BigDecimal qty) throws SQLException {
        if (idProduk <= 0) {
            tampilkanPeringatan("ID produk tidak valid.");
            return false;
        }
        if (qty == null || qty.compareTo(BigDecimal.ZERO) <= 0) {
            tampilkanPeringatan("Jumlah penambahan stok harus lebih dari 0.");
            return false;
        }
        return produkDAO.tambahStok(idProduk, qty);
    }

    public boolean kurangiStok(int idProduk, BigDecimal qty) throws SQLException {
        if (!cekDanValidasiStok(idProduk, qty)) {
            return false;
        }
        return produkDAO.kurangiStok(idProduk, qty);
    }

    // ==================== KATEGORI ====================

    public List<Kategori> getAllKategori() throws SQLException {
        return kategoriDAO.getAll();
    }

    public Kategori getKategoriById(int idKategori) throws SQLException {
        if (idKategori <= 0) {
            tampilkanPeringatan("ID kategori tidak valid.");
            return null;
        }
        return kategoriDAO.getById(idKategori);
    }

    public boolean tambahKategori(Kategori kategori) throws SQLException {
        if (!validasiKategori(kategori)) {
            return false;
        }

        if (kategoriDAO.getByNama(kategori.getNamaKategori()) != null) {
            tampilkanPeringatan("Nama kategori \"" + kategori.getNamaKategori() + "\" sudah terdaftar.");
            return false;
        }

        return kategoriDAO.insert(kategori);
    }

    public boolean ubahKategori(Kategori kategori) throws SQLException {
        if (!validasiKategori(kategori)) {
            return false;
        }

        if (kategori.getIdKategori() <= 0) {
            tampilkanPeringatan("ID kategori tidak valid.");
            return false;
        }

        Kategori existing = kategoriDAO.getByNama(kategori.getNamaKategori());
        if (existing != null && existing.getIdKategori() != kategori.getIdKategori()) {
            tampilkanPeringatan("Nama kategori \"" + kategori.getNamaKategori() + "\" sudah digunakan kategori lain.");
            return false;
        }

        return kategoriDAO.update(kategori);
    }

    public boolean hapusKategori(int idKategori) throws SQLException {
        if (idKategori <= 0) {
            tampilkanPeringatan("ID kategori tidak valid.");
            return false;
        }
        return kategoriDAO.delete(idKategori);
    }

    // ==================== HELPER VALIDASI ====================

    private boolean validasiProduk(Produk produk) {
        if (produk == null) {
            tampilkanPeringatan("Data produk tidak boleh kosong.");
            return false;
        }
        if (produk.getIdKategori() <= 0) {
            tampilkanPeringatan("Kategori produk harus dipilih.");
            return false;
        }
        if (produk.getNamaProduk() == null || produk.getNamaProduk().isBlank()) {
            tampilkanPeringatan("Nama produk harus diisi.");
            return false;
        }
        if (produk.getSatuan() == null || produk.getSatuan().isBlank()) {
            tampilkanPeringatan("Satuan produk harus diisi.");
            return false;
        }

        String namaProduk = produk.getNamaProduk().trim();
        String satuan = produk.getSatuan().trim();

        if (namaProduk.length() > 150) {
            tampilkanPeringatan("Nama produk maksimal 150 karakter.");
            return false;
        }
        if (satuan.length() > 30) {
            tampilkanPeringatan("Satuan maksimal 30 karakter.");
            return false;
        }
        if (produk.getHargaBeli().compareTo(BigDecimal.ZERO) < 0) {
            tampilkanPeringatan("Harga beli tidak boleh negatif.");
            return false;
        }
        if (produk.getHargaJual().compareTo(BigDecimal.ZERO) < 0) {
            tampilkanPeringatan("Harga jual tidak boleh negatif.");
            return false;
        }
        if (produk.getStok().compareTo(BigDecimal.ZERO) < 0) {
            tampilkanPeringatan("Stok tidak boleh negatif.");
            return false;
        }
        if (produk.getStokMinimum().compareTo(BigDecimal.ZERO) < 0) {
            tampilkanPeringatan("Stok minimum tidak boleh negatif.");
            return false;
        }

        produk.setNamaProduk(namaProduk);
        produk.setSatuan(satuan);
        return true;
    }

    private boolean validasiKategori(Kategori kategori) {
        if (kategori == null) {
            tampilkanPeringatan("Data kategori tidak boleh kosong.");
            return false;
        }
        if (kategori.getNamaKategori() == null || kategori.getNamaKategori().isBlank()) {
            tampilkanPeringatan("Nama kategori harus diisi.");
            return false;
        }

        String namaKategori = kategori.getNamaKategori().trim();
        if (namaKategori.length() > 100) {
            tampilkanPeringatan("Nama kategori maksimal 100 karakter.");
            return false;
        }

        String deskripsi = kategori.getDeskripsi();
        if (deskripsi != null) {
            deskripsi = deskripsi.trim();
            if (deskripsi.length() > 255) {
                tampilkanPeringatan("Deskripsi maksimal 255 karakter.");
                return false;
            }
            kategori.setDeskripsi(deskripsi);
        }

        kategori.setNamaKategori(namaKategori);
        return true;
    }

    private void tampilkanPeringatan(String pesan) {
        if (SwingUtilities.isEventDispatchThread()) {
            JOptionPane.showMessageDialog(null, pesan, "Peringatan", JOptionPane.WARNING_MESSAGE);
        } else {
            SwingUtilities.invokeLater(() ->
                JOptionPane.showMessageDialog(null, pesan, "Peringatan", JOptionPane.WARNING_MESSAGE)
            );
        }
    }
}
