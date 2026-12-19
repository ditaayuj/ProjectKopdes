package model;

import java.math.BigDecimal;

// Model data produk dan persediaan (tabel produk).
public class Produk {
    private int idProduk;
    private int idKategori;
    private String namaProduk;
    private String satuan;
    private BigDecimal hargaBeli;
    private BigDecimal hargaJual;
    private BigDecimal stok;
    private BigDecimal stokMinimum;
    private boolean statusAktif;

    // Field bantu untuk tampilan tabel/form (hasil JOIN)
    private String namaKategori;

    public Produk() {
        this.hargaBeli = BigDecimal.ZERO;
        this.hargaJual = BigDecimal.ZERO;
        this.stok = BigDecimal.ZERO;
        this.stokMinimum = BigDecimal.ZERO;
        this.statusAktif = true;
    }

    public Produk(int idProduk, int idKategori, String namaProduk, String satuan,
                  BigDecimal hargaBeli, BigDecimal hargaJual, BigDecimal stok,
                  BigDecimal stokMinimum, boolean statusAktif) {
        this.idProduk = idProduk;
        this.idKategori = idKategori;
        this.namaProduk = namaProduk;
        this.satuan = satuan;
        if (hargaBeli != null) {
            this.hargaBeli = hargaBeli;
        } else {
            this.hargaBeli = BigDecimal.ZERO;
        }
        if (hargaJual != null) {
            this.hargaJual = hargaJual;
        } else {
            this.hargaJual = BigDecimal.ZERO;
        }
        if (stok != null) {
            this.stok = stok;
        } else {
            this.stok = BigDecimal.ZERO;
        }
        if (stokMinimum != null) {
            this.stokMinimum = stokMinimum;
        } else {
            this.stokMinimum = BigDecimal.ZERO;
        }
        this.statusAktif = statusAktif;
    }

    public int getIdProduk() {
        return idProduk;
    }

    public void setIdProduk(int idProduk) {
        this.idProduk = idProduk;
    }

    public int getIdKategori() {
        return idKategori;
    }

    public void setIdKategori(int idKategori) {
        this.idKategori = idKategori;
    }

    public String getNamaProduk() {
        return namaProduk;
    }

    public void setNamaProduk(String namaProduk) {
        this.namaProduk = namaProduk;
    }

    public String getSatuan() {
        return satuan;
    }

    public void setSatuan(String satuan) {
        this.satuan = satuan;
    }

    public BigDecimal getHargaBeli() {
        return hargaBeli;
    }

    public void setHargaBeli(BigDecimal hargaBeli) {
        if (hargaBeli != null) {
            this.hargaBeli = hargaBeli;
        } else {
            this.hargaBeli = BigDecimal.ZERO;
        }
    }

    public BigDecimal getHargaJual() {
        return hargaJual;
    }

    public void setHargaJual(BigDecimal hargaJual) {
        if (hargaJual != null) {
            this.hargaJual = hargaJual;
        } else {
            this.hargaJual = BigDecimal.ZERO;
        }
    }

    public BigDecimal getStok() {
        return stok;
    }

    public void setStok(BigDecimal stok) {
        if (stok != null) {
            this.stok = stok;
        } else {
            this.stok = BigDecimal.ZERO;
        }
    }

    public BigDecimal getStokMinimum() {
        return stokMinimum;
    }

    public void setStokMinimum(BigDecimal stokMinimum) {
        if (stokMinimum != null) {
            this.stokMinimum = stokMinimum;
        } else {
            this.stokMinimum = BigDecimal.ZERO;
        }
    }

    public boolean isStatusAktif() {
        return statusAktif;
    }

    public void setStatusAktif(boolean statusAktif) {
        this.statusAktif = statusAktif;
    }

    public String getNamaKategori() {
        return namaKategori;
    }

    public void setNamaKategori(String namaKategori) {
        this.namaKategori = namaKategori;
    }

    public boolean isStokMinimum() {
        return stok.compareTo(stokMinimum) <= 0;
    }

    @Override
    public String toString() {
        if (namaProduk == null) {
            return "";
        }
        if (satuan != null && !satuan.isEmpty()) {
            return namaProduk + " (" + satuan + ")";
        }
        return namaProduk;
    }
}
