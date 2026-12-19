package service;

import dao.AnggotaDAO;
import model.Anggota;
import java.sql.SQLException;
import java.util.List;

public class AnggotaService {

    private final AnggotaDAO anggotaDAO = new AnggotaDAO();

    public List<Anggota> getAll() throws SQLException {
        return anggotaDAO.getAll();
    }

    public Anggota getById(int idAnggota) throws SQLException {
        if (idAnggota <= 0) {
            throw new IllegalArgumentException("ID anggota tidak valid.");
        }

        return anggotaDAO.getById(idAnggota);
    }

    public Anggota getByNoAnggota(String noAnggota) throws SQLException {
        if (noAnggota == null || noAnggota.isBlank()) {
            throw new IllegalArgumentException("Nomor anggota harus diisi.");
        }

        return anggotaDAO.getByNoAnggota(noAnggota.trim());
    }

    public boolean tambahAnggota(Anggota anggota) throws SQLException {
        validasiData(anggota);
        return anggotaDAO.insert(anggota);
    }

    public boolean ubahAnggota(Anggota anggota) throws SQLException {
        validasiData(anggota);

        if (anggota.getIdAnggota() <= 0) {
            throw new IllegalArgumentException("ID anggota tidak valid.");
        }

        return anggotaDAO.update(anggota);
    }

    public boolean hapusAnggota(int idAnggota) throws SQLException {
        if (idAnggota <= 0) {
            throw new IllegalArgumentException("ID anggota tidak valid.");
        }

        return anggotaDAO.delete(idAnggota);
    }

    private void validasiData(Anggota anggota) {
        if (anggota == null) {
            throw new IllegalArgumentException("Data anggota tidak boleh kosong.");
        }

        if (anggota.getNoAnggota() == null || anggota.getNoAnggota().isBlank()) {
            throw new IllegalArgumentException("Nomor anggota harus diisi.");
        }

        if (anggota.getNama() == null || anggota.getNama().isBlank()) {
            throw new IllegalArgumentException("Nama anggota harus diisi.");
        }

        if (anggota.getNoAnggota().trim().length() > 30 ||
            anggota.getNama().trim().length() > 100) {
            throw new IllegalArgumentException("Data anggota melebihi batas karakter.");
        }

        if (anggota.getNoTelepon() != null && anggota.getNoTelepon().length() > 20) {
            throw new IllegalArgumentException("Nomor telepon terlalu panjang.");
        }

        if (anggota.getAlamat() != null && anggota.getAlamat().length() > 255) {
            throw new IllegalArgumentException("Alamat terlalu panjang.");
        }

        anggota.setNoAnggota(anggota.getNoAnggota().trim());
        anggota.setNama(anggota.getNama().trim());
    }
}