package ui;

import dao.AnggotaDAO;
import model.Anggota;
import model.KeranjangItem;
import model.Pengguna;
import service.PenjualanService;
import service.StrukPenjualan;
import util.Theme;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.ArrayList;
import java.util.List;

/**
 * Halaman Kasir (layout POS 2 kolom) untuk transaksi penjualan, keranjang belanja, pembayaran, dan cetak struk.
 */
public class KasirPanel extends JPanel {
    private final Pengguna pengguna;
    private final PenjualanService penjualanService;
    private final AnggotaDAO anggotaDAO;

    private JTextField cariField;
    private JPanel produkGridPanel;
    private List<KeranjangItem> semuaProduk = new ArrayList<>();

    private JComboBox<AnggotaItem> anggotaCombo;
    private JTable keranjangTable;
    private DefaultTableModel tableModel;
    private JLabel totalLabel;
    private JTextField bayarField;
    private JLabel kembalianLabel;
    private JButton hapusBtn;
    private JButton prosesBtn;

    public KasirPanel(Pengguna pengguna) {
        this.pengguna = pengguna;
        this.penjualanService = new PenjualanService();
        this.anggotaDAO = new AnggotaDAO();

        setLayout(new BorderLayout(16, 16));
        setBackground(Theme.WARNA_BG_FORM);
        setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));

        initComponents();
        muatDataAwal();
    }

    private void initComponents() {
        // Header Judul
        JLabel title = new JLabel("Transaksi Kasir");
        title.setFont(Theme.FONT_JUDUL);
        title.setForeground(Theme.WARNA_UTAMA);
        add(title, BorderLayout.NORTH);

        // KOLOM KIRI: Pencarian + Grid Kartu Produk Bergambar
        JPanel leftCard = Theme.createCardPanel(14);
        leftCard.setLayout(new BorderLayout(0, 12));

        JPanel searchBar = new JPanel(new BorderLayout(8, 0));
        searchBar.setBackground(Theme.WARNA_PUTIH);
        JLabel cariLbl = new JLabel("Cari Produk:");
        cariLbl.setFont(Theme.FONT_LABEL_BOLD);
        cariLbl.setForeground(Theme.WARNA_TEKS);
        cariField = new JTextField();
        cariField.setFont(Theme.FONT_BIASA);
        cariField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.WARNA_BORDER),
                BorderFactory.createEmptyBorder(6, 10, 6, 10)
        ));
        JButton refreshBtn = new JButton("Refresh");
        Theme.styleButton(refreshBtn, Theme.WARNA_TOMBOL_RESET, Theme.WARNA_PUTIH);
        refreshBtn.addActionListener(e -> muatDataAwal());

        searchBar.add(cariLbl, BorderLayout.WEST);
        searchBar.add(cariField, BorderLayout.CENTER);
        searchBar.add(refreshBtn, BorderLayout.EAST);

        produkGridPanel = new JPanel(new GridLayout(0, 3, 10, 10));
        produkGridPanel.setBackground(Theme.WARNA_PUTIH);

        JScrollPane produkScroll = new JScrollPane(produkGridPanel);
        produkScroll.setBorder(BorderFactory.createEmptyBorder());
        produkScroll.getViewport().setBackground(Theme.WARNA_PUTIH);
        produkScroll.getVerticalScrollBar().setUnitIncrement(16);

        leftCard.add(searchBar, BorderLayout.NORTH);
        leftCard.add(produkScroll, BorderLayout.CENTER);

        // KOLOM KANAN: Keranjang & Pembayaran (Panel POS)
        JPanel rightCard = Theme.createCardPanel(14);
        rightCard.setLayout(new BorderLayout(0, 12));
        rightCard.setPreferredSize(new Dimension(360, 0));

        // Pilihan Anggota di atas keranjang
        JPanel anggotaPanel = new JPanel(new BorderLayout(0, 6));
        anggotaPanel.setBackground(Theme.WARNA_PUTIH);
        JLabel keranjangTitle = new JLabel("Keranjang Belanja");
        keranjangTitle.setFont(Theme.FONT_SUBJUDUL);
        keranjangTitle.setForeground(Theme.WARNA_TEKS);
        anggotaCombo = new JComboBox<>();
        anggotaCombo.setFont(Theme.FONT_BIASA);
        anggotaPanel.add(keranjangTitle, BorderLayout.NORTH);
        anggotaPanel.add(anggotaCombo, BorderLayout.SOUTH);

        // Tabel Keranjang
        String[] kolom = {"Produk", "Qty", "Subtotal"};
        tableModel = new DefaultTableModel(kolom, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        keranjangTable = new JTable(tableModel);
        Theme.styleTable(keranjangTable);
        keranjangTable.getColumnModel().getColumn(1).setPreferredWidth(45);
        keranjangTable.getColumnModel().getColumn(1).setMaxWidth(55);
        JScrollPane keranjangScroll = new JScrollPane(keranjangTable);
        keranjangScroll.setBorder(BorderFactory.createLineBorder(Theme.WARNA_BORDER));
        keranjangScroll.getViewport().setBackground(Theme.WARNA_PUTIH);

        // Panel Pembayaran Bawah
        JPanel checkoutPanel = new JPanel(new GridBagLayout());
        checkoutPanel.setBackground(Theme.WARNA_BG_FORM);
        checkoutPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.WARNA_BORDER),
                BorderFactory.createEmptyBorder(12, 12, 12, 12)
        ));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 4, 4, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        totalLabel = new JLabel("Total: Rp 0");
        totalLabel.setFont(Theme.FONT_TOTAL);
        totalLabel.setForeground(Theme.WARNA_UTAMA);
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        checkoutPanel.add(totalLabel, gbc);

        gbc.gridy = 1; gbc.gridwidth = 1; gbc.weightx = 0.35;
        JLabel bayarLbl = new JLabel("Uang Bayar:");
        bayarLbl.setFont(Theme.FONT_LABEL_BOLD);
        checkoutPanel.add(bayarLbl, gbc);

        gbc.gridx = 1; gbc.weightx = 0.65;
        bayarField = new JTextField();
        bayarField.setFont(Theme.FONT_BIASA);
        checkoutPanel.add(bayarField, gbc);

        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 2;
        kembalianLabel = new JLabel("Kembalian: Rp 0");
        kembalianLabel.setFont(Theme.FONT_SUBJUDUL);
        kembalianLabel.setForeground(Theme.WARNA_SUKSES);
        checkoutPanel.add(kembalianLabel, gbc);

        JPanel btnRow = new JPanel(new GridLayout(1, 2, 8, 0));
        btnRow.setBackground(Theme.WARNA_BG_FORM);
        hapusBtn = new JButton("Hapus Item");
        Theme.styleButton(hapusBtn, Theme.WARNA_TOMBOL_HAPUS, Theme.WARNA_PUTIH);
        prosesBtn = new JButton("Bayar & Cetak");
        Theme.styleButton(prosesBtn, Theme.WARNA_UTAMA, Theme.WARNA_PUTIH);
        btnRow.add(hapusBtn);
        btnRow.add(prosesBtn);

        gbc.gridy = 3; gbc.insets = new Insets(10, 4, 2, 4);
        checkoutPanel.add(btnRow, gbc);

        rightCard.add(anggotaPanel, BorderLayout.NORTH);
        rightCard.add(keranjangScroll, BorderLayout.CENTER);
        rightCard.add(checkoutPanel, BorderLayout.SOUTH);

        add(leftCard, BorderLayout.CENTER);
        add(rightCard, BorderLayout.EAST);

        // Event Listeners
        hapusBtn.addActionListener(e -> hapusItem());
        prosesBtn.addActionListener(e -> prosesTransaksi());
        bayarField.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { updateKembalian(); }
            @Override public void removeUpdate(DocumentEvent e) { updateKembalian(); }
            @Override public void changedUpdate(DocumentEvent e) { updateKembalian(); }
        });
        cariField.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { renderGridProduk(); }
            @Override public void removeUpdate(DocumentEvent e) { renderGridProduk(); }
            @Override public void changedUpdate(DocumentEvent e) { renderGridProduk(); }
        });
    }

    private void muatDataAwal() {
        new Thread(new MuatDataTask()).start();
    }

    private class MuatDataTask implements Runnable {
        @Override
        public void run() {
            try {
                List<KeranjangItem> produkList = penjualanService.getProdukTersedia();
                List<Anggota> anggotaList = anggotaDAO.getAll();
                SwingUtilities.invokeLater(() -> {
                    semuaProduk = produkList;
                    renderGridProduk();

                    anggotaCombo.removeAllItems();
                    anggotaCombo.addItem(new AnggotaItem(null, "Pelanggan Umum"));
                    for (Anggota a : anggotaList) {
                        anggotaCombo.addItem(new AnggotaItem(a.getIdAnggota(), a.getNama()));
                    }
                });
            } catch (Exception ex) {
                SwingUtilities.invokeLater(() ->
                        Theme.tampilPesan(KasirPanel.this,
                                "Gagal memuat data: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE)
                );
            }
        }
    }

    private void renderGridProduk() {
        produkGridPanel.removeAll();
        String keyword = cariField.getText().trim().toLowerCase();

        for (KeranjangItem item : semuaProduk) {
            if (!keyword.isEmpty() && !item.getNamaProduk().toLowerCase().contains(keyword)) {
                continue;
            }
            produkGridPanel.add(buatKartuProdukKasir(item));
        }
        produkGridPanel.revalidate();
        produkGridPanel.repaint();
    }

    private JPanel buatKartuProdukKasir(KeranjangItem item) {
        JPanel card = new JPanel(new BorderLayout(0, 6));
        card.setBackground(Theme.WARNA_BG_FORM);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.WARNA_BORDER),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));

        ImageIcon icon = cariGambarProduk(item.getNamaProduk());
        JLabel imgLabel = new JLabel("", SwingConstants.CENTER);
        imgLabel.setPreferredSize(new Dimension(64, 64));
        if (icon != null) {
            imgLabel.setIcon(icon);
        } else {
            imgLabel.setText("Produk");
            imgLabel.setForeground(Theme.WARNA_TEKS_REDUP);
        }

        JPanel info = new JPanel();
        info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));
        info.setBackground(Theme.WARNA_BG_FORM);

        JLabel namaLbl = new JLabel("<html><b>" + item.getNamaProduk() + "</b></html>");
        namaLbl.setFont(Theme.FONT_BIASA);
        namaLbl.setForeground(Theme.WARNA_TEKS);
        namaLbl.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel hargaLbl = new JLabel(formatRupiah(item.getHargaJual()));
        hargaLbl.setFont(Theme.FONT_LABEL_BOLD);
        hargaLbl.setForeground(Theme.WARNA_UTAMA);
        hargaLbl.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel stokLbl = new JLabel("Stok: " + item.getStokTersedia() + " " + item.getSatuan());
        stokLbl.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        stokLbl.setForeground(Theme.WARNA_TEKS_REDUP);
        stokLbl.setAlignmentX(Component.LEFT_ALIGNMENT);

        info.add(namaLbl);
        info.add(Box.createVerticalStrut(2));
        info.add(hargaLbl);
        info.add(stokLbl);

        JButton pilihBtn = new JButton("+ Tambah");
        Theme.styleButton(pilihBtn, Theme.WARNA_UTAMA, Theme.WARNA_PUTIH);
        pilihBtn.addActionListener(e -> tambahItemLangsung(item));

        JPanel topPart = new JPanel(new BorderLayout(0, 6));
        topPart.setBackground(Theme.WARNA_BG_FORM);
        topPart.add(imgLabel, BorderLayout.NORTH);
        topPart.add(info, BorderLayout.CENTER);

        card.add(topPart, BorderLayout.CENTER);
        card.add(pilihBtn, BorderLayout.SOUTH);
        return card;
    }

    private ImageIcon cariGambarProduk(String namaProduk) {
        String lower = namaProduk != null ? namaProduk.toLowerCase() : "";
        String path = "assets/produk/default.png";
        if (lower.contains("beras")) {
            path = "assets/produk/beras.png";
        } else if (lower.contains("minyak")) {
            path = "assets/produk/minyak.png";
        } else if (lower.contains("gula")) {
            path = "assets/produk/gula.png";
        } else if (lower.contains("air") || lower.contains("mineral")) {
            path = "assets/produk/air_mineral.png";
        } else if (lower.contains("deterjen")) {
            path = "assets/produk/deterjen.png";
        }
        ImageIcon icon = Theme.loadIcon(path, 60, 60);
        if (icon == null) {
            icon = Theme.loadIcon("assets/produk/default.png", 60, 60);
        }
        return icon;
    }

    private void tambahItemLangsung(KeranjangItem item) {
        try {
            penjualanService.tambahKeKeranjang(item, BigDecimal.ONE);
            refreshTabelKeranjang();
        } catch (IllegalArgumentException ex) {
            Theme.tampilPesan(this, ex.getMessage(), "Peringatan", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void hapusItem() {
        int row = keranjangTable.getSelectedRow();
        if (row >= 0) {
            penjualanService.hapusDariKeranjang(row);
            refreshTabelKeranjang();
        } else {
            Theme.tampilPesan(this, "Pilih item di keranjang terlebih dahulu.", "Peringatan", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void refreshTabelKeranjang() {
        tableModel.setRowCount(0);
        for (KeranjangItem item : penjualanService.getKeranjang()) {
            tableModel.addRow(new Object[]{
                    item.getNamaProduk(),
                    item.getQty(),
                    formatRupiah(item.getSubtotal())
            });
        }
        totalLabel.setText("Total: " + formatRupiah(penjualanService.hitungTotalKeranjang()));
        updateKembalian();
    }

    private void updateKembalian() {
        try {
            String teks = bayarField.getText().trim();
            if (teks.isEmpty()) {
                kembalianLabel.setText("Kembalian: Rp 0");
                return;
            }
            BigDecimal bayar = new BigDecimal(teks);
            BigDecimal kembalian = bayar.subtract(penjualanService.hitungTotalKeranjang());
            kembalianLabel.setText("Kembalian: " + formatRupiah(kembalian.max(BigDecimal.ZERO)));
        } catch (NumberFormatException ignored) {
            kembalianLabel.setText("Kembalian: Rp 0");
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

    private void prosesTransaksi() {
        if (penjualanService.getKeranjang().isEmpty()) {
            Theme.tampilPesan(this, "Keranjang masih kosong.", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        BigDecimal uangBayar;
        try {
            uangBayar = new BigDecimal(bayarField.getText().trim());
        } catch (NumberFormatException ex) {
            Theme.tampilPesan(this, "Masukkan nominal uang bayar yang valid.", "Peringatan", JOptionPane.WARNING_MESSAGE);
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
                    refreshTabelKeranjang();
                    bayarField.setText("");
                    muatDataAwal();

                    Theme.tampilTeks(KasirPanel.this, struk.cetak(), "Struk Penjualan");
                });
            } catch (Exception ex) {
                SwingUtilities.invokeLater(() -> {
                    prosesBtn.setEnabled(true);
                    Theme.tampilPesan(KasirPanel.this,
                            "Transaksi gagal: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                });
            }
        }
    }

    private static class AnggotaItem {
        final Integer id;
        final String nama;
        AnggotaItem(Integer id, String nama) { this.id = id; this.nama = nama; }
        @Override
        public String toString() { return nama; }
    }
}
