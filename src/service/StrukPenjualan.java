package service;

import interfaces.DapatDicetak;
import model.DetailPenjualan;
import model.Penjualan;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.format.DateTimeFormatter;
import java.util.List;

// Implementasi interface DapatDicetak untuk mencetak struk transaksi penjualan.
public class StrukPenjualan implements DapatDicetak {
    private final Penjualan penjualan;
    private final List<DetailPenjualan> details;

    public StrukPenjualan(Penjualan penjualan, List<DetailPenjualan> details) {
        this.penjualan = penjualan;
        this.details = details;
    }

    @Override
    public String cetak() {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss");

        StringBuilder sb = new StringBuilder();
        sb.append("========================================\n");
        sb.append("       KOPDESMART MERAH PUTIH\n");
        sb.append("     Gerai Sembako Koperasi Desa\n");
        sb.append("========================================\n");
        sb.append("No. Transaksi : ").append(penjualan.getNoTransaksi()).append("\n");
        if (penjualan.getTanggal() != null) {
            sb.append("Tanggal       : ").append(penjualan.getTanggal().format(fmt)).append("\n");
        }
        sb.append("Kasir         : ").append(
                penjualan.getNamaKasir() != null ? penjualan.getNamaKasir() : "-"
        ).append("\n");
        sb.append("Pelanggan     : ").append(
                penjualan.getNamaAnggota() != null ? penjualan.getNamaAnggota() : "Umum"
        ).append("\n");
        sb.append("----------------------------------------\n");

        if (details != null) {
            for (DetailPenjualan item : details) {
                sb.append(item.getNamaProduk()).append("\n");
                sb.append(String.format("  %d x %s = %s\n",
                        item.getQty(),
                        formatRupiah(item.getHargaJual()),
                        formatRupiah(item.getSubtotal())));
            }
        }

        sb.append("----------------------------------------\n");
        sb.append(String.format("Total     : %s\n", formatRupiah(penjualan.getTotal())));
        sb.append(String.format("Bayar     : %s\n", formatRupiah(penjualan.getUangBayar())));
        sb.append(String.format("Kembalian : %s\n", formatRupiah(penjualan.getKembalian())));
        sb.append("========================================\n");
        sb.append("   Terima kasih telah berbelanja!\n");
        sb.append("========================================\n");
        return sb.toString();
    }

    private String formatRupiah(BigDecimal nominal) {
        if (nominal == null) {
            return "Rp 0";
        }
        DecimalFormatSymbols symbols = new DecimalFormatSymbols();
        symbols.setGroupingSeparator('.');
        symbols.setDecimalSeparator(',');
        return "Rp " + new DecimalFormat("#,##0", symbols).format(nominal);
    }
}
