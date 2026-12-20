package service;

import interfaces.DapatDicetak;
import model.Penjualan;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

// Implementasi interface DapatDicetak untuk mencetak laporan penjualan per periode.
public class LaporanPenjualan implements DapatDicetak {
    private final LocalDate startDate;
    private final LocalDate endDate;
    private final List<Penjualan> daftarPenjualan;
    private final BigDecimal totalOmzet;

    public LaporanPenjualan(LocalDate startDate, LocalDate endDate,
                            List<Penjualan> daftarPenjualan, BigDecimal totalOmzet) {
        this.startDate = startDate;
        this.endDate = endDate;
        this.daftarPenjualan = daftarPenjualan;
        this.totalOmzet = totalOmzet != null ? totalOmzet : BigDecimal.ZERO;
    }

    @Override
    public String cetak() {
        DateTimeFormatter dateFmt = DateTimeFormatter.ofPattern("dd-MM-yyyy");
        DateTimeFormatter dtFmt = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm");

        StringBuilder sb = new StringBuilder();
        sb.append("============================================================\n");
        sb.append("          LAPORAN PENJUALAN KOPDESMART MERAH PUTIH\n");
        sb.append("============================================================\n");
        sb.append("Periode : ").append(startDate.format(dateFmt))
          .append(" s/d ").append(endDate.format(dateFmt)).append("\n");
        sb.append("Jumlah Transaksi : ").append(daftarPenjualan != null ? daftarPenjualan.size() : 0).append("\n");
        sb.append("Total Omzet      : ").append(formatRupiah(totalOmzet)).append("\n");
        sb.append("------------------------------------------------------------\n");
        sb.append(String.format("%-18s %-17s %-12s %s\n",
                "No. Transaksi", "Tanggal", "Kasir", "Total"));
        sb.append("------------------------------------------------------------\n");

        if (daftarPenjualan != null) {
            for (Penjualan p : daftarPenjualan) {
                String tgl = p.getTanggal() != null ? p.getTanggal().format(dtFmt) : "-";
                String kasir = p.getNamaKasir() != null ? p.getNamaKasir() : "-";
                if (kasir.length() > 12) {
                    kasir = kasir.substring(0, 12);
                }
                sb.append(String.format("%-18s %-17s %-12s %s\n",
                        p.getNoTransaksi(), tgl, kasir, formatRupiah(p.getTotal())));
            }
        }

        sb.append("============================================================\n");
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
