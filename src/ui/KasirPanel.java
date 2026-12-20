package ui;

import dao.AnggotaDAO;
import java.awt.*;
import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import model.Anggota;
import model.KeranjangItem;
import model.Pengguna;
import service.PenjualanService;
import service.StrukPenjualan;

public class KasirPanel extends JPanel {
    private static final Color PRIMARY_GREEN = new Color(35, 75, 55);
    private static final Color LIGHT_GRAY = new Color(240, 240, 240);

    private final Pengguna pengguna;
    private final PenjualanService penjualanService;
    private final AnggotaDAO anggotaDAO;

    private JComboBox<ProdukItem> produkCombo;
    private JComboBox<AnggotaItem> anggotaCombo;
    private JSpinner qtySpinner;
    private JTable keranjangTable;
    private DefaultTableModel tableModel;
    private JLabel totalLabel;
    private JTextField bayarField;
    private JLabel kembalianLabel;
    private JButton tambahBtn;
    private JButton hapusBtn;
    private JButton prosesBtn;

    public KasirPanel(Pengguna pengguna) {
        this.pengguna = pengguna;
        this.penjualanService = new PenjualanService();
        this.anggotaDAO = new AnggotaDAO();

        setLayout(new BorderLayout(15, 15));
        setBackground(Color.WHITE);
        setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));

        initComponents();
        muatDataAwal();
    }

    private void initComponents() {
        JLabel title = new JLabel("Transaksi Kasir");
        title.setFont(new Font("Arial", Font.BOLD, 20));
        title.setForeground(PRIMARY_GREEN);
        add(title, BorderLayout.NORTH);

        JPanel topPanel = new JPanel(new GridBagLayout());
        topPanel.setBackground(LIGHT_GRAY);
        topPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        produkCombo = new JComboBox<>();

        qtySpinner = new JSpinner(new SpinnerNumberModel(
                new BigDecimal("1.00"),
                new BigDecimal("0.01"),
                new BigDecimal("10000.00"),
                new BigDecimal("0.50")
        ));

        tambahBtn = new JButton("Tambah ke Keranjang");
        tambahBtn.setBackground(PRIMARY_GREEN);
        tambahBtn.setForeground(Color.WHITE);
        tambahBtn.setFocusPainted(false);

        anggotaCombo = new JComboBox<>();

        gbc.gridx = 0;
        gbc.gridy = 0;
        topPanel.add(new JLabel("Produk:"), gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        topPanel.add(produkCombo, gbc);

        gbc.gridx = 2;
        gbc.weightx = 0;
        topPanel.add(new JLabel("Qty:"), gbc);

        gbc.gridx = 3;
        topPanel.add(qtySpinner, gbc);

        gbc.gridx = 4;
        topPanel.add(tambahBtn, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        topPanel.add(new JLabel("Anggota:"), gbc);

        gbc.gridx = 1;
        gbc.gridwidth = 4;
        topPanel.add(anggotaCombo, gbc);

        String[] kolom = {"Produk", "Satuan", "Harga", "Qty", "Subtotal"};

        tableModel = new DefaultTableModel(kolom, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        keranjangTable = new JTable(tableModel);
        keranjangTable.setRowHeight(24);
        keranjangTable.setFont(new Font("Arial", Font.PLAIN, 13));

        JScrollPane scrollPane = new JScrollPane(keranjangTable);

        JPanel centerPanel = new JPanel(new BorderLayout(10, 10));
        centerPanel.setBackground(Color.WHITE);
        centerPanel.add(topPanel, BorderLayout.NORTH);
        centerPanel.add(scrollPane, BorderLayout.CENTER);

        add(centerPanel, BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel(new GridBagLayout());
        bottomPanel.setBackground(LIGHT_GRAY);
        bottomPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        GridBagConstraints bgbc = new GridBagConstraints();
        bgbc.insets = new Insets(5, 8, 5, 8);
        bgbc.fill = GridBagConstraints.HORIZONTAL;

        totalLabel = new JLabel("Total: Rp 0");
        totalLabel.setFont(new Font("Arial", Font.BOLD, 16));
        totalLabel.setForeground(PRIMARY_GREEN);

        bayarField = new JTextField(12);

        kembalianLabel = new JLabel("Kembalian: Rp 0");
        kembalianLabel.setFont(new Font("Arial", Font.BOLD, 14));

        hapusBtn = new JButton("Hapus Item");
        hapusBtn.setFocusPainted(false);

        prosesBtn = new JButton("Proses & Cetak Struk");
        prosesBtn.setBackground(PRIMARY_GREEN);
        prosesBtn.setForeground(Color.WHITE);
        prosesBtn.setFont(new Font("Arial", Font.BOLD, 13));
        prosesBtn.setFocusPainted(false);

        bgbc.gridx = 0;
        bgbc.gridy = 0;
        bgbc.weightx = 1.0;
        bottomPanel.add(totalLabel, bgbc);

        bgbc.gridx = 1;
        bgbc.weightx = 0;
        bottomPanel.add(new JLabel("Uang Bayar:"), bgbc);

        bgbc.gridx = 2;
        bottomPanel.add(bayarField, bgbc);

        bgbc.gridx = 3;
        bottomPanel.add(kembalianLabel, bgbc);

        bgbc.gridx = 0;
        bgbc.gridy = 1;
        bottomPanel.add(hapusBtn, bgbc);

        bgbc.gridx = 2;
        bgbc.gridwidth = 2;
        bottomPanel.add(prosesBtn, bgbc);

        add(bottomPanel, BorderLayout.SOUTH);

        tambahBtn.addActionListener(e -> tambahItem());
        hapusBtn.addActionListener(e -> hapusItem());
        prosesBtn.addActionListener(e -> prosesTransaksi());
        bayarField.addActionListener(e -> updateKembalian());
    }

    private void muatDataAwal() {
        new Thread(() -> {
            try {
                List<KeranjangItem> produkList = penjualanService.getProdukTersedia();
                List<Anggota> anggotaList = anggotaDAO.getAll();

                SwingUtilities.invokeLater(() -> {
                    produkCombo.removeAllItems();

                    for (KeranjangItem item : produkList) {
                        produkCombo.addItem(new ProdukItem(item));
                    }

                    anggotaCombo.removeAllItems();
                    anggotaCombo.addItem(new AnggotaItem(null, "Pelanggan Umum"));

                    for (Anggota anggota : anggotaList) {
                        anggotaCombo.addItem(new AnggotaItem(
                                anggota.getIdAnggota(),
                                anggota.getNama()
                        ));
                    }
                });

            } catch (Exception ex) {
                SwingUtilities.invokeLater(() ->
                        JOptionPane.showMessageDialog(
                                KasirPanel.this,
                                "Gagal memuat data: " + ex.getMessage(),
                                "Error",
                                JOptionPane.ERROR_MESSAGE
                        )
                );
            }
        }).start();
    }

    private void tambahItem() {
        ProdukItem selected = (ProdukItem) produkCombo.getSelectedItem();

        if (selected == null) {
            JOptionPane.showMessageDialog(
                    this,
                    "Tidak ada produk tersedia.",
                    "Peringatan",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        BigDecimal qty = (BigDecimal) qtySpinner.getValue();

        try {
            penjualanService.tambahKeKeranjang(selected.item, qty);
            refreshTabelKeranjang();

        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    ex.getMessage(),
                    "Peringatan",
                    JOptionPane.WARNING_MESSAGE
            );
        }
    }

    private void hapusItem() {
        int row = keranjangTable.getSelectedRow();

        if (row >= 0) {
            penjualanService.hapusDariKeranjang(row);
            refreshTabelKeranjang();
        }
    }

    private void refreshTabelKeranjang() {
        tableModel.setRowCount(0);

        for (KeranjangItem item : penjualanService.getKeranjang()) {
            tableModel.addRow(new Object[]{
                    item.getNamaProduk(),
                    item.getSatuan(),
                    formatRupiah(item.getHargaJual()),
                    formatQty(item.getQty()),
                    formatRupiah(item.getSubtotal())
            });
        }

        totalLabel.setText("Total: " + formatRupiah(
                penjualanService.hitungTotalKeranjang()
        ));

        updateKembalian();
    }

    private void updateKembalian() {
        try {
            BigDecimal bayar = parseNominal(bayarField.getText());
            BigDecimal kembalian = bayar.subtract(
                    penjualanService.hitungTotalKeranjang()
            );

            kembalianLabel.setText(
                    "Kembalian: " + formatRupiah(kembalian.max(BigDecimal.ZERO))
            );

        } catch (NumberFormatException ex) {
            kembalianLabel.setText("Kembalian: Rp 0");
        }
    }

    private void prosesTransaksi() {
        if (penjualanService.getKeranjang().isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Keranjang masih kosong.",
                    "Peringatan",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        BigDecimal uangBayar;

        try {
            uangBayar = parseNominal(bayarField.getText());

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Masukkan nominal uang bayar yang valid.",
                    "Peringatan",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        AnggotaItem anggota = (AnggotaItem) anggotaCombo.getSelectedItem();

        Integer idAnggota = anggota != null ? anggota.id : null;
        String namaAnggota = anggota != null ? anggota.nama : "Umum";

        prosesBtn.setEnabled(false);

        new CheckoutThread(idAnggota, namaAnggota, uangBayar).start();
    }

    private class CheckoutThread extends Thread {
        private final Integer idAnggota;
        private final String namaAnggota;
        private final BigDecimal uangBayar;

        CheckoutThread(Integer idAnggota, String namaAnggota, BigDecimal uangBayar) {
            this.idAnggota = idAnggota;
            this.namaAnggota = namaAnggota;
            this.uangBayar = uangBayar;
        }

        @Override
        public void run() {
            try {
                StrukPenjualan struk = penjualanService.prosesCheckout(
                        pengguna.getIdPengguna(),
                        pengguna.getNama(),
                        idAnggota,
                        namaAnggota,
                        uangBayar
                );

                SwingUtilities.invokeLater(() -> {
                    prosesBtn.setEnabled(true);
                    bayarField.setText("");
                    refreshTabelKeranjang();
                    muatDataAwal();

                    JTextArea area = new JTextArea(struk.cetak());
                    area.setFont(new Font("Monospaced", Font.PLAIN, 12));
                    area.setEditable(false);

                    JOptionPane.showMessageDialog(
                            KasirPanel.this,
                            new JScrollPane(area),
                            "Struk Penjualan",
                            JOptionPane.INFORMATION_MESSAGE
                    );
                });

            } catch (Exception ex) {
                SwingUtilities.invokeLater(() -> {
                    prosesBtn.setEnabled(true);

                    JOptionPane.showMessageDialog(
                            KasirPanel.this,
                            "Transaksi gagal: " + ex.getMessage(),
                            "Error",
                            JOptionPane.ERROR_MESSAGE
                    );
                });
            }
        }
    }

    private BigDecimal parseNominal(String teks) {
        return new BigDecimal(teks.trim().replace(".", "").replace(",", "."));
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

    private static String formatQty(BigDecimal qty) {
        return qty.stripTrailingZeros().toPlainString();
    }

    private static class ProdukItem {
        final KeranjangItem item;

        ProdukItem(KeranjangItem item) {
            this.item = item;
        }

        @Override
        public String toString() {
            return item.getNamaProduk() + " (Stok: "
                    + formatQty(item.getStokTersedia()) + " "
                    + item.getSatuan() + ")";
        }
    }

    private static class AnggotaItem {
        final Integer id;
        final String nama;

        AnggotaItem(Integer id, String nama) {
            this.id = id;
            this.nama = nama;
        }

        @Override
        public String toString() {
            return nama;
        }
    }
}