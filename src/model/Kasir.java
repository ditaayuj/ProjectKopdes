package model;

public class Kasir extends Pengguna {
    public Kasir() {
        super();
        setRole("Kasir");
    }

    public Kasir (int idPengguna, String nama, String username, String password){
        super(idPengguna, nama, username, password, "Kasir");
    }
}
