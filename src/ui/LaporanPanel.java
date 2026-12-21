package ui;

import java.awt.*;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import model.Penjualan;
import service.LaporanPenjualan;
import service.LaporanService;
import util.Theme;

public class LaporanPanel extends JPanel {
    private final LaporanService laporanService;

    private final DateTimeFormatter dtFmt =
            DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm");

    private JTextField startDateField;
    private JTextField endDateField;
    private JButton tampilBtn;
    private JButton cetakBtn;
    private JButton eksporBtn;
    private JLabel jumlahTransaksiLabel;
    private JLabel totalOmzetLabel;
    private JTable laporanTable;
    private DefaultTableModel tableModel;
    private LaporanPenjualan laporanTerakhir;
    private List<Penjualan> daftarTerakhir;

    public LaporanPanel() {
        this.laporanService = new LaporanService();

        setLayout(new BorderLayout(15, 15));
        setBackground(Theme.WARNA_BG_FORM);
        setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));

        initComponents();
        muatLaporan();
    }

    private void initComponents() {
        JLabel title = new JLabel("Laporan Penjualan");
        title.setFont(Theme.FONT_JUDUL);
        title.setForeground(Theme.WARNA_UTAMA);
        add(title, BorderLayout.NORTH);

        JPanel filterPanel = Theme.createCardPanel(10);
        filterPanel.setLayout(new BorderLayout(8, 0));

        startDateField = new JTextField(
                LocalDate.now().withDayOfMonth(1).toString(), 8
        );
        endDateField = new JTextField(LocalDate.now().toString(), 8);

        tampilBtn = new JButton("Tampilkan");
        Theme.styleButton(tampilBtn, Theme.WARNA_UTAMA, Theme.WARNA_PUTIH);

        cetakBtn = new JButton("Cetak Laporan");
        Theme.styleButton(cetakBtn, Theme.WARNA_TOMBOL_UBAH, Theme.WARNA_PUTIH);

        eksporBtn = new JButton("Ekspor CSV");
        Theme.styleButton(eksporBtn, Theme.WARNA_SUKSES, Theme.WARNA_PUTIH);

        JPanel kiriTanggal = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 2));
        kiriTanggal.setBackground(Theme.WARNA_PUTIH);
        kiriTanggal.add(new JLabel("Dari:"));
        kiriTanggal.add(startDateField);
        kiriTanggal.add(new JLabel("Sampai:"));
        kiriTanggal.add(endDateField);

        JPanel kananTombol = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 2));
        kananTombol.setBackground(Theme.WARNA_PUTIH);
        kananTombol.add(tampilBtn);
        kananTombol.add(cetakBtn);
        kananTombol.add(eksporBtn);

        filterPanel.add(kiriTanggal, BorderLayout.WEST);
        filterPanel.add(kananTombol, BorderLayout.EAST);

        String[] kolom = {
                "No. Transaksi",
                "Tanggal",
                "Kasir",
                "Pelanggan",
                "Total"
        };

        tableModel = new DefaultTableModel(kolom, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        laporanTable = new JTable(tableModel);
        Theme.styleTable(laporanTable);

        JScrollPane scroll = new JScrollPane(laporanTable);
        scroll.setBorder(BorderFactory.createLineBorder(Theme.WARNA_BORDER));
        scroll.getViewport().setBackground(Theme.WARNA_PUTIH);

        JPanel centerPanel = new JPanel(new BorderLayout(12, 12));
        centerPanel.setBackground(Theme.WARNA_BG_FORM);
        centerPanel.add(filterPanel, BorderLayout.NORTH);
        centerPanel.add(scroll, BorderLayout.CENTER);

        add(centerPanel, BorderLayout.CENTER);

        JPanel summaryPanel = Theme.createCardPanel(12);
        summaryPanel.setLayout(new FlowLayout(FlowLayout.RIGHT, 20, 4));

        jumlahTransaksiLabel = new JLabel("Jumlah Transaksi: 0");
        jumlahTransaksiLabel.setFont(Theme.FONT_SUBJUDUL);
        jumlahTransaksiLabel.setForeground(Theme.WARNA_TEKS);

        totalOmzetLabel = new JLabel("Total Omzet: Rp 0");
        totalOmzetLabel.setFont(Theme.FONT_TOTAL);
        totalOmzetLabel.setForeground(Theme.WARNA_UTAMA);

        summaryPanel.add(jumlahTransaksiLabel);
        summaryPanel.add(totalOmzetLabel);

        add(summaryPanel, BorderLayout.SOUTH);

        tampilBtn.addActionListener(e -> muatLaporan());
        cetakBtn.addActionListener(e -> cetakLaporan());
        eksporBtn.addActionListener(e -> eksporCSV());
    }

    private void muatLaporan() {
        LocalDate start;
        LocalDate end;

        try {
            start = LocalDate.parse(startDateField.getText().trim());
            end = LocalDate.parse(endDateField.getText().trim());

            if (start.isAfter(end)) {
                throw new IllegalArgumentException();
            }

        } catch (Exception ex) {
            Theme.tampilPesan(
                    this,
                    "Tanggal tidak valid atau tanggal awal melewati tanggal akhir.",
                    "Peringatan",
                    JOptionPane.WARNING_MESSAGE
            );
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
                List<Penjualan> daftar =
                        laporanService.getRiwayatPenjualan(start, end);

                BigDecimal totalOmzet =
                        laporanService.hitungTotalOmzet(daftar);

                SwingUtilities.invokeLater(() -> {
                    tampilBtn.setEnabled(true);

                    daftarTerakhir = daftar;
                    laporanTerakhir = new LaporanPenjualan(
                            start,
                            end,
                            daftar,
                            totalOmzet
                    );

                    tableModel.setRowCount(0);

                    for (Penjualan p : daftar) {
                        tableModel.addRow(new Object[]{
                                p.getNoTransaksi(),
                                p.getTanggal() != null
                                        ? p.getTanggal().format(dtFmt)
                                        : "-",
                                p.getNamaKasir() != null
                                        ? p.getNamaKasir()
                                        : "-",
                                p.getNamaAnggota() != null
                                        ? p.getNamaAnggota()
                                        : "Umum",
                                formatRupiah(p.getTotal())
                        });
                    }

                    jumlahTransaksiLabel.setText(
                            "Jumlah Transaksi: " + daftar.size()
                    );

                    totalOmzetLabel.setText(
                            "Total Omzet: " + formatRupiah(totalOmzet)
                    );
                });

            } catch (Exception ex) {
                SwingUtilities.invokeLater(() -> {
                    tampilBtn.setEnabled(true);

                    Theme.tampilPesan(
                            LaporanPanel.this,
                            "Gagal memuat laporan: " + ex.getMessage(),
                            "Error",
                            JOptionPane.ERROR_MESSAGE
                    );
                });
            }
        }
    }

    private void cetakLaporan() {
        if (laporanTerakhir == null) {
            Theme.tampilPesan(
                    this,
                    "Tampilkan laporan terlebih dahulu.",
                    "Peringatan",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        Theme.tampilTeks(this, laporanTerakhir.cetak(), "Cetak Laporan Penjualan");
    }

    private void eksporCSV() {
        if (daftarTerakhir == null) {
            Theme.tampilPesan(
                    this,
                    "Tampilkan laporan terlebih dahulu.",
                    "Peringatan",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Simpan Laporan Penjualan");
        chooser.setSelectedFile(new java.io.File("laporan_penjualan.csv"));

        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }

        Path path = chooser.getSelectedFile().toPath();

        if (!path.toString().toLowerCase().endsWith(".csv")) {
            path = Path.of(path.toString() + ".csv");
        }

        try {
            StringBuilder csv = new StringBuilder();

            csv.append("No Transaksi,Tanggal,Kasir,Pelanggan,Total\n");

            for (Penjualan p : daftarTerakhir) {
                String tanggal = p.getTanggal() != null
                        ? p.getTanggal().format(
                                DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")
                        )
                        : "";

                String kasir = p.getNamaKasir() != null
                        ? p.getNamaKasir()
                        : "";

                String pelanggan = p.getNamaAnggota() != null
                        ? p.getNamaAnggota()
                        : "Umum";

                String total = p.getTotal() != null
                        ? p.getTotal().toPlainString()
                        : "0";

                csv.append(csvValue(p.getNoTransaksi())).append(",");
                csv.append(csvValue(tanggal)).append(",");
                csv.append(csvValue(kasir)).append(",");
                csv.append(csvValue(pelanggan)).append(",");
                csv.append(csvValue(total)).append("\n");
            }

            Files.writeString(path, csv.toString(), StandardCharsets.UTF_8);

            Theme.tampilPesan(
                    this,
                    "Laporan berhasil disimpan di:\n" + path,
                    "Berhasil",
                    JOptionPane.INFORMATION_MESSAGE
            );

        } catch (IOException ex) {
            Theme.tampilPesan(
                    this,
                    "Gagal menyimpan laporan: " + ex.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private String csvValue(String value) {
        if (value == null) {
            return "\"\"";
        }

        return "\"" + value.replace("\"", "\"\"") + "\"";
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