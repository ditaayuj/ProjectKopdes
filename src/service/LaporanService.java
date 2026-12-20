package service;

import dao.PenjualanDAO;
import model.DetailPenjualan;
import model.Penjualan;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

// Service untuk mengambil riwayat transaksi dan menyusun laporan penjualan.
public class LaporanService {
    private final PenjualanDAO penjualanDAO;

    public LaporanService() {
        this.penjualanDAO = new PenjualanDAO();
    }

    public List<Penjualan> getRiwayatPenjualan(LocalDate startDate, LocalDate endDate) throws SQLException {
        return penjualanDAO.getRiwayatPenjualan(startDate, endDate);
    }

    public List<DetailPenjualan> getDetailPenjualan(int idPenjualan) throws SQLException {
        return penjualanDAO.getDetailByPenjualanId(idPenjualan);
    }

    public BigDecimal hitungTotalOmzet(List<Penjualan> daftarPenjualan) {
        BigDecimal total = BigDecimal.ZERO;
        if (daftarPenjualan != null) {
            for (Penjualan p : daftarPenjualan) {
                if (p.getTotal() != null) {
                    total = total.add(p.getTotal());
                }
            }
        }
        return total;
    }

    public LaporanPenjualan buatLaporan(LocalDate startDate, LocalDate endDate) throws SQLException {
        List<Penjualan> daftar = getRiwayatPenjualan(startDate, endDate);
        BigDecimal totalOmzet = hitungTotalOmzet(daftar);
        return new LaporanPenjualan(startDate, endDate, daftar, totalOmzet);
    }
}
