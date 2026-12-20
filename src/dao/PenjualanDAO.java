package dao;

import config.DatabaseConnection;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import model.DetailPenjualan;
import model.KeranjangItem;
import model.Penjualan;

public class PenjualanDAO {

    public boolean simpanPenjualan(Penjualan penjualan, List<DetailPenjualan> details) throws SQLException {
        String sqlPenjualan = "INSERT INTO penjualan "
                + "(no_transaksi, tanggal, id_pengguna, id_anggota, total, uang_bayar, kembalian) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";

        String sqlDetail = "INSERT INTO detail_penjualan "
                + "(id_penjualan, id_produk, qty, harga_jual, subtotal) "
                + "VALUES (?, ?, ?, ?, ?)";

        String sqlStok = "UPDATE produk SET stok = stok - ? "
                + "WHERE id_produk = ? AND stok >= ?";

        try (Connection conn = DatabaseConnection.getConnection()) {
            boolean autoCommitAwal = conn.getAutoCommit();

            try {
                conn.setAutoCommit(false);

                int idPenjualan;

                try (PreparedStatement ps = conn.prepareStatement(
                        sqlPenjualan, PreparedStatement.RETURN_GENERATED_KEYS)) {

                    ps.setString(1, penjualan.getNoTransaksi());
                    ps.setTimestamp(2, Timestamp.valueOf(penjualan.getTanggal()));
                    ps.setInt(3, penjualan.getIdPengguna());

                    if (penjualan.getIdAnggota() == null) {
                        ps.setNull(4, java.sql.Types.INTEGER);
                    } else {
                        ps.setInt(4, penjualan.getIdAnggota());
                    }

                    ps.setBigDecimal(5, penjualan.getTotal());
                    ps.setBigDecimal(6, penjualan.getUangBayar());
                    ps.setBigDecimal(7, penjualan.getKembalian());

                    ps.executeUpdate();

                    try (ResultSet rs = ps.getGeneratedKeys()) {
                        if (!rs.next()) {
                            throw new SQLException("ID penjualan tidak berhasil dibuat.");
                        }
                        idPenjualan = rs.getInt(1);
                    }
                }

                try (PreparedStatement psDetail = conn.prepareStatement(sqlDetail);
                     PreparedStatement psStok = conn.prepareStatement(sqlStok)) {

                    for (DetailPenjualan detail : details) {
                        psStok.setBigDecimal(1, detail.getQty());
                        psStok.setInt(2, detail.getIdProduk());
                        psStok.setBigDecimal(3, detail.getQty());

                        int stokBerhasilDiubah = psStok.executeUpdate();

                        if (stokBerhasilDiubah == 0) {
                            throw new SQLException(
                                    "Stok produk " + detail.getNamaProduk() + " tidak mencukupi."
                            );
                        }

                        psDetail.setInt(1, idPenjualan);
                        psDetail.setInt(2, detail.getIdProduk());
                        psDetail.setBigDecimal(3, detail.getQty());
                        psDetail.setBigDecimal(4, detail.getHargaJual());
                        psDetail.setBigDecimal(5, detail.getSubtotal());
                        psDetail.executeUpdate();
                    }
                }

                conn.commit();
                return true;

            } catch (SQLException | RuntimeException ex) {
                conn.rollback();
                throw ex;

            } finally {
                conn.setAutoCommit(autoCommitAwal);
            }
        }
    }

    public List<KeranjangItem> getProdukTersedia() throws SQLException {
        List<KeranjangItem> daftar = new ArrayList<>();

        String sql = "SELECT id_produk, nama_produk, satuan, harga_jual, stok "
                + "FROM produk WHERE stok > 0 ORDER BY nama_produk";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                daftar.add(new KeranjangItem(
                        rs.getInt("id_produk"),
                        rs.getString("nama_produk"),
                        rs.getString("satuan"),
                        rs.getBigDecimal("harga_jual"),
                        rs.getBigDecimal("stok"),
                        BigDecimal.ZERO
                ));
            }
        }

        return daftar;
    }

    public List<Penjualan> getRiwayatPenjualan(LocalDate startDate, LocalDate endDate) throws SQLException {
        List<Penjualan> daftar = new ArrayList<>();

        String sql = "SELECT p.id_penjualan, p.no_transaksi, p.tanggal, "
                + "p.id_pengguna, u.nama AS nama_kasir, "
                + "p.id_anggota, a.nama AS nama_anggota, "
                + "p.total, p.uang_bayar, p.kembalian "
                + "FROM penjualan p "
                + "LEFT JOIN pengguna u ON p.id_pengguna = u.id_pengguna "
                + "LEFT JOIN anggota a ON p.id_anggota = a.id_anggota "
                + "WHERE p.tanggal >= ? AND p.tanggal < ? "
                + "ORDER BY p.tanggal DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setTimestamp(1, Timestamp.valueOf(startDate.atStartOfDay()));
            ps.setTimestamp(2, Timestamp.valueOf(endDate.plusDays(1).atStartOfDay()));

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Penjualan penjualan = new Penjualan();

                    penjualan.setIdPenjualan(rs.getInt("id_penjualan"));
                    penjualan.setNoTransaksi(rs.getString("no_transaksi"));
                    penjualan.setTanggal(rs.getTimestamp("tanggal").toLocalDateTime());
                    penjualan.setIdPengguna(rs.getInt("id_pengguna"));
                    penjualan.setNamaKasir(rs.getString("nama_kasir"));

                    int idAnggota = rs.getInt("id_anggota");
                    penjualan.setIdAnggota(rs.wasNull() ? null : idAnggota);

                    penjualan.setNamaAnggota(rs.getString("nama_anggota"));
                    penjualan.setTotal(rs.getBigDecimal("total"));
                    penjualan.setUangBayar(rs.getBigDecimal("uang_bayar"));
                    penjualan.setKembalian(rs.getBigDecimal("kembalian"));

                    daftar.add(penjualan);
                }
            }
        }

        return daftar;
    }

    public List<DetailPenjualan> getDetailByPenjualanId(int idPenjualan) throws SQLException {
        List<DetailPenjualan> daftar = new ArrayList<>();

        String sql = "SELECT dp.id_detail_penjualan, dp.id_penjualan, "
                + "dp.id_produk, pr.nama_produk, pr.satuan, "
                + "dp.qty, dp.harga_jual, dp.subtotal "
                + "FROM detail_penjualan dp "
                + "JOIN produk pr ON dp.id_produk = pr.id_produk "
                + "WHERE dp.id_penjualan = ? "
                + "ORDER BY dp.id_detail_penjualan";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, idPenjualan);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    DetailPenjualan detail = new DetailPenjualan();

                    detail.setIdDetailPenjualan(rs.getInt("id_detail_penjualan"));
                    detail.setIdPenjualan(rs.getInt("id_penjualan"));
                    detail.setIdProduk(rs.getInt("id_produk"));
                    detail.setNamaProduk(rs.getString("nama_produk"));
                    detail.setSatuan(rs.getString("satuan"));
                    detail.setQty(rs.getBigDecimal("qty"));
                    detail.setHargaJual(rs.getBigDecimal("harga_jual"));
                    detail.setSubtotal(rs.getBigDecimal("subtotal"));

                    daftar.add(detail);
                }
            }
        }

        return daftar;
    }
}