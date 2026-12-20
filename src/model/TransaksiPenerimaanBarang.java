package model;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

// Menangani perhitungan dan validasi transaksi penerimaan barang dengan mewarisi Transaksi.
public class TransaksiPenerimaanBarang extends Transaksi {
    private PenerimaanBarang header;
    private List<DetailPenerimaan> details;

    public TransaksiPenerimaanBarang() {
        this.header = new PenerimaanBarang();
        this.details = new ArrayList<>();
    }

    public TransaksiPenerimaanBarang(PenerimaanBarang header, List<DetailPenerimaan> details) {
        if (header != null) {
            this.header = header;
        } else {
            this.header = new PenerimaanBarang();
        }
        if (details != null) {
            this.details = new ArrayList<>(details);
        } else {
            this.details = new ArrayList<>();
        }
    }

    public PenerimaanBarang getHeader() {
        return header;
    }

    public void setHeader(PenerimaanBarang header) {
        if (header != null) {
            this.header = header;
        } else {
            this.header = new PenerimaanBarang();
        }
    }

    public List<DetailPenerimaan> getDetails() {
        return details;
    }

    public void setDetails(List<DetailPenerimaan> details) {
        if (details != null) {
            this.details = new ArrayList<>(details);
        } else {
            this.details = new ArrayList<>();
        }
    }

    public void tambahDetail(DetailPenerimaan detail) {
        if (detail != null) {
            detail.hitungSubtotal();
            this.details.add(detail);
        }
    }

    public void hapusDetail(int index) {
        if (index >= 0 && index < this.details.size()) {
            this.details.remove(index);
        }
    }

    @Override
    public BigDecimal hitungTotal() {
        BigDecimal total = BigDecimal.ZERO;
        for (DetailPenerimaan detail : details) {
            if (detail != null) {
                detail.hitungSubtotal();
                total = total.add(detail.getSubtotal());
            }
        }
        if (header != null) {
            header.setTotal(total);
        }
        return total;
    }

    @Override
    public boolean validasi() {
        if (header == null) {
            return false;
        }
        if (header.getNoPenerimaan() == null || header.getNoPenerimaan().trim().isEmpty()) {
            return false;
        }
        if (header.getIdPemasok() <= 0 || header.getIdPengguna() <= 0) {
            return false;
        }
        if (details == null || details.isEmpty()) {
            return false;
        }
        for (DetailPenerimaan detail : details) {
            if (detail == null) {
                return false;
            }
            if (detail.getIdProduk() <= 0) {
                return false;
            }
            if (detail.getQty() == null || detail.getQty().compareTo(BigDecimal.ZERO) <= 0) {
                return false;
            }
            if (detail.getHargaBeli() == null || detail.getHargaBeli().compareTo(BigDecimal.ZERO) < 0) {
                return false;
            }
        }
        return true;
    }
}
