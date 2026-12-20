package model;

// Model data pemasok barang (tabel pemasok).
public class Pemasok {
    private int idPemasok;
    private String namaPemasok;
    private String alamat;
    private String noTelepon;

    public Pemasok() {}

    public Pemasok(int idPemasok, String namaPemasok, String alamat, String noTelepon) {
        this.idPemasok = idPemasok;
        this.namaPemasok = namaPemasok;
        this.alamat = alamat;
        this.noTelepon = noTelepon;
    }

    public int getIdPemasok() {
        return idPemasok;
    }

    public void setIdPemasok(int idPemasok) {
        this.idPemasok = idPemasok;
    }

    public String getNamaPemasok() {
        return namaPemasok;
    }

    public void setNamaPemasok(String namaPemasok) {
        this.namaPemasok = namaPemasok;
    }

    public String getAlamat() {
        return alamat;
    }

    public void setAlamat(String alamat) {
        this.alamat = alamat;
    }

    public String getNoTelepon() {
        return noTelepon;
    }

    public void setNoTelepon(String noTelepon) {
        this.noTelepon = noTelepon;
    }

    @Override
    public String toString() {
        if (namaPemasok != null) {
            return namaPemasok;
        }
        return "";
    }
}
