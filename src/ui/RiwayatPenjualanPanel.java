package ui;

import java.awt.*;
import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import model.DetailPenjualan;
import model.Penjualan;
import service.LaporanService;

public class RiwayatPenjualanPanel extends JPanel {
    private static final Color PRIMARY_GREEN = new Color(35, 75, 55);
    private static final Color LIGHT_GRAY = new Color(240, 240, 240);

    private final LaporanService laporanService;
    private final DateTimeFormatter dtFmt = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm");

    private JTextField startDateField;
    private JTextField endDateField;
    private JButton cariBtn;
    private JButton detailBtn;
    private JTable riwayatTable;
    private DefaultTableModel tableModel;
    private List<Penjualan> daftarPenjualan;

    public RiwayatPenjualanPanel() {
        this.laporanService = new LaporanService();

        setLayout(new BorderLayout(15, 15));
        setBackground(Color.WHITE);
        setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));

        initComponents();
        muatRiwayat();
    }

    private void initComponents() {
        JLabel title = new JLabel("Riwayat Penjualan");
        title.setFont(new Font("Arial", Font.BOLD, 20));
        title.setForeground(PRIMARY_GREEN);
        add(title, BorderLayout.NORTH);

        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        filterPanel.setBackground(LIGHT_GRAY);

        startDateField = new JTextField(LocalDate.now().withDayOfMonth(1).toString(), 10);
        endDateField = new JTextField(LocalDate.now().toString(), 10);

        cariBtn = new JButton("Filter");
        cariBtn.setBackground(PRIMARY_GREEN);
        cariBtn.setForeground(Color.WHITE);
        cariBtn.setFocusPainted(false);

        detailBtn = new JButton("Lihat Detail Item");
        detailBtn.setFocusPainted(false);

        filterPanel.add(new JLabel("Dari (YYYY-MM-DD):"));
        filterPanel.add(startDateField);
        filterPanel.add(new JLabel("Sampai:"));
        filterPanel.add(endDateField);
        filterPanel.add(cariBtn);
        filterPanel.add(detailBtn);

        String[] kolom = {
                "No. Transaksi",
                "Tanggal",
                "Kasir",
                "Pelanggan",
                "Total",
                "Bayar",
                "Kembalian"
        };

        tableModel = new DefaultTableModel(kolom, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        riwayatTable = new JTable(tableModel);
        riwayatTable.setRowHeight(24);
        riwayatTable.setFont(new Font("Arial", Font.PLAIN, 13));

        JPanel centerPanel = new JPanel(new BorderLayout(10, 10));
        centerPanel.setBackground(Color.WHITE);
        centerPanel.add(filterPanel, BorderLayout.NORTH);
        centerPanel.add(new JScrollPane(riwayatTable), BorderLayout.CENTER);

        add(centerPanel, BorderLayout.CENTER);

        cariBtn.addActionListener(e -> muatRiwayat());
        detailBtn.addActionListener(e -> lihatDetail());
    }

    private void muatRiwayat() {
        LocalDate start;
        LocalDate end;

        try {
            start = LocalDate.parse(startDateField.getText().trim());
            end = LocalDate.parse(endDateField.getText().trim());

            if (start.isAfter(end)) {
                throw new IllegalArgumentException();
            }

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Tanggal tidak valid atau tanggal awal melewati tanggal akhir.",
                    "Peringatan",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        cariBtn.setEnabled(false);
        new Thread(new MuatRiwayatTask(start, end)).start();
    }

    private void lihatDetail() {
        int row = riwayatTable.getSelectedRow();

        if (row < 0 || daftarPenjualan == null) {
            JOptionPane.showMessageDialog(
                    this,
                    "Pilih salah satu transaksi terlebih dahulu.",
                    "Peringatan",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        Penjualan selected = daftarPenjualan.get(riwayatTable.convertRowIndexToModel(row));
        new DetailThread(selected).start();
    }

    private class MuatRiwayatTask implements Runnable {
        private final LocalDate start;
        private final LocalDate end;

        MuatRiwayatTask(LocalDate start, LocalDate end) {
            this.start = start;
            this.end = end;
        }

        @Override
        public void run() {
            try {
                List<Penjualan> hasil = laporanService.getRiwayatPenjualan(start, end);

                SwingUtilities.invokeLater(() -> {
                    cariBtn.setEnabled(true);
                    daftarPenjualan = hasil;
                    tableModel.setRowCount(0);

                    for (Penjualan p : daftarPenjualan) {
                        tableModel.addRow(new Object[]{
                                p.getNoTransaksi(),
                                p.getTanggal() != null ? p.getTanggal().format(dtFmt) : "-",
                                p.getNamaKasir() != null ? p.getNamaKasir() : "-",
                                p.getNamaAnggota() != null ? p.getNamaAnggota() : "Umum",
                                formatRupiah(p.getTotal()),
                                formatRupiah(p.getUangBayar()),
                                formatRupiah(p.getKembalian())
                        });
                    }
                });

            } catch (Exception ex) {
                SwingUtilities.invokeLater(() -> {
                    cariBtn.setEnabled(true);

                    JOptionPane.showMessageDialog(
                            RiwayatPenjualanPanel.this,
                            "Gagal memuat riwayat: " + ex.getMessage(),
                            "Error",
                            JOptionPane.ERROR_MESSAGE
                    );
                });
            }
        }
    }

    private class DetailThread extends Thread {
        private final Penjualan selected;

        DetailThread(Penjualan selected) {
            this.selected = selected;
        }

        @Override
        public void run() {
            try {
                List<DetailPenjualan> details =
                        laporanService.getDetailPenjualan(selected.getIdPenjualan());

                StringBuilder sb = new StringBuilder();
                sb.append("Detail Transaksi: ")
                        .append(selected.getNoTransaksi())
                        .append("\n\n");

                for (DetailPenjualan detail : details) {
                    sb.append("- ")
                            .append(detail.getNamaProduk())
                            .append(" (")
                            .append(formatQty(detail.getQty()))
                            .append(" ")
                            .append(detail.getSatuan())
                            .append(" x ")
                            .append(formatRupiah(detail.getHargaJual()))
                            .append(") = ")
                            .append(formatRupiah(detail.getSubtotal()))
                            .append("\n");
                }

                SwingUtilities.invokeLater(() ->
                        JOptionPane.showMessageDialog(
                                RiwayatPenjualanPanel.this,
                                sb.toString(),
                                "Detail Penjualan",
                                JOptionPane.INFORMATION_MESSAGE
                        )
                );

            } catch (Exception ex) {
                SwingUtilities.invokeLater(() ->
                        JOptionPane.showMessageDialog(
                                RiwayatPenjualanPanel.this,
                                "Gagal memuat detail: " + ex.getMessage(),
                                "Error",
                                JOptionPane.ERROR_MESSAGE
                        )
                );
            }
        }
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

    private String formatQty(BigDecimal qty) {
        return qty.stripTrailingZeros().toPlainString();
    }
}