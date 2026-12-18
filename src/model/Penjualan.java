package model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

//Model header transaksi penjualan (tabel penjualan).
public class Penjualan {
    private int idPenjualan;
    private String noTransaksi;
    private LocalDateTime tanggal;
    private int idPengguna;
    private Integer idAnggota; // Nullable untuk pelanggan umum
    private BigDecimal total;
    private BigDecimal uangBayar;
    private BigDecimal kembalian;

    // Field bantu untuk tampilan riwayat/struk (hasil JOIN)
    private String namaKasir;
    private String namaAnggota;

    public Penjualan() {
        this.total = BigDecimal.ZERO;
        this.uangBayar = BigDecimal.ZERO;
        this.kembalian = BigDecimal.ZERO;
    }

    public Penjualan(int idPenjualan, String noTransaksi, LocalDateTime tanggal,
                     int idPengguna, Integer idAnggota, BigDecimal total,
                     BigDecimal uangBayar, BigDecimal kembalian) {
        this.idPenjualan = idPenjualan;
        this.noTransaksi = noTransaksi;
        this.tanggal = tanggal;
        this.idPengguna = idPengguna;
        this.idAnggota = idAnggota;
        this.total = total != null ? total : BigDecimal.ZERO;
        this.uangBayar = uangBayar != null ? uangBayar : BigDecimal.ZERO;
        this.kembalian = kembalian != null ? kembalian : BigDecimal.ZERO;
    }

    public int getIdPenjualan() {
        return idPenjualan;
    }

    public void setIdPenjualan(int idPenjualan) {
        this.idPenjualan = idPenjualan;
    }

    public String getNoTransaksi() {
        return noTransaksi;
    }

    public void setNoTransaksi(String noTransaksi) {
        this.noTransaksi = noTransaksi;
    }

    public LocalDateTime getTanggal() {
        return tanggal;
    }

    public void setTanggal(LocalDateTime tanggal) {
        this.tanggal = tanggal;
    }

    public int getIdPengguna() {
        return idPengguna;
    }

    public void setIdPengguna(int idPengguna) {
        this.idPengguna = idPengguna;
    }

    public Integer getIdAnggota() {
        return idAnggota;
    }

    public void setIdAnggota(Integer idAnggota) {
        this.idAnggota = idAnggota;
    }

    public BigDecimal getTotal() {
        return total;
    }

    public void setTotal(BigDecimal total) {
        this.total = total != null ? total : BigDecimal.ZERO;
    }

    public BigDecimal getUangBayar() {
        return uangBayar;
    }

    public void setUangBayar(BigDecimal uangBayar) {
        this.uangBayar = uangBayar != null ? uangBayar : BigDecimal.ZERO;
    }

    public BigDecimal getKembalian() {
        return kembalian;
    }

    public void setKembalian(BigDecimal kembalian) {
        this.kembalian = kembalian != null ? kembalian : BigDecimal.ZERO;
    }

    public String getNamaKasir() {
        return namaKasir;
    }

    public void setNamaKasir(String namaKasir) {
        this.namaKasir = namaKasir;
    }

    public String getNamaAnggota() {
        return namaAnggota;
    }

    public void setNamaAnggota(String namaAnggota) {
        this.namaAnggota = namaAnggota;
    }
}
