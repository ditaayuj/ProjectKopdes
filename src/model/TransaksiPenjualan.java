package model;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class TransaksiPenjualan extends Transaksi {
    private Penjualan penjualan;
    private List<DetailPenjualan> details;

    public TransaksiPenjualan(Penjualan penjualan, List<DetailPenjualan> details) {
        this.penjualan = penjualan;
        this.details = details != null ? details : new ArrayList<>();
    }

    public Penjualan getPenjualan() {
        return penjualan;
    }

    public void setPenjualan(Penjualan penjualan) {
        this.penjualan = penjualan;
    }

    public List<DetailPenjualan> getDetails() {
        return details;
    }

    public void setDetails(List<DetailPenjualan> details) {
        this.details = details != null ? details : new ArrayList<>();
    }

    @Override
    public BigDecimal hitungTotal() {
        BigDecimal total = BigDecimal.ZERO;
        for (DetailPenjualan item : details) {
            if (item.getSubtotal() != null) {
                total = total.add(item.getSubtotal());
            }
        }
        if (penjualan != null) {
            penjualan.setTotal(total);
        }
        return total;
    }

    public BigDecimal hitungKembalian() {
        if (penjualan == null) {
            return BigDecimal.ZERO;
        }
        BigDecimal total = hitungTotal();
        BigDecimal bayar = penjualan.getUangBayar() != null ? penjualan.getUangBayar() : BigDecimal.ZERO;
        BigDecimal kembalian = bayar.subtract(total);
        penjualan.setKembalian(kembalian);
        return kembalian;
    }

    @Override
    public boolean validasi() {
        if (penjualan == null || details == null || details.isEmpty()) {
            return false;
        }
        for (DetailPenjualan item : details) {
            if (item.getQty() <= 0 || item.getHargaJual() == null
                    || item.getHargaJual().compareTo(BigDecimal.ZERO) < 0) {
                return false;
            }
        }
        BigDecimal total = hitungTotal();
        if (total.compareTo(BigDecimal.ZERO) <= 0) {
            return false;
        }
        BigDecimal bayar = penjualan.getUangBayar();
        return bayar != null && bayar.compareTo(total) >= 0;
    }
}
