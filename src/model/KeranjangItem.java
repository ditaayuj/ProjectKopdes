package model;

import java.math.BigDecimal;

public class KeranjangItem {
    private int idProduk;
    private String namaProduk;
    private String satuan;
    private BigDecimal hargaJual;
    private BigDecimal stokTersedia;
    private BigDecimal qty;

    public KeranjangItem() {
    }

    public KeranjangItem(int idProduk, String namaProduk, String satuan,
                         BigDecimal hargaJual, BigDecimal stokTersedia, BigDecimal qty) {
        this.idProduk = idProduk;
        this.namaProduk = namaProduk;
        this.satuan = satuan;
        this.hargaJual = hargaJual;
        this.stokTersedia = stokTersedia;
        this.qty = qty;
    }

    public int getIdProduk() {
        return idProduk;
    }

    public void setIdProduk(int idProduk) {
        this.idProduk = idProduk;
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

    public BigDecimal getHargaJual() {
        return hargaJual;
    }

    public void setHargaJual(BigDecimal hargaJual) {
        this.hargaJual = hargaJual;
    }

    public BigDecimal getStokTersedia() {
        return stokTersedia;
    }

    public void setStokTersedia(BigDecimal stokTersedia) {
        this.stokTersedia = stokTersedia;
    }

    public BigDecimal getQty() {
        return qty;
    }

    public void setQty(BigDecimal qty) {
        this.qty = qty;
    }

    public BigDecimal getSubtotal() {
        return hargaJual.multiply(qty);
    }
}