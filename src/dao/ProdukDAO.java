package dao;

import config.DatabaseConnection;
import model.Produk;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class ProdukDAO {

    private static final String BASE_SELECT =
        "SELECT p.*, k.nama_kategori " +
        "FROM produk p " +
        "INNER JOIN kategori k ON p.id_kategori = k.id_kategori ";

    public List<Produk> getAll() throws SQLException {
        List<Produk> daftarProduk = new ArrayList<>();
        String sql = BASE_SELECT + "ORDER BY p.nama_produk ASC";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {

            while (result.next()) {
                daftarProduk.add(mapProduk(result));
            }
        }

        return daftarProduk;
    }

    public List<Produk> getAllAktif() throws SQLException {
        List<Produk> daftarProduk = new ArrayList<>();
        String sql = BASE_SELECT + "WHERE p.status_aktif = 1 ORDER BY p.nama_produk ASC";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {

            while (result.next()) {
                daftarProduk.add(mapProduk(result));
            }
        }

        return daftarProduk;
    }

    public List<Produk> getStokMinimum() throws SQLException {
        List<Produk> daftarProduk = new ArrayList<>();
        String sql = BASE_SELECT +
            "WHERE p.status_aktif = 1 AND p.stok <= p.stok_minimum " +
            "ORDER BY (p.stok - p.stok_minimum) ASC, p.nama_produk ASC";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {

            while (result.next()) {
                daftarProduk.add(mapProduk(result));
            }
        }

        return daftarProduk;
    }

    public List<Produk> search(String keyword) throws SQLException {
        List<Produk> daftarProduk = new ArrayList<>();
        String sql = BASE_SELECT +
            "WHERE p.nama_produk LIKE ? OR k.nama_kategori LIKE ? " +
            "ORDER BY p.nama_produk ASC";
        String pola;
        if (keyword != null) {
            pola = "%" + keyword.trim() + "%";
        } else {
            pola = "%%";
        }

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, pola);
            statement.setString(2, pola);

            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    daftarProduk.add(mapProduk(result));
                }
            }
        }

        return daftarProduk;
    }

    public Produk getById(int idProduk) throws SQLException {
        try (Connection connection = DatabaseConnection.getConnection()) {
            return getById(connection, idProduk);
        }
    }

    // Overload menerima Connection agar dapat digunakan Anggota C dalam transaksi JDBC yang sama.
    public Produk getById(Connection connection, int idProduk) throws SQLException {
        String sql = BASE_SELECT + "WHERE p.id_produk = ?";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, idProduk);

            try (ResultSet result = statement.executeQuery()) {
                if (result.next()) {
                    return mapProduk(result);
                }
            }
        }

        return null;
    }

    public boolean insert(Produk produk) throws SQLException {
        String sql = "INSERT INTO produk " +
            "(id_kategori, nama_produk, satuan, harga_beli, harga_jual, stok, stok_minimum, status_aktif) " +
            "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            statement.setInt(1, produk.getIdKategori());
            statement.setString(2, produk.getNamaProduk());
            statement.setString(3, produk.getSatuan());
            statement.setBigDecimal(4, produk.getHargaBeli());
            statement.setBigDecimal(5, produk.getHargaJual());
            statement.setBigDecimal(6, produk.getStok());
            statement.setBigDecimal(7, produk.getStokMinimum());
            statement.setBoolean(8, produk.isStatusAktif());

            int hasil = statement.executeUpdate();

            if (hasil > 0) {
                try (ResultSet result = statement.getGeneratedKeys()) {
                    if (result.next()) {
                        produk.setIdProduk(result.getInt(1));
                    }
                }
                return true;
            }
        }

        return false;
    }

    public boolean update(Produk produk) throws SQLException {
        String sql = "UPDATE produk SET " +
            "id_kategori = ?, nama_produk = ?, satuan = ?, harga_beli = ?, " +
            "harga_jual = ?, stok = ?, stok_minimum = ?, status_aktif = ? " +
            "WHERE id_produk = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, produk.getIdKategori());
            statement.setString(2, produk.getNamaProduk());
            statement.setString(3, produk.getSatuan());
            statement.setBigDecimal(4, produk.getHargaBeli());
            statement.setBigDecimal(5, produk.getHargaJual());
            statement.setBigDecimal(6, produk.getStok());
            statement.setBigDecimal(7, produk.getStokMinimum());
            statement.setBoolean(8, produk.isStatusAktif());
            statement.setInt(9, produk.getIdProduk());

            return statement.executeUpdate() > 0;
        }
    }

    public boolean setStatusAktif(int idProduk, boolean statusAktif) throws SQLException {
        String sql = "UPDATE produk SET status_aktif = ? WHERE id_produk = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setBoolean(1, statusAktif);
            statement.setInt(2, idProduk);

            return statement.executeUpdate() > 0;
        }
    }

    public boolean delete(int idProduk) throws SQLException {
        String sql = "DELETE FROM produk WHERE id_produk = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, idProduk);

            return statement.executeUpdate() > 0;
        }
    }

    // Memeriksa stok produk saat ini (koneksi terpisah).
    public BigDecimal getStok(int idProduk) throws SQLException {
        String sql = "SELECT stok FROM produk WHERE id_produk = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, idProduk);

            try (ResultSet result = statement.executeQuery()) {
                if (result.next()) {
                    return result.getBigDecimal("stok");
                }
            }
        }

        return null;
    }

    // Memeriksa stok produk dalam transaksi JDBC dengan row lock (FOR UPDATE).
    public BigDecimal getStok(Connection connection, int idProduk) throws SQLException {
        String sql = "SELECT stok FROM produk WHERE id_produk = ? FOR UPDATE";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, idProduk);

            try (ResultSet result = statement.executeQuery()) {
                if (result.next()) {
                    return result.getBigDecimal("stok");
                }
            }
        }

        return null;
    }

    // Menambah stok produk (koneksi terpisah).
    public boolean tambahStok(int idProduk, BigDecimal qty) throws SQLException {
        try (Connection connection = DatabaseConnection.getConnection()) {
            return tambahStok(connection, idProduk, qty);
        }
    }

    // Menambah stok produk dalam transaksi JDBC yang sama (dipakai PenerimaanBarangDAO).
    public boolean tambahStok(Connection connection, int idProduk, BigDecimal qty) throws SQLException {
        if (qty == null || qty.compareTo(BigDecimal.ZERO) <= 0) {
            tampilkanPeringatan("Jumlah penambahan stok harus lebih dari 0.");
            return false;
        }

        String sql = "UPDATE produk SET stok = stok + ? WHERE id_produk = ?";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setBigDecimal(1, qty);
            statement.setInt(2, idProduk);

            return statement.executeUpdate() > 0;
        }
    }

    // Mengurangi stok produk (koneksi terpisah).
    public boolean kurangiStok(int idProduk, BigDecimal qty) throws SQLException {
        try (Connection connection = DatabaseConnection.getConnection()) {
            return kurangiStok(connection, idProduk, qty);
        }
    }

    // Mengurangi stok produk secara atomik dalam transaksi JDBC yang sama (dipakai Anggota C).
    // Mengembalikan false jika produk tidak ditemukan, tidak aktif, atau stok tidak mencukupi.
    public boolean kurangiStok(Connection connection, int idProduk, BigDecimal qty) throws SQLException {
        if (qty == null || qty.compareTo(BigDecimal.ZERO) <= 0) {
            tampilkanPeringatan("Jumlah pengurangan stok harus lebih dari 0.");
            return false;
        }

        String sql = "UPDATE produk SET stok = stok - ? " +
            "WHERE id_produk = ? AND stok >= ? AND status_aktif = 1";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setBigDecimal(1, qty);
            statement.setInt(2, idProduk);
            statement.setBigDecimal(3, qty);

            return statement.executeUpdate() > 0;
        }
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

    private Produk mapProduk(ResultSet result) throws SQLException {
        Produk produk = new Produk(
            result.getInt("id_produk"),
            result.getInt("id_kategori"),
            result.getString("nama_produk"),
            result.getString("satuan"),
            result.getBigDecimal("harga_beli"),
            result.getBigDecimal("harga_jual"),
            result.getBigDecimal("stok"),
            result.getBigDecimal("stok_minimum"),
            result.getBoolean("status_aktif")
        );
        produk.setNamaKategori(result.getString("nama_kategori"));
        return produk;
    }
}
