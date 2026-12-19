package dao;

import config.DatabaseConnection;
import model.Kategori;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class KategoriDAO {

    public List<Kategori> getAll() throws SQLException {
        List<Kategori> daftarKategori = new ArrayList<>();
        String sql = "SELECT * FROM kategori ORDER BY nama_kategori ASC";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {

            while (result.next()) {
                daftarKategori.add(mapKategori(result));
            }
        }

        return daftarKategori;
    }

    public Kategori getById(int idKategori) throws SQLException {
        String sql = "SELECT * FROM kategori WHERE id_kategori = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, idKategori);

            try (ResultSet result = statement.executeQuery()) {
                if (result.next()) {
                    return mapKategori(result);
                }
            }
        }

        return null;
    }

    public Kategori getByNama(String namaKategori) throws SQLException {
        String sql = "SELECT * FROM kategori WHERE nama_kategori = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, namaKategori);

            try (ResultSet result = statement.executeQuery()) {
                if (result.next()) {
                    return mapKategori(result);
                }
            }
        }

        return null;
    }

    public boolean insert(Kategori kategori) throws SQLException {
        String sql = "INSERT INTO kategori (nama_kategori, deskripsi) VALUES (?, ?)";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            statement.setString(1, kategori.getNamaKategori());
            statement.setString(2, kategori.getDeskripsi());

            int hasil = statement.executeUpdate();

            if (hasil > 0) {
                try (ResultSet result = statement.getGeneratedKeys()) {
                    if (result.next()) {
                        kategori.setIdKategori(result.getInt(1));
                    }
                }
                return true;
            }
        }

        return false;
    }

    public boolean update(Kategori kategori) throws SQLException {
        String sql = "UPDATE kategori SET nama_kategori = ?, deskripsi = ? WHERE id_kategori = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, kategori.getNamaKategori());
            statement.setString(2, kategori.getDeskripsi());
            statement.setInt(3, kategori.getIdKategori());

            return statement.executeUpdate() > 0;
        }
    }

    public boolean delete(int idKategori) throws SQLException {
        String sql = "DELETE FROM kategori WHERE id_kategori = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, idKategori);

            return statement.executeUpdate() > 0;
        }
    }

    private Kategori mapKategori(ResultSet result) throws SQLException {
        return new Kategori(
            result.getInt("id_kategori"),
            result.getString("nama_kategori"),
            result.getString("deskripsi")
        );
    }
}
