package dao;

import config.DatabaseConnection;
import model.DetailPenjualan;
import model.KeranjangItem;
import model.Penjualan;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.sql.Types;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

// DAO untuk transaksi penjualan, detail penjualan, pengurangan stok, dan riwayat.
public class PenjualanDAO {

    // Menyimpan header penjualan, detail penjualan, dan mengurangi stok produk dalam satu transaksi database.
    public int simpanPenjualan(Penjualan penjualan, List<DetailPenjualan> details) throws SQLException {
        String sqlPenjualan = "INSERT INTO penjualan (no_transaksi, tanggal, id_pengguna, id_anggota, total, uang_bayar, kembalian) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";
        String sqlDetail = "INSERT INTO detail_penjualan (id_penjualan, id_produk, qty, harga_jual, subtotal) "
                + "VALUES (?, ?, ?, ?, ?)";
        String sqlUpdateStok = "UPDATE produk SET stok = stok - ? WHERE id_produk = ? AND stok >= ?";

        Connection conn = null;
        try {
            conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false);

            int idPenjualan = 0;
            try (PreparedStatement ps = conn.prepareStatement(sqlPenjualan, Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, penjualan.getNoTransaksi());
                ps.setTimestamp(2, Timestamp.valueOf(penjualan.getTanggal()));
                ps.setInt(3, penjualan.getIdPengguna());
                if (penjualan.getIdAnggota() != null) {
                    ps.setInt(4, penjualan.getIdAnggota());
                } else {
                    ps.setNull(4, Types.INTEGER);
                }
                ps.setBigDecimal(5, penjualan.getTotal());
                ps.setBigDecimal(6, penjualan.getUangBayar());
                ps.setBigDecimal(7, penjualan.getKembalian());
                ps.executeUpdate();

                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        idPenjualan = rs.getInt(1);
                        penjualan.setIdPenjualan(idPenjualan);
                    } else {
                        throw new SQLException("Gagal mendapatkan ID penjualan.");
                    }
                }
            }

            try (PreparedStatement psDetail = conn.prepareStatement(sqlDetail);
                 PreparedStatement psStok = conn.prepareStatement(sqlUpdateStok)) {
                for (DetailPenjualan item : details) {
                    // Validasi dan kurangi stok secara atomik
                    psStok.setInt(1, item.getQty());
                    psStok.setInt(2, item.getIdProduk());
                    psStok.setInt(3, item.getQty());
                    int updated = psStok.executeUpdate();
                    if (updated == 0) {
                        throw new SQLException("Stok tidak mencukupi untuk produk ID: " + item.getIdProduk());
                    }

                    // Simpan detail penjualan
                    psDetail.setInt(1, idPenjualan);
                    psDetail.setInt(2, item.getIdProduk());
                    psDetail.setInt(3, item.getQty());
                    psDetail.setBigDecimal(4, item.getHargaJual());
                    psDetail.setBigDecimal(5, item.getSubtotal());
                    psDetail.addBatch();
                }
                psDetail.executeBatch();
            }

            conn.commit();
            return idPenjualan;
        } catch (SQLException ex) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException rollbackEx) {
                    ex.addSuppressed(rollbackEx);
                }
            }
            throw ex;
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException ignored) {
                }
            }
        }
    }

    // Mengambil riwayat penjualan berdasarkan rentang tanggal.
    public List<Penjualan> getRiwayatPenjualan(LocalDate startDate, LocalDate endDate) throws SQLException {
        String sql = "SELECT p.id_penjualan, p.no_transaksi, p.tanggal, p.id_pengguna, p.id_anggota, "
                + "p.total, p.uang_bayar, p.kembalian, u.nama AS nama_kasir, a.nama AS nama_anggota "
                + "FROM penjualan p "
                + "JOIN pengguna u ON p.id_pengguna = u.id_pengguna "
                + "LEFT JOIN anggota a ON p.id_anggota = a.id_anggota "
                + "WHERE DATE(p.tanggal) BETWEEN ? AND ? "
                + "ORDER BY p.tanggal DESC";

        List<Penjualan> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDate(1, java.sql.Date.valueOf(startDate));
            ps.setDate(2, java.sql.Date.valueOf(endDate));

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Penjualan p = new Penjualan(
                            rs.getInt("id_penjualan"),
                            rs.getString("no_transaksi"),
                            rs.getTimestamp("tanggal").toLocalDateTime(),
                            rs.getInt("id_pengguna"),
                            (Integer) rs.getObject("id_anggota"),
                            rs.getBigDecimal("total"),
                            rs.getBigDecimal("uang_bayar"),
                            rs.getBigDecimal("kembalian")
                    );
                    p.setNamaKasir(rs.getString("nama_kasir"));
                    p.setNamaAnggota(rs.getString("nama_anggota"));
                    list.add(p);
                }
            }
        }
        return list;
    }

    // Mengambil daftar detail item dari suatu transaksi penjualan.
    public List<DetailPenjualan> getDetailByPenjualanId(int idPenjualan) throws SQLException {
        String sql = "SELECT d.id_detail_penjualan, d.id_penjualan, d.id_produk, d.qty, d.harga_jual, d.subtotal, "
                + "pr.nama_produk, pr.satuan "
                + "FROM detail_penjualan d "
                + "JOIN produk pr ON d.id_produk = pr.id_produk "
                + "WHERE d.id_penjualan = ?";

        List<DetailPenjualan> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idPenjualan);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    DetailPenjualan d = new DetailPenjualan();
                    d.setIdDetailPenjualan(rs.getInt("id_detail_penjualan"));
                    d.setIdPenjualan(rs.getInt("id_penjualan"));
                    d.setIdProduk(rs.getInt("id_produk"));
                    d.setQty(rs.getInt("qty"));
                    d.setHargaJual(rs.getBigDecimal("harga_jual"));
                    d.setSubtotal(rs.getBigDecimal("subtotal"));
                    d.setNamaProduk(rs.getString("nama_produk"));
                    d.setSatuan(rs.getString("satuan"));
                    list.add(d);
                }
            }
        }
        return list;
    }

    // Mengambil daftar produk yang stoknya > 0 untuk dipilih di halaman kasir.
    public List<KeranjangItem> getProdukTersedia() throws SQLException {
        String sql = "SELECT id_produk, nama_produk, satuan, harga_jual, stok FROM produk WHERE stok > 0 AND status_aktif = 1 ORDER BY nama_produk ASC";
        List<KeranjangItem> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new KeranjangItem(
                        rs.getInt("id_produk"),
                        rs.getString("nama_produk"),
                        rs.getString("satuan"),
                        rs.getBigDecimal("harga_jual"),
                        rs.getInt("stok"),
                        0
                ));
            }
        }
        return list;
    }
}
