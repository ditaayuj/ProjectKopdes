package model;

import java.math.BigDecimal;
import java.util.List;

public class TransaksiPenjualan extends Transaksi {
    private Penjualan penjualan;
    private List<DetailPenjualan> details;

    public TransaksiPenjualan(Penjualan penjualan, List<DetailPenjualan> details) {
        this.penjualan = penjualan;
        this.details = details;
    }

    @Override
    public BigDecimal hitungTotal() {
        BigDecimal total = BigDecimal.ZERO;

        if (details != null) {
            for (DetailPenjualan detail : details) {
                BigDecimal subtotal = detail.getHargaJual().multiply(detail.getQty());
                detail.setSubtotal(subtotal);
                total = total.add(subtotal);
            }
        }

        penjualan.setTotal(total);
        return total;
    }

    public BigDecimal hitungKembalian() {
        BigDecimal bayar = penjualan.getUangBayar() != null
                ? penjualan.getUangBayar()
                : BigDecimal.ZERO;

        BigDecimal total = penjualan.getTotal() != null
                ? penjualan.getTotal()
                : hitungTotal();

        BigDecimal kembalian = bayar.subtract(total);
        penjualan.setKembalian(kembalian);
        return kembalian;
    }

    @Override
    public boolean validasi() {
        if (penjualan == null || details == null || details.isEmpty()) {
            return false;
        }

        for (DetailPenjualan detail : details) {
            if (detail == null
                    || detail.getIdProduk() <= 0
                    || detail.getQty() == null
                    || detail.getQty().compareTo(BigDecimal.ZERO) <= 0
                    || detail.getHargaJual() == null
                    || detail.getHargaJual().compareTo(BigDecimal.ZERO) < 0) {
                return false;
            }
        }

        BigDecimal total = hitungTotal();
        BigDecimal bayar = penjualan.getUangBayar();

        if (bayar == null || bayar.compareTo(total) < 0) {
            return false;
        }

        hitungKembalian();
        return true;
    }

    public Penjualan getPenjualan() {
        return penjualan;
    }

    public List<DetailPenjualan> getDetails() {
        return details;
    }
}