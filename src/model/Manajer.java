package model;

public class Manajer extends Pengguna {
    public Manajer() {
        super();
        setRole("Manajer");
    }

    public Manajer (int idPengguna, String nama, String username, String password){
        super(idPengguna, nama, username, password, "Manajer");
    }
}