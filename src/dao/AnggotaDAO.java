package dao;

import config.DatabaseConnection;
import model.Anggota;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class AnggotaDAO {

    public List<Anggota> getAll() throws SQLException {
        List<Anggota> daftarAnggota = new ArrayList<>();
        String sql = "SELECT * FROM anggota";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {

            while (result.next()) {
                daftarAnggota.add(mapAnggota(result));
            }
        }

        return daftarAnggota;
    }

    public Anggota getById(int idAnggota) throws SQLException {
        String sql = "SELECT * FROM anggota WHERE id_anggota = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, idAnggota);

            try (ResultSet result = statement.executeQuery()) {
                if (result.next()) {
                    return mapAnggota(result);
                }
            }
        }

        return null;
    }

    public Anggota getByNoAnggota(String noAnggota) throws SQLException {
        String sql = "SELECT * FROM anggota WHERE no_anggota = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, noAnggota);

            try (ResultSet result = statement.executeQuery()) {
                if (result.next()) {
                    return mapAnggota(result);
                }
            }
        }

        return null;
    }

    public boolean insert(Anggota anggota) throws SQLException {
        String sql = "INSERT INTO anggota (no_anggota, nama, no_telepon, alamat) VALUES (?, ?, ?, ?)";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            statement.setString(1, anggota.getNoAnggota());
            statement.setString(2, anggota.getNama());
            statement.setString(3, anggota.getNoTelepon());
            statement.setString(4, anggota.getAlamat());

            int hasil = statement.executeUpdate();

            if (hasil > 0) {
                try (ResultSet result = statement.getGeneratedKeys()) {
                    if (result.next()) {
                        anggota.setIdAnggota(result.getInt(1));
                    }
                }
                return true;
            }
        }

        return false;
    }

    public boolean update(Anggota anggota) throws SQLException {
        String sql = "UPDATE anggota SET no_anggota = ?, nama = ?, no_telepon = ?, alamat = ? WHERE id_anggota = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, anggota.getNoAnggota());
            statement.setString(2, anggota.getNama());
            statement.setString(3, anggota.getNoTelepon());
            statement.setString(4, anggota.getAlamat());
            statement.setInt(5, anggota.getIdAnggota());

            return statement.executeUpdate() > 0;
        }
    }

    public boolean delete(int idAnggota) throws SQLException {
        String sql = "DELETE FROM anggota WHERE id_anggota = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, idAnggota);

            return statement.executeUpdate() > 0;
        }
    }

    private Anggota mapAnggota(ResultSet result) throws SQLException {
        return new Anggota(
            result.getInt("id_anggota"),
            result.getString("no_anggota"),
            result.getString("nama"),
            result.getString("no_telepon"),
            result.getString("alamat")
        );
    }
}