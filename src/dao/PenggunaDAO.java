package dao;

import config.DatabaseConnection;
import model.Pengguna;
import model.Admin;
import model.Kasir;
import model.PetugasGudang;
import model.Manajer;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class PenggunaDAO {

    public List<Pengguna> getAll() throws SQLException {
        List<Pengguna> daftarPengguna = new ArrayList<>();
        String sql = "SELECT * FROM pengguna";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {

            while (result.next()) {
                daftarPengguna.add(mapPengguna(result));
            }
        }

        return daftarPengguna;
    }

    public Pengguna getById(int idPengguna) throws SQLException {
        String sql = "SELECT * FROM pengguna WHERE id_pengguna = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, idPengguna);

            try (ResultSet result = statement.executeQuery()) {
                if (result.next()) {
                    return mapPengguna(result);
                }
            }
        }

        return null;
    }

    public Pengguna getByUsername(String username) throws SQLException {
        String sql = "SELECT * FROM pengguna WHERE username = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, username);

            try (ResultSet result = statement.executeQuery()) {
                if (result.next()) {
                    return mapPengguna(result);
                }
            }
        }

        return null;
    }

    public boolean insert(Pengguna pengguna) throws SQLException {
        String sql = "INSERT INTO pengguna (username, password, nama, role) VALUES (?, ?, ?, ?)";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            statement.setString(1, pengguna.getUsername());
            statement.setString(2, pengguna.getPassword());
            statement.setString(3, pengguna.getNama());
            statement.setString(4, pengguna.getRole());

            int hasil = statement.executeUpdate();

            if (hasil > 0) {
                try (ResultSet result = statement.getGeneratedKeys()) {
                    if (result.next()) {
                        pengguna.setIdPengguna(result.getInt(1));
                    }
                }
                return true;
            }
        }

        return false;
    }

    public boolean update(Pengguna pengguna) throws SQLException {
        String sql = "UPDATE pengguna SET username = ?, nama = ?, role = ? WHERE id_pengguna = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, pengguna.getUsername());
            statement.setString(2, pengguna.getNama());
            statement.setString(3, pengguna.getRole());
            statement.setInt(4, pengguna.getIdPengguna());

            return statement.executeUpdate() > 0;
        }
    }

    public boolean updatePassword(int idPengguna, String passwordHash) throws SQLException {
        String sql = "UPDATE pengguna SET password = ? WHERE id_pengguna = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, passwordHash);
            statement.setInt(2, idPengguna);

            return statement.executeUpdate() > 0;
        }
    }

    public boolean delete(int idPengguna) throws SQLException {
        String sql = "DELETE FROM pengguna WHERE id_pengguna = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, idPengguna);

            return statement.executeUpdate() > 0;
        }
    }

    private Pengguna mapPengguna(ResultSet result) throws SQLException {
        int id = result.getInt("id_pengguna");
        String nama = result.getString("nama");
        String username = result.getString("username");
        String password = result.getString("password");
        String role = result.getString("role");

        switch (role) {
            case "Admin":
                return new Admin(id, nama, username, password);
            case "Kasir":
                return new Kasir(id, nama, username, password);
            case "Petugas Gudang":
                return new PetugasGudang(id, nama, username, password);
            case "Manajer":
                return new Manajer(id, nama, username, password);
            default:
                return new Pengguna(id, nama, username, password, role);
        }
    }
}