package model;

import java.math.BigDecimal;

// Model rincian item pada transaksi penerimaan barang (tabel detail_penerimaan).
public class DetailPenerimaan {
    private int idDetailPenerimaan;
    private int idPenerimaan;
    private int idProduk;
    private BigDecimal qty;
    private BigDecimal hargaBeli;
    private BigDecimal subtotal;

    // Field bantu untuk tampilan tabel/riwayat (hasil JOIN)
    private String namaProduk;
    private String satuan;

    public DetailPenerimaan() {
        this.qty = BigDecimal.ZERO;
        this.hargaBeli = BigDecimal.ZERO;
        this.subtotal = BigDecimal.ZERO;
    }

    public DetailPenerimaan(int idProduk, String namaProduk, String satuan,
                            BigDecimal qty, BigDecimal hargaBeli) {
        this.idProduk = idProduk;
        this.namaProduk = namaProduk;
        this.satuan = satuan;
        if (qty != null) {
            this.qty = qty;
        } else {
            this.qty = BigDecimal.ZERO;
        }
        if (hargaBeli != null) {
            this.hargaBeli = hargaBeli;
        } else {
            this.hargaBeli = BigDecimal.ZERO;
        }
        hitungSubtotal();
    }

    public int getIdDetailPenerimaan() {
        return idDetailPenerimaan;
    }

    public void setIdDetailPenerimaan(int idDetailPenerimaan) {
        this.idDetailPenerimaan = idDetailPenerimaan;
    }

    public int getIdPenerimaan() {
        return idPenerimaan;
    }

    public void setIdPenerimaan(int idPenerimaan) {
        this.idPenerimaan = idPenerimaan;
    }

    public int getIdProduk() {
        return idProduk;
    }

    public void setIdProduk(int idProduk) {
        this.idProduk = idProduk;
    }

    public BigDecimal getQty() {
        return qty;
    }

    public void setQty(BigDecimal qty) {
        if (qty != null) {
            this.qty = qty;
        } else {
            this.qty = BigDecimal.ZERO;
        }
        hitungSubtotal();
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
        hitungSubtotal();
    }

    public BigDecimal getSubtotal() {
        return subtotal;
    }

    public void setSubtotal(BigDecimal subtotal) {
        if (subtotal != null) {
            this.subtotal = subtotal;
        } else {
            this.subtotal = BigDecimal.ZERO;
        }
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

    public final void hitungSubtotal() {
        this.subtotal = this.hargaBeli.multiply(this.qty);
    }
}
