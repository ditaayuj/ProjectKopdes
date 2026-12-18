package model;

public class PetugasGudang extends Pengguna {
    public PetugasGudang() {
        super();
        setRole("Petugas Gudang");
    }

    public PetugasGudang (int idPengguna, String nama, String username, String password){
        super(idPengguna, nama, username, password, "Petugas Gudang");
    }
}
