package dao;

import config.DatabaseConnection;
import model.DetailPenerimaan;
import model.PenerimaanBarang;
import model.TransaksiPenerimaanBarang;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class PenerimaanBarangDAO {

    private final ProdukDAO produkDAO;

    public PenerimaanBarangDAO() {
        this.produkDAO = new ProdukDAO();
    }

    // Menyimpan header, detail penerimaan, dan menambah stok dalam satu transaksi JDBC.
    // Jika salah satu langkah gagal, seluruh perubahan di-rollback.
    public boolean simpanTransaksi(TransaksiPenerimaanBarang transaksi) throws SQLException {
        if (transaksi == null || !transaksi.validasi()) {
            tampilkanPeringatan("Data transaksi penerimaan barang tidak valid.");
            return false;
        }

        transaksi.hitungTotal();
        PenerimaanBarang header = transaksi.getHeader();
        if (header.getTanggal() == null) {
            header.setTanggal(LocalDateTime.now());
        }

        String sqlHeader = "INSERT INTO penerimaan_barang " +
            "(no_penerimaan, tanggal, id_pemasok, id_pengguna, total) " +
            "VALUES (?, ?, ?, ?, ?)";
        String sqlDetail = "INSERT INTO detail_penerimaan " +
            "(id_penerimaan, id_produk, qty, harga_beli, subtotal) " +
            "VALUES (?, ?, ?, ?, ?)";

        try (Connection connection = DatabaseConnection.getConnection()) {
            boolean autoCommitSebelumnya = connection.getAutoCommit();
            connection.setAutoCommit(false);

            try {
                int idPenerimaan;
                try (PreparedStatement stmtHeader = connection.prepareStatement(
                        sqlHeader, Statement.RETURN_GENERATED_KEYS)) {

                    stmtHeader.setString(1, header.getNoPenerimaan());
                    stmtHeader.setTimestamp(2, Timestamp.valueOf(header.getTanggal()));
                    stmtHeader.setInt(3, header.getIdPemasok());
                    stmtHeader.setInt(4, header.getIdPengguna());
                    stmtHeader.setBigDecimal(5, header.getTotal());

                    int hasilHeader = stmtHeader.executeUpdate();
                    if (hasilHeader <= 0) {
                        throw new SQLException("Gagal menyimpan header penerimaan barang.");
                    }

                    try (ResultSet generatedKeys = stmtHeader.getGeneratedKeys()) {
                        if (!generatedKeys.next()) {
                            throw new SQLException("Gagal mendapatkan ID penerimaan barang.");
                        }
                        idPenerimaan = generatedKeys.getInt(1);
                        header.setIdPenerimaan(idPenerimaan);
                    }
                }

                try (PreparedStatement stmtDetail = connection.prepareStatement(
                        sqlDetail, Statement.RETURN_GENERATED_KEYS)) {

                    for (DetailPenerimaan detail : transaksi.getDetails()) {
                        detail.setIdPenerimaan(idPenerimaan);
                        detail.hitungSubtotal();

                        stmtDetail.setInt(1, idPenerimaan);
                        stmtDetail.setInt(2, detail.getIdProduk());
                        stmtDetail.setBigDecimal(3, detail.getQty());
                        stmtDetail.setBigDecimal(4, detail.getHargaBeli());
                        stmtDetail.setBigDecimal(5, detail.getSubtotal());

                        int hasilDetail = stmtDetail.executeUpdate();
                        if (hasilDetail <= 0) {
                            throw new SQLException("Gagal menyimpan detail penerimaan produk ID " + detail.getIdProduk());
                        }

                        try (ResultSet detailKeys = stmtDetail.getGeneratedKeys()) {
                            if (detailKeys.next()) {
                                detail.setIdDetailPenerimaan(detailKeys.getInt(1));
                            }
                        }

                        boolean stokBerhasil = produkDAO.tambahStok(
                            connection,
                            detail.getIdProduk(),
                            detail.getQty()
                        );
                        if (!stokBerhasil) {
                            throw new SQLException("Gagal menambah stok untuk produk ID " + detail.getIdProduk());
                        }
                    }
                }

                connection.commit();
                return true;
            } catch (SQLException | RuntimeException ex) {
                try {
                    connection.rollback();
                } catch (SQLException rollbackEx) {
                    ex.addSuppressed(rollbackEx);
                }
                throw ex;
            } finally {
                try {
                    connection.setAutoCommit(autoCommitSebelumnya);
                } catch (SQLException ignored) {
                    // Koneksi akan segera ditutup oleh try-with-resources.
                }
            }
        }
    }

    public List<PenerimaanBarang> getAll() throws SQLException {
        List<PenerimaanBarang> daftarPenerimaan = new ArrayList<>();
        String sql =
            "SELECT pb.*, pm.nama_pemasok, pg.nama AS nama_pengguna " +
            "FROM penerimaan_barang pb " +
            "INNER JOIN pemasok pm ON pb.id_pemasok = pm.id_pemasok " +
            "INNER JOIN pengguna pg ON pb.id_pengguna = pg.id_pengguna " +
            "ORDER BY pb.tanggal DESC, pb.id_penerimaan DESC";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {

            while (result.next()) {
                daftarPenerimaan.add(mapPenerimaan(result));
            }
        }

        return daftarPenerimaan;
    }

    public PenerimaanBarang getHeaderByNo(String noPenerimaan) throws SQLException {
        String sql =
            "SELECT pb.*, pm.nama_pemasok, pg.nama AS nama_pengguna " +
            "FROM penerimaan_barang pb " +
            "INNER JOIN pemasok pm ON pb.id_pemasok = pm.id_pemasok " +
            "INNER JOIN pengguna pg ON pb.id_pengguna = pg.id_pengguna " +
            "WHERE pb.no_penerimaan = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, noPenerimaan);

            try (ResultSet result = statement.executeQuery()) {
                if (result.next()) {
                    return mapPenerimaan(result);
                }
            }
        }

        return null;
    }

    public TransaksiPenerimaanBarang getById(int idPenerimaan) throws SQLException {
        String sql =
            "SELECT pb.*, pm.nama_pemasok, pg.nama AS nama_pengguna " +
            "FROM penerimaan_barang pb " +
            "INNER JOIN pemasok pm ON pb.id_pemasok = pm.id_pemasok " +
            "INNER JOIN pengguna pg ON pb.id_pengguna = pg.id_pengguna " +
            "WHERE pb.id_penerimaan = ?";

        PenerimaanBarang header = null;
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, idPenerimaan);

            try (ResultSet result = statement.executeQuery()) {
                if (result.next()) {
                    header = mapPenerimaan(result);
                }
            }
        }

        if (header == null) {
            return null;
        }

        List<DetailPenerimaan> details = getDetailByPenerimaan(idPenerimaan);
        return new TransaksiPenerimaanBarang(header, details);
    }

    public List<DetailPenerimaan> getDetailByPenerimaan(int idPenerimaan) throws SQLException {
        List<DetailPenerimaan> daftarDetail = new ArrayList<>();
        String sql =
            "SELECT dp.*, p.nama_produk, p.satuan " +
            "FROM detail_penerimaan dp " +
            "INNER JOIN produk p ON dp.id_produk = p.id_produk " +
            "WHERE dp.id_penerimaan = ? " +
            "ORDER BY dp.id_detail_penerimaan ASC";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, idPenerimaan);

            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    DetailPenerimaan detail = new DetailPenerimaan();
                    detail.setIdDetailPenerimaan(result.getInt("id_detail_penerimaan"));
                    detail.setIdPenerimaan(result.getInt("id_penerimaan"));
                    detail.setIdProduk(result.getInt("id_produk"));
                    detail.setQty(result.getBigDecimal("qty"));
                    detail.setHargaBeli(result.getBigDecimal("harga_beli"));
                    detail.setSubtotal(result.getBigDecimal("subtotal"));
                    detail.setNamaProduk(result.getString("nama_produk"));
                    detail.setSatuan(result.getString("satuan"));
                    daftarDetail.add(detail);
                }
            }
        }

        return daftarDetail;
    }

    public String generateNoPenerimaan() throws SQLException {
        String tanggalKode = LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE);
        String prefix = "TRM-" + tanggalKode + "-";
        String sql = "SELECT no_penerimaan FROM penerimaan_barang " +
            "WHERE no_penerimaan LIKE ? " +
            "ORDER BY no_penerimaan DESC LIMIT 1";

        int urutan = 1;
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, prefix + "%");

            try (ResultSet result = statement.executeQuery()) {
                if (result.next()) {
                    String lastNo = result.getString("no_penerimaan");
                    if (lastNo != null && lastNo.length() > prefix.length()) {
                        String suffix = lastNo.substring(prefix.length());
                        try {
                            urutan = Integer.parseInt(suffix) + 1;
                        } catch (NumberFormatException ignored) {
                            urutan = 1;
                        }
                    }
                }
            }
        }

        return String.format("%s%04d", prefix, urutan);
    }

    private PenerimaanBarang mapPenerimaan(ResultSet result) throws SQLException {
        Timestamp timestamp = result.getTimestamp("tanggal");
        LocalDateTime tanggal = null;
        if (timestamp != null) {
            tanggal = timestamp.toLocalDateTime();
        }

        PenerimaanBarang penerimaan = new PenerimaanBarang(
            result.getInt("id_penerimaan"),
            result.getString("no_penerimaan"),
            tanggal,
            result.getInt("id_pemasok"),
            result.getInt("id_pengguna"),
            result.getBigDecimal("total")
        );
        penerimaan.setNamaPemasok(result.getString("nama_pemasok"));
        penerimaan.setNamaPengguna(result.getString("nama_pengguna"));
        return penerimaan;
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
