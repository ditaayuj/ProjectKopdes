package model;

import java.math.BigDecimal;

// Menyimpan produk dan kuantitas sementara di keranjang belanja kasir.
public class KeranjangItem {
    private int idProduk;
    private String namaProduk;
    private String satuan;
    private BigDecimal hargaJual;
    private int stokTersedia;
    private int qty;

    public KeranjangItem(int idProduk, String namaProduk, String satuan,
                         BigDecimal hargaJual, int stokTersedia, int qty) {
        this.idProduk = idProduk;
        this.namaProduk = namaProduk;
        this.satuan = satuan;
        this.hargaJual = hargaJual != null ? hargaJual : BigDecimal.ZERO;
        this.stokTersedia = stokTersedia;
        this.qty = qty;
    }

    public int getIdProduk() {
        return idProduk;
    }

    public String getNamaProduk() {
        return namaProduk;
    }

    public String getSatuan() {
        return satuan;
    }

    public BigDecimal getHargaJual() {
        return hargaJual;
    }

    public int getStokTersedia() {
        return stokTersedia;
    }

    public void setStokTersedia(int stokTersedia) {
        this.stokTersedia = stokTersedia;
    }

    public int getQty() {
        return qty;
    }

    public void setQty(int qty) {
        this.qty = qty;
    }

    public BigDecimal getSubtotal() {
        return hargaJual.multiply(BigDecimal.valueOf(qty));
    }
}
