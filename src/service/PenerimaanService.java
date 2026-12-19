package service;

import dao.PemasokDAO;
import dao.PenerimaanBarangDAO;
import dao.ProdukDAO;
import model.DetailPenerimaan;
import model.Pemasok;
import model.PenerimaanBarang;
import model.Produk;
import model.TransaksiPenerimaanBarang;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class PenerimaanService {

    private final PenerimaanBarangDAO penerimaanDAO = new PenerimaanBarangDAO();
    private final PemasokDAO pemasokDAO = new PemasokDAO();
    private final ProdukDAO produkDAO = new ProdukDAO();

    // ==================== PENERIMAAN BARANG ====================

    public String generateNoPenerimaan() throws SQLException {
        return penerimaanDAO.generateNoPenerimaan();
    }

    public List<PenerimaanBarang> getAllPenerimaan() throws SQLException {
        return penerimaanDAO.getAll();
    }

    public TransaksiPenerimaanBarang getById(int idPenerimaan) throws SQLException {
        if (idPenerimaan <= 0) {
            tampilkanPeringatan("ID penerimaan tidak valid.");
            return null;
        }
        return penerimaanDAO.getById(idPenerimaan);
    }

    public List<DetailPenerimaan> getDetailByPenerimaan(int idPenerimaan) throws SQLException {
        if (idPenerimaan <= 0) {
            tampilkanPeringatan("ID penerimaan tidak valid.");
            return null;
        }
        return penerimaanDAO.getDetailByPenerimaan(idPenerimaan);
    }

    // Memvalidasi lalu menyimpan penerimaan barang dan menambah stok otomatis dalam 1 transaksi JDBC.
    public boolean simpanPenerimaan(TransaksiPenerimaanBarang transaksi) throws SQLException {
        if (transaksi == null) {
            tampilkanPeringatan("Data transaksi penerimaan tidak boleh kosong.");
            return false;
        }

        PenerimaanBarang header = transaksi.getHeader();
        if (header == null) {
            tampilkanPeringatan("Header penerimaan barang tidak boleh kosong.");
            return false;
        }

        if (header.getNoPenerimaan() == null || header.getNoPenerimaan().isBlank()) {
            tampilkanPeringatan("Nomor penerimaan harus diisi.");
            return false;
        }

        String noPenerimaan = header.getNoPenerimaan().trim();
        if (noPenerimaan.length() > 50) {
            tampilkanPeringatan("Nomor penerimaan maksimal 50 karakter.");
            return false;
        }
        header.setNoPenerimaan(noPenerimaan);

        if (header.getTanggal() == null) {
            header.setTanggal(LocalDateTime.now());
        }

        if (!transaksi.validasi()) {
            tampilkanPeringatan("Data penerimaan belum lengkap atau terdapat item yang tidak valid.");
            return false;
        }

        if (penerimaanDAO.getHeaderByNo(noPenerimaan) != null) {
            tampilkanPeringatan("Nomor penerimaan \"" + noPenerimaan + "\" sudah pernah dicatat.");
            return false;
        }

        if (pemasokDAO.getById(header.getIdPemasok()) == null) {
            tampilkanPeringatan("Pemasok tidak ditemukan.");
            return false;
        }

        Set<Integer> produkIds = new HashSet<>();
        for (DetailPenerimaan detail : transaksi.getDetails()) {
            if (detail.getQty() == null || detail.getQty().compareTo(BigDecimal.ZERO) <= 0) {
                tampilkanPeringatan("Jumlah barang diterima harus lebih dari 0.");
                return false;
            }
            if (detail.getHargaBeli() == null || detail.getHargaBeli().compareTo(BigDecimal.ZERO) < 0) {
                tampilkanPeringatan("Harga beli tidak boleh negatif.");
                return false;
            }

            if (!produkIds.add(detail.getIdProduk())) {
                tampilkanPeringatan("Produk dengan ID " + detail.getIdProduk() + " tercatat lebih dari sekali dalam satu transaksi.");
                return false;
            }

            Produk produk = produkDAO.getById(detail.getIdProduk());
            if (produk == null) {
                tampilkanPeringatan("Produk dengan ID " + detail.getIdProduk() + " tidak ditemukan.");
                return false;
            }
            if (!produk.isStatusAktif()) {
                tampilkanPeringatan("Produk \"" + produk.getNamaProduk() + "\" sedang tidak aktif.");
                return false;
            }

            detail.setNamaProduk(produk.getNamaProduk());
            detail.setSatuan(produk.getSatuan());
            detail.hitungSubtotal();
        }

        transaksi.hitungTotal();
        return penerimaanDAO.simpanTransaksi(transaksi);
    }

    // ==================== PEMASOK ====================

    public List<Pemasok> getAllPemasok() throws SQLException {
        return pemasokDAO.getAll();
    }

    public Pemasok getPemasokById(int idPemasok) throws SQLException {
        if (idPemasok <= 0) {
            tampilkanPeringatan("ID pemasok tidak valid.");
            return null;
        }
        return pemasokDAO.getById(idPemasok);
    }

    public boolean tambahPemasok(Pemasok pemasok) throws SQLException {
        if (!validasiPemasok(pemasok)) {
            return false;
        }
        return pemasokDAO.insert(pemasok);
    }

    public boolean ubahPemasok(Pemasok pemasok) throws SQLException {
        if (!validasiPemasok(pemasok)) {
            return false;
        }

        if (pemasok.getIdPemasok() <= 0) {
            tampilkanPeringatan("ID pemasok tidak valid.");
            return false;
        }

        return pemasokDAO.update(pemasok);
    }

    public boolean hapusPemasok(int idPemasok) throws SQLException {
        if (idPemasok <= 0) {
            tampilkanPeringatan("ID pemasok tidak valid.");
            return false;
        }
        return pemasokDAO.delete(idPemasok);
    }

    private boolean validasiPemasok(Pemasok pemasok) {
        if (pemasok == null) {
            tampilkanPeringatan("Data pemasok tidak boleh kosong.");
            return false;
        }
        if (pemasok.getNamaPemasok() == null || pemasok.getNamaPemasok().isBlank()) {
            tampilkanPeringatan("Nama pemasok harus diisi.");
            return false;
        }

        String namaPemasok = pemasok.getNamaPemasok().trim();
        if (namaPemasok.length() > 100) {
            tampilkanPeringatan("Nama pemasok maksimal 100 karakter.");
            return false;
        }

        String alamat = pemasok.getAlamat();
        if (alamat != null) {
            alamat = alamat.trim();
            if (alamat.length() > 255) {
                tampilkanPeringatan("Alamat pemasok maksimal 255 karakter.");
                return false;
            }
            pemasok.setAlamat(alamat);
        }

        String noTelepon = pemasok.getNoTelepon();
        if (noTelepon != null) {
            noTelepon = noTelepon.trim();
            if (noTelepon.length() > 20) {
                tampilkanPeringatan("Nomor telepon maksimal 20 karakter.");
                return false;
            }
            pemasok.setNoTelepon(noTelepon);
        }

        pemasok.setNamaPemasok(namaPemasok);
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
