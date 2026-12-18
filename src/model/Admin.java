package model;

public class Admin extends Pengguna{
    public Admin() {
        super();
        setRole("Admin");
    }

    public Admin (int idPengguna, String nama, String username, String password){
        super(idPengguna, nama, username, password, password);
    }
}
