package dao;

import config.DatabaseConnection;
import model.Pemasok;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class PemasokDAO {

    public List<Pemasok> getAll() throws SQLException {
        List<Pemasok> daftarPemasok = new ArrayList<>();
        String sql = "SELECT * FROM pemasok ORDER BY nama_pemasok ASC";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {

            while (result.next()) {
                daftarPemasok.add(mapPemasok(result));
            }
        }

        return daftarPemasok;
    }

    public Pemasok getById(int idPemasok) throws SQLException {
        String sql = "SELECT * FROM pemasok WHERE id_pemasok = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, idPemasok);

            try (ResultSet result = statement.executeQuery()) {
                if (result.next()) {
                    return mapPemasok(result);
                }
            }
        }

        return null;
    }

    public Pemasok getByNama(String namaPemasok) throws SQLException {
        String sql = "SELECT * FROM pemasok WHERE nama_pemasok = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, namaPemasok);

            try (ResultSet result = statement.executeQuery()) {
                if (result.next()) {
                    return mapPemasok(result);
                }
            }
        }

        return null;
    }

    public boolean insert(Pemasok pemasok) throws SQLException {
        String sql = "INSERT INTO pemasok (nama_pemasok, alamat, no_telepon) VALUES (?, ?, ?)";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            statement.setString(1, pemasok.getNamaPemasok());
            statement.setString(2, pemasok.getAlamat());
            statement.setString(3, pemasok.getNoTelepon());

            int hasil = statement.executeUpdate();

            if (hasil > 0) {
                try (ResultSet result = statement.getGeneratedKeys()) {
                    if (result.next()) {
                        pemasok.setIdPemasok(result.getInt(1));
                    }
                }
                return true;
            }
        }

        return false;
    }

    public boolean update(Pemasok pemasok) throws SQLException {
        String sql = "UPDATE pemasok SET nama_pemasok = ?, alamat = ?, no_telepon = ? WHERE id_pemasok = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, pemasok.getNamaPemasok());
            statement.setString(2, pemasok.getAlamat());
            statement.setString(3, pemasok.getNoTelepon());
            statement.setInt(4, pemasok.getIdPemasok());

            return statement.executeUpdate() > 0;
        }
    }

    public boolean delete(int idPemasok) throws SQLException {
        String sql = "DELETE FROM pemasok WHERE id_pemasok = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, idPemasok);

            return statement.executeUpdate() > 0;
        }
    }

    private Pemasok mapPemasok(ResultSet result) throws SQLException {
        return new Pemasok(
            result.getInt("id_pemasok"),
            result.getString("nama_pemasok"),
            result.getString("alamat"),
            result.getString("no_telepon")
        );
    }
}
