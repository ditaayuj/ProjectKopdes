package ui;

import model.Penjualan;
import service.LaporanPenjualan;
import service.LaporanService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

// Halaman Laporan Penjualan untuk Manajer: filter periode, ringkasan omzet, dan cetak laporan.
public class LaporanPanel extends JPanel {
    private static final Color PRIMARY_GREEN = new Color(35, 75, 55);
    private static final Color LIGHT_GRAY = new Color(240, 240, 240);

    private final LaporanService laporanService;
    private final DateTimeFormatter dtFmt = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm");

    private JTextField startDateField;
    private JTextField endDateField;
    private JButton tampilBtn;
    private JButton cetakBtn;
    private JLabel jumlahTransaksiLabel;
    private JLabel totalOmzetLabel;
    private JTable laporanTable;
    private DefaultTableModel tableModel;
    private LaporanPenjualan laporanTerakhir;

    public LaporanPanel() {
        this.laporanService = new LaporanService();
        setLayout(new BorderLayout(15, 15));
        setBackground(Color.WHITE);
        setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));

        initComponents();
        muatLaporan();
    }

    private void initComponents() {
        JLabel title = new JLabel("Laporan Penjualan");
        title.setFont(new Font("Arial", Font.BOLD, 20));
        title.setForeground(PRIMARY_GREEN);
        add(title, BorderLayout.NORTH);

        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        filterPanel.setBackground(LIGHT_GRAY);
        startDateField = new JTextField(LocalDate.now().withDayOfMonth(1).toString(), 10);
        endDateField = new JTextField(LocalDate.now().toString(), 10);

        tampilBtn = new JButton("Tampilkan Laporan");
        tampilBtn.setBackground(PRIMARY_GREEN);
        tampilBtn.setForeground(Color.WHITE);
        tampilBtn.setFocusPainted(false);

        cetakBtn = new JButton("Cetak Laporan");
        cetakBtn.setFocusPainted(false);

        filterPanel.add(new JLabel("Dari (YYYY-MM-DD):"));
        filterPanel.add(startDateField);
        filterPanel.add(new JLabel("Sampai:"));
        filterPanel.add(endDateField);
        filterPanel.add(tampilBtn);
        filterPanel.add(cetakBtn);

        String[] kolom = {"No. Transaksi", "Tanggal", "Kasir", "Pelanggan", "Total"};
        tableModel = new DefaultTableModel(kolom, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        laporanTable = new JTable(tableModel);
        laporanTable.setRowHeight(24);
        laporanTable.setFont(new Font("Arial", Font.PLAIN, 13));

        JPanel centerPanel = new JPanel(new BorderLayout(10, 10));
        centerPanel.setBackground(Color.WHITE);
        centerPanel.add(filterPanel, BorderLayout.NORTH);
        centerPanel.add(new JScrollPane(laporanTable), BorderLayout.CENTER);
        add(centerPanel, BorderLayout.CENTER);

        JPanel summaryPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 20, 10));
        summaryPanel.setBackground(LIGHT_GRAY);
        jumlahTransaksiLabel = new JLabel("Jumlah Transaksi: 0");
        jumlahTransaksiLabel.setFont(new Font("Arial", Font.BOLD, 14));
        totalOmzetLabel = new JLabel("Total Omzet: Rp 0");
        totalOmzetLabel.setFont(new Font("Arial", Font.BOLD, 16));
        totalOmzetLabel.setForeground(PRIMARY_GREEN);

        summaryPanel.add(jumlahTransaksiLabel);
        summaryPanel.add(totalOmzetLabel);
        add(summaryPanel, BorderLayout.SOUTH);

        tampilBtn.addActionListener(e -> muatLaporan());
        cetakBtn.addActionListener(e -> cetakLaporan());
    }

    private void muatLaporan() {
        LocalDate start;
        LocalDate end;
        try {
            start = LocalDate.parse(startDateField.getText().trim());
            end = LocalDate.parse(endDateField.getText().trim());
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Format tanggal harus YYYY-MM-DD.", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        tampilBtn.setEnabled(false);
        new Thread(new MuatLaporanTask(start, end)).start();
    }

    private class MuatLaporanTask implements Runnable {
        private final LocalDate start;
        private final LocalDate end;

        MuatLaporanTask(LocalDate start, LocalDate end) {
            this.start = start;
            this.end = end;
        }

        @Override
        public void run() {
            try {
                List<Penjualan> daftar = laporanService.getRiwayatPenjualan(start, end);
                BigDecimal totalOmzet = laporanService.hitungTotalOmzet(daftar);
                SwingUtilities.invokeLater(() -> {
                    tampilBtn.setEnabled(true);
                    laporanTerakhir = new LaporanPenjualan(start, end, daftar, totalOmzet);

                    tableModel.setRowCount(0);
                    for (Penjualan p : daftar) {
                        tableModel.addRow(new Object[]{
                                p.getNoTransaksi(),
                                p.getTanggal() != null ? p.getTanggal().format(dtFmt) : "-",
                                p.getNamaKasir() != null ? p.getNamaKasir() : "-",
                                p.getNamaAnggota() != null ? p.getNamaAnggota() : "Umum",
                                formatRupiah(p.getTotal())
                        });
                    }
                    jumlahTransaksiLabel.setText("Jumlah Transaksi: " + daftar.size());
                    totalOmzetLabel.setText("Total Omzet: " + formatRupiah(totalOmzet));
                });
            } catch (Exception ex) {
                SwingUtilities.invokeLater(() -> {
                    tampilBtn.setEnabled(true);
                    JOptionPane.showMessageDialog(LaporanPanel.this,
                            "Gagal memuat laporan: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                });
            }
        }
    }

    private void cetakLaporan() {
        if (laporanTerakhir == null) {
            JOptionPane.showMessageDialog(this, "Tampilkan laporan terlebih dahulu.", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }
        JTextArea area = new JTextArea(laporanTerakhir.cetak());
        area.setFont(new Font("Monospaced", Font.PLAIN, 12));
        area.setEditable(false);
        JOptionPane.showMessageDialog(this, new JScrollPane(area), "Cetak Laporan Penjualan", JOptionPane.INFORMATION_MESSAGE);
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
