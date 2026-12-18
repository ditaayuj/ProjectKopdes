package model;

import java.math.BigDecimal;

//Model rincian item pada transaksi penjualan (tabel detail_penjualan).
public class DetailPenjualan {
    private int idDetailPenjualan;
    private int idPenjualan;
    private int idProduk;
    private int qty;
    private BigDecimal hargaJual;
    private BigDecimal subtotal;

    // Field bantu untuk tampilan struk/riwayat
    private String namaProduk;
    private String satuan;

    public DetailPenjualan() {
        this.hargaJual = BigDecimal.ZERO;
        this.subtotal = BigDecimal.ZERO;
    }

    public DetailPenjualan(int idProduk, String namaProduk, String satuan,
                           int qty, BigDecimal hargaJual) {
        this.idProduk = idProduk;
        this.namaProduk = namaProduk;
        this.satuan = satuan;
        this.qty = qty;
        this.hargaJual = hargaJual != null ? hargaJual : BigDecimal.ZERO;
        this.subtotal = this.hargaJual.multiply(BigDecimal.valueOf(qty));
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

    public int getQty() {
        return qty;
    }

    public void setQty(int qty) {
        this.qty = qty;
        hitungSubtotal();
    }

    public BigDecimal getHargaJual() {
        return hargaJual;
    }

    public void setHargaJual(BigDecimal hargaJual) {
        this.hargaJual = hargaJual != null ? hargaJual : BigDecimal.ZERO;
        hitungSubtotal();
    }

    public BigDecimal getSubtotal() {
        return subtotal;
    }

    public void setSubtotal(BigDecimal subtotal) {
        this.subtotal = subtotal != null ? subtotal : BigDecimal.ZERO;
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

    private void hitungSubtotal() {
        if (this.hargaJual != null) {
            this.subtotal = this.hargaJual.multiply(BigDecimal.valueOf(this.qty));
        }
    }
}
