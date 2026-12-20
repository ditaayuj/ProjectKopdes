package model;

import java.math.BigDecimal;

public class DetailPenjualan {
    private int idDetailPenjualan;
    private int idPenjualan;
    private int idProduk;
    private String namaProduk;
    private String satuan;
    private BigDecimal qty;
    private BigDecimal hargaJual;
    private BigDecimal subtotal;

    public DetailPenjualan() {
    }

    public DetailPenjualan(int idProduk, String namaProduk, String satuan,
                           BigDecimal qty, BigDecimal hargaJual) {
        this.idProduk = idProduk;
        this.namaProduk = namaProduk;
        this.satuan = satuan;
        this.qty = qty;
        this.hargaJual = hargaJual;
        this.subtotal = hargaJual.multiply(qty);
    }

    public int getIdDetailPenjualan() {
        return idDetailPenjualan;
    }

    public void setIdDetailPenjualan(int idDetailPenjualan) {
        this.idDetailPenjualan = idDetailPenjualan;
    }

    public int getIdPenjualan() {
        return idPenjualan;
    }

    public void setIdPenjualan(int idPenjualan) {
        this.idPenjualan = idPenjualan;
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

    public BigDecimal getQty() {
        return qty;
    }

    public void setQty(BigDecimal qty) {
        this.qty = qty;
    }

    public BigDecimal getHargaJual() {
        return hargaJual;
    }

    public void setHargaJual(BigDecimal hargaJual) {
        this.hargaJual = hargaJual;
    }

    public BigDecimal getSubtotal() {
        if (subtotal == null && qty != null && hargaJual != null) {
            subtotal = hargaJual.multiply(qty);
        }
        return subtotal;
    }

    public void setSubtotal(BigDecimal subtotal) {
        this.subtotal = subtotal;
    }
}