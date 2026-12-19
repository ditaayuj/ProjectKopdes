package model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

// Model header transaksi penerimaan barang (tabel penerimaan_barang).
public class PenerimaanBarang {
    private int idPenerimaan;
    private String noPenerimaan;
    private LocalDateTime tanggal;
    private int idPemasok;
    private int idPengguna;
    private BigDecimal total;

    // Field bantu untuk tampilan riwayat/detail (hasil JOIN)
    private String namaPemasok;
    private String namaPengguna;

    public PenerimaanBarang() {
        this.total = BigDecimal.ZERO;
    }

    public PenerimaanBarang(int idPenerimaan, String noPenerimaan, LocalDateTime tanggal,
                            int idPemasok, int idPengguna, BigDecimal total) {
        this.idPenerimaan = idPenerimaan;
        this.noPenerimaan = noPenerimaan;
        this.tanggal = tanggal;
        this.idPemasok = idPemasok;
        this.idPengguna = idPengguna;
        if (total != null) {
            this.total = total;
        } else {
            this.total = BigDecimal.ZERO;
        }
    }

    public int getIdPenerimaan() {
        return idPenerimaan;
    }

    public void setIdPenerimaan(int idPenerimaan) {
        this.idPenerimaan = idPenerimaan;
    }

    public String getNoPenerimaan() {
        return noPenerimaan;
    }

    public void setNoPenerimaan(String noPenerimaan) {
        this.noPenerimaan = noPenerimaan;
    }

    public LocalDateTime getTanggal() {
        return tanggal;
    }

    public void setTanggal(LocalDateTime tanggal) {
        this.tanggal = tanggal;
    }

    public int getIdPemasok() {
        return idPemasok;
    }

    public void setIdPemasok(int idPemasok) {
        this.idPemasok = idPemasok;
    }

    public int getIdPengguna() {
        return idPengguna;
    }

    public void setIdPengguna(int idPengguna) {
        this.idPengguna = idPengguna;
    }

    public BigDecimal getTotal() {
        return total;
    }

    public void setTotal(BigDecimal total) {
        if (total != null) {
            this.total = total;
        } else {
            this.total = BigDecimal.ZERO;
        }
    }

    public String getNamaPemasok() {
        return namaPemasok;
    }

    public void setNamaPemasok(String namaPemasok) {
        this.namaPemasok = namaPemasok;
    }

    public String getNamaPengguna() {
        return namaPengguna;
    }

    public void setNamaPengguna(String namaPengguna) {
        this.namaPengguna = namaPengguna;
    }
}
