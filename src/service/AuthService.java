package service;

import dao.PenggunaDAO;
import model.Pengguna;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.sql.SQLException;

public class AuthService {

    private final PenggunaDAO penggunaDAO = new PenggunaDAO();

    private static final int ITERATIONS = 120000;
    private static final int KEY_LENGTH = 256;
    private static final int SALT_LENGTH = 16;

    public Pengguna login(String username, String password) throws SQLException {
        if (username == null || username.isBlank() || password == null || password.isEmpty()) {
            return null;
        }

        Pengguna pengguna = penggunaDAO.getByUsername(username.trim());

        if (pengguna == null) {
            return null;
        }

        String passwordTersimpan = pengguna.getPassword();

        if (!verifyPassword(password, passwordTersimpan)) {
            return null;
        }

        if (!passwordTersimpan.startsWith("pbkdf2$")) {
            String passwordHash = hashPassword(password);

            if (!penggunaDAO.updatePassword(pengguna.getIdPengguna(), passwordHash)) {
                throw new SQLException("Gagal memperbarui password.");
            }

            pengguna.setPassword(passwordHash);
        }

        return pengguna;
    }

    public String hashPassword(String password) {
        if (password == null || password.isEmpty()) {
            throw new IllegalArgumentException("Password tidak boleh kosong.");
        }

        byte[] salt = new byte[SALT_LENGTH];
        new SecureRandom().nextBytes(salt);

        byte[] hash = generateHash(password, salt, ITERATIONS);

        return "pbkdf2$" + ITERATIONS + "$"
                + Base64.getEncoder().encodeToString(salt) + "$"
                + Base64.getEncoder().encodeToString(hash);
    }

    private boolean verifyPassword(String password, String passwordTersimpan) {
        if (passwordTersimpan == null) {
            return false;
        }

        if (!passwordTersimpan.startsWith("pbkdf2$")) {
            return password.equals(passwordTersimpan);
        }

        try {
            String[] bagian = passwordTersimpan.split("\\$");

            if (bagian.length != 4) {
                return false;
            }

            int iterasi = Integer.parseInt(bagian[1]);
            byte[] salt = Base64.getDecoder().decode(bagian[2]);
            byte[] hashAsli = Base64.getDecoder().decode(bagian[3]);
            byte[] hashInput = generateHash(password, salt, iterasi);

            return MessageDigest.isEqual(hashAsli, hashInput);

        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    private byte[] generateHash(String password, byte[] salt, int iterasi) {
        PBEKeySpec spec = new PBEKeySpec(
                password.toCharArray(),
                salt,
                iterasi,
                KEY_LENGTH
        );

        try {
            SecretKeyFactory factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
            return factory.generateSecret(spec).getEncoded();

        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("Gagal melakukan hashing password.", e);

        } finally {
            spec.clearPassword();
        }
    }
}