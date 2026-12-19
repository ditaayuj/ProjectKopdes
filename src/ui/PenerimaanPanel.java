package ui;

import model.DetailPenerimaan;
import model.Pemasok;
import model.PenerimaanBarang;
import model.Pengguna;
import model.Produk;
import model.TransaksiPenerimaanBarang;
import service.PenerimaanService;
import service.ProdukService;
import util.Theme;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutionException;

public class PenerimaanPanel extends JPanel {

    private static final DateTimeFormatter FORMAT_TANGGAL =
        DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm");

    private final Pengguna pengguna;
    private final PenerimaanService penerimaanService = new PenerimaanService();
    private final ProdukService produkService = new ProdukService();

    // Komponen Tab Input
    private JTextField txtNoPenerimaan;
    private JComboBox<Pemasok> cmbPemasok;
    private JComboBox<Produk> cmbProduk;
    private JTextField txtQty;
    private JTextField txtHargaBeli;
    private JButton btnTambahItem;
    private JButton btnHapusItem;
    private JButton btnSimpan;
    private JButton btnReset;
    private JButton btnRefreshInput;
    private JLabel lblTotal;
    private JTable tabelItem;
    private DefaultTableModel modelItem;
    private List<DetailPenerimaan> daftarItem = new ArrayList<>();

    // Komponen Tab Riwayat
    private JTable tabelRiwayat;
    private DefaultTableModel modelRiwayat;
    private JTable tabelDetailRiwayat;
    private DefaultTableModel modelDetailRiwayat;
    private JButton btnRefreshRiwayat;

    public PenerimaanPanel(Pengguna pengguna) {
        this.pengguna = pengguna;

        setLayout(new BorderLayout(10, 10));
        setBackground(Theme.WARNA_PUTIH);
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        add(buatHeader(), BorderLayout.NORTH);

        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.addTab("Input Barang Masuk", buatTabInput());
        tabbedPane.addTab("Riwayat Penerimaan", buatTabRiwayat());
        add(tabbedPane, BorderLayout.CENTER);

        pasangListener();
        muatDataAwal();
        muatRiwayat();
    }

    private JPanel buatHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Theme.WARNA_PUTIH);
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 2, 0, Theme.WARNA_UTAMA));

        JLabel title = new JLabel("Pencatatan Barang Masuk (Penerimaan Barang)");
        title.setFont(Theme.FONT_JUDUL);
        title.setForeground(Theme.WARNA_UTAMA);
        title.setBorder(BorderFactory.createEmptyBorder(0, 0, 8, 0));

        header.add(title, BorderLayout.WEST);
        return header;
    }

    private JPanel buatTabInput() {
        JPanel tab = new JPanel(new BorderLayout(10, 10));
        tab.setBackground(Theme.WARNA_PUTIH);
        tab.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));

        JPanel panelAtas = new JPanel(new BorderLayout(0, 8));
        panelAtas.setBackground(Theme.WARNA_PUTIH);
        panelAtas.add(buatFormHeader(), BorderLayout.NORTH);
        panelAtas.add(buatFormItem(), BorderLayout.SOUTH);

        String[] kolom = {"ID Produk", "Nama Produk", "Satuan", "Qty", "Harga Beli", "Subtotal"};
        modelItem = new DefaultTableModel(kolom, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tabelItem = new JTable(modelItem);
        tabelItem.setRowHeight(24);
        tabelItem.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JPanel panelBawah = new JPanel(new BorderLayout(10, 10));
        panelBawah.setBackground(Theme.WARNA_PUTIH);

        lblTotal = new JLabel("Total Penerimaan: Rp 0");
        lblTotal.setFont(Theme.FONT_TOTAL);
        lblTotal.setForeground(Theme.WARNA_UTAMA);

        JPanel panelTombol = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        panelTombol.setBackground(Theme.WARNA_PUTIH);

        btnSimpan = buatTombol("Simpan Penerimaan", Theme.WARNA_UTAMA);
        btnReset = buatTombol("Reset Form", Theme.WARNA_TOMBOL_RESET);
        btnRefreshInput = buatTombol("Refresh Data", Theme.WARNA_TOMBOL_REFRESH);

        panelTombol.add(btnRefreshInput);
        panelTombol.add(btnReset);
        panelTombol.add(btnSimpan);

        panelBawah.add(lblTotal, BorderLayout.WEST);
        panelBawah.add(panelTombol, BorderLayout.EAST);

        tab.add(panelAtas, BorderLayout.NORTH);
        tab.add(new JScrollPane(tabelItem), BorderLayout.CENTER);
        tab.add(panelBawah, BorderLayout.SOUTH);

        return tab;
    }

    private JPanel buatFormHeader() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Theme.WARNA_BG_FORM);
        panel.setBorder(BorderFactory.createTitledBorder("Informasi Penerimaan"));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 8, 5, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        txtNoPenerimaan = new JTextField(18);
        cmbPemasok = new JComboBox<>();

        String namaPetugas = "-";
        if (pengguna != null && pengguna.getNama() != null) {
            namaPetugas = pengguna.getNama();
        }
        JTextField txtPetugas = new JTextField(namaPetugas);
        txtPetugas.setEditable(false);

        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0;
        panel.add(new JLabel("No. Penerimaan"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        panel.add(txtNoPenerimaan, gbc);

        gbc.gridx = 2; gbc.weightx = 0;
        panel.add(new JLabel("Petugas"), gbc);
        gbc.gridx = 3; gbc.weightx = 1.0;
        panel.add(txtPetugas, gbc);

        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0;
        panel.add(new JLabel("Pemasok"), gbc);
        gbc.gridx = 1; gbc.gridwidth = 3; gbc.weightx = 1.0;
        panel.add(cmbPemasok, gbc);

        return panel;
    }

    private JPanel buatFormItem() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Theme.WARNA_BG_FORM);
        panel.setBorder(BorderFactory.createTitledBorder("Tambah Item Barang Masuk"));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 8, 5, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        cmbProduk = new JComboBox<>();
        txtQty = new JTextField(8);
        txtHargaBeli = new JTextField(10);
        btnTambahItem = buatTombol("Tambah Item", Theme.WARNA_TOMBOL_UBAH);
        btnHapusItem = buatTombol("Hapus Item", Theme.WARNA_TOMBOL_HAPUS);

        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0;
        panel.add(new JLabel("Produk"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        panel.add(cmbProduk, gbc);

        gbc.gridx = 2; gbc.weightx = 0;
        panel.add(new JLabel("Qty"), gbc);
        gbc.gridx = 3; gbc.weightx = 0.3;
        panel.add(txtQty, gbc);

        gbc.gridx = 4; gbc.weightx = 0;
        panel.add(new JLabel("Harga Beli"), gbc);
        gbc.gridx = 5; gbc.weightx = 0.4;
        panel.add(txtHargaBeli, gbc);

        gbc.gridx = 6; gbc.weightx = 0;
        panel.add(btnTambahItem, gbc);

        gbc.gridx = 7; gbc.weightx = 0;
        panel.add(btnHapusItem, gbc);

        return panel;
    }

    private JPanel buatTabRiwayat() {
        JPanel tab = new JPanel(new BorderLayout(10, 10));
        tab.setBackground(Theme.WARNA_PUTIH);
        tab.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));

        JPanel panelTombol = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        panelTombol.setBackground(Theme.WARNA_PUTIH);
        btnRefreshRiwayat = buatTombol("Refresh Riwayat", Theme.WARNA_TOMBOL_REFRESH);
        panelTombol.add(btnRefreshRiwayat);

        String[] kolomHeader = {"ID", "No. Penerimaan", "Tanggal", "Pemasok", "Petugas", "Total"};
        modelRiwayat = new DefaultTableModel(kolomHeader, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tabelRiwayat = new JTable(modelRiwayat);
        tabelRiwayat.setRowHeight(24);
        tabelRiwayat.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        String[] kolomDetail = {"Produk", "Satuan", "Qty", "Harga Beli", "Subtotal"};
        modelDetailRiwayat = new DefaultTableModel(kolomDetail, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tabelDetailRiwayat = new JTable(modelDetailRiwayat);
        tabelDetailRiwayat.setRowHeight(24);

        JScrollPane scrollHeader = new JScrollPane(tabelRiwayat);
        scrollHeader.setBorder(BorderFactory.createTitledBorder("Daftar Penerimaan Barang"));

        JScrollPane scrollDetail = new JScrollPane(tabelDetailRiwayat);
        scrollDetail.setBorder(BorderFactory.createTitledBorder("Rincian Barang yang Diterima"));

        JSplitPane splitPane = new JSplitPane(JSplitPane.VERTICAL_SPLIT, scrollHeader, scrollDetail);
        splitPane.setResizeWeight(0.55);

        tab.add(panelTombol, BorderLayout.NORTH);
        tab.add(splitPane, BorderLayout.CENTER);

        return tab;
    }

    private JButton buatTombol(String teks, Color warna) {
        JButton tombol = new JButton(teks);
        tombol.setBackground(warna);
        tombol.setForeground(Theme.WARNA_PUTIH);
        tombol.setFont(Theme.FONT_LABEL_BOLD);
        tombol.setFocusPainted(false);
        return tombol;
    }

    private void pasangListener() {
        cmbProduk.addActionListener(e -> {
            Produk produk = (Produk) cmbProduk.getSelectedItem();
            if (produk != null) {
                txtHargaBeli.setText(produk.getHargaBeli().toPlainString());
            }
        });

        btnTambahItem.addActionListener(e -> tambahItemKeDaftar());
        btnHapusItem.addActionListener(e -> hapusItemTerpilih());
        btnSimpan.addActionListener(e -> prosesSimpan());
        btnReset.addActionListener(e -> resetFormInput());
        btnRefreshInput.addActionListener(e -> muatDataAwal());
        btnRefreshRiwayat.addActionListener(e -> muatRiwayat());

        tabelRiwayat.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int row = tabelRiwayat.getSelectedRow();
                if (row >= 0) {
                    int idPenerimaan = (int) modelRiwayat.getValueAt(row, 0);
                    muatDetailRiwayat(idPenerimaan);
                }
            }
        });
    }

    private void setTombolInputAktif(boolean aktif) {
        btnTambahItem.setEnabled(aktif);
        btnHapusItem.setEnabled(aktif);
        btnSimpan.setEnabled(aktif);
        btnReset.setEnabled(aktif);
        btnRefreshInput.setEnabled(aktif);
    }

    private void muatDataAwal() {
        setTombolInputAktif(false);

        SwingWorker<DataAwalResult, Void> worker = new SwingWorker<>() {
            @Override
            protected DataAwalResult doInBackground() throws Exception {
                String noBaru = penerimaanService.generateNoPenerimaan();
                List<Pemasok> daftarPemasok = penerimaanService.getAllPemasok();
                List<Produk> daftarProduk = produkService.getAllAktif();
                return new DataAwalResult(noBaru, daftarPemasok, daftarProduk);
            }

            @Override
            protected void done() {
                setTombolInputAktif(true);
                try {
                    DataAwalResult hasil = get();
                    txtNoPenerimaan.setText(hasil.noPenerimaan);

                    cmbPemasok.removeAllItems();
                    for (Pemasok pemasok : hasil.daftarPemasok) {
                        cmbPemasok.addItem(pemasok);
                    }

                    cmbProduk.removeAllItems();
                    for (Produk produk : hasil.daftarProduk) {
                        cmbProduk.addItem(produk);
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    JOptionPane.showMessageDialog(
                        PenerimaanPanel.this,
                        "Proses memuat data awal terganggu.",
                        "Peringatan",
                        JOptionPane.WARNING_MESSAGE
                    );
                } catch (ExecutionException e) {
                    JOptionPane.showMessageDialog(
                        PenerimaanPanel.this,
                        "Gagal memuat data pemasok/produk: " + ambilPesanError(e),
                        "Error",
                        JOptionPane.ERROR_MESSAGE
                    );
                }
            }
        };

        worker.execute();
    }

    private void tambahItemKeDaftar() {
        Produk produk = (Produk) cmbProduk.getSelectedItem();
        if (produk == null) {
            JOptionPane.showMessageDialog(
                this,
                "Pilih produk terlebih dahulu.",
                "Peringatan",
                JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        for (DetailPenerimaan item : daftarItem) {
            if (item.getIdProduk() == produk.getIdProduk()) {
                JOptionPane.showMessageDialog(
                    this,
                    "Produk \"" + produk.getNamaProduk() + "\" sudah ada di daftar. Hapus terlebih dahulu jika ingin mengubah jumlah.",
                    "Peringatan",
                    JOptionPane.WARNING_MESSAGE
                );
                return;
            }
        }

        BigDecimal qty = parseAngka(txtQty.getText(), "Qty");
        if (qty == null) {
            return;
        }
        if (qty.compareTo(BigDecimal.ZERO) <= 0) {
            JOptionPane.showMessageDialog(
                this,
                "Qty harus lebih dari 0.",
                "Peringatan",
                JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        BigDecimal hargaBeli = parseAngka(txtHargaBeli.getText(), "Harga Beli");
        if (hargaBeli == null) {
            return;
        }
        if (hargaBeli.compareTo(BigDecimal.ZERO) < 0) {
            JOptionPane.showMessageDialog(
                this,
                "Harga beli tidak boleh negatif.",
                "Peringatan",
                JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        DetailPenerimaan detail = new DetailPenerimaan(
            produk.getIdProduk(),
            produk.getNamaProduk(),
            produk.getSatuan(),
            qty,
            hargaBeli
        );
        daftarItem.add(detail);
        perbaruiTabelItem();
        txtQty.setText("");
    }

    private void hapusItemTerpilih() {
        int row = tabelItem.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(
                this,
                "Pilih item di tabel yang ingin dihapus.",
                "Peringatan",
                JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        daftarItem.remove(row);
        perbaruiTabelItem();
    }

    private void perbaruiTabelItem() {
        modelItem.setRowCount(0);
        BigDecimal total = BigDecimal.ZERO;

        for (DetailPenerimaan detail : daftarItem) {
            detail.hitungSubtotal();
            total = total.add(detail.getSubtotal());

            modelItem.addRow(new Object[]{
                detail.getIdProduk(),
                detail.getNamaProduk(),
                detail.getSatuan(),
                detail.getQty(),
                detail.getHargaBeli(),
                detail.getSubtotal()
            });
        }

        lblTotal.setText("Total Penerimaan: Rp " + total.toPlainString());
    }

    private void prosesSimpan() {
        if (pengguna == null || pengguna.getIdPengguna() <= 0) {
            JOptionPane.showMessageDialog(
                this,
                "Data petugas tidak valid. Silakan login ulang.",
                "Peringatan",
                JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        String noPenerimaan = txtNoPenerimaan.getText().trim();
        if (noPenerimaan.isEmpty()) {
            JOptionPane.showMessageDialog(
                this,
                "Nomor penerimaan harus diisi.",
                "Peringatan",
                JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        Pemasok pemasok = (Pemasok) cmbPemasok.getSelectedItem();
        if (pemasok == null) {
            JOptionPane.showMessageDialog(
                this,
                "Pilih pemasok terlebih dahulu.",
                "Peringatan",
                JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        if (daftarItem.isEmpty()) {
            JOptionPane.showMessageDialog(
                this,
                "Tambahkan minimal 1 item barang masuk terlebih dahulu.",
                "Peringatan",
                JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        int konfirmasi = JOptionPane.showConfirmDialog(
            this,
            "Simpan penerimaan barang ini?\nStok produk akan bertambah secara otomatis.",
            "Konfirmasi Simpan",
            JOptionPane.YES_NO_OPTION
        );

        if (konfirmasi != JOptionPane.YES_OPTION) {
            return;
        }

        PenerimaanBarang header = new PenerimaanBarang(
            0,
            noPenerimaan,
            LocalDateTime.now(),
            pemasok.getIdPemasok(),
            pengguna.getIdPengguna(),
            BigDecimal.ZERO
        );
        TransaksiPenerimaanBarang transaksi = new TransaksiPenerimaanBarang(header, daftarItem);
        transaksi.hitungTotal();

        setTombolInputAktif(false);

        SwingWorker<Boolean, Void> worker = new SwingWorker<>() {
            @Override
            protected Boolean doInBackground() throws Exception {
                return penerimaanService.simpanPenerimaan(transaksi);
            }

            @Override
            protected void done() {
                setTombolInputAktif(true);
                try {
                    if (get()) {
                        JOptionPane.showMessageDialog(
                            PenerimaanPanel.this,
                            "Penerimaan barang berhasil disimpan dan stok telah ditambahkan.",
                            "Sukses",
                            JOptionPane.INFORMATION_MESSAGE
                        );
                        resetFormInput();
                        muatDataAwal();
                        muatRiwayat();
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    JOptionPane.showMessageDialog(
                        PenerimaanPanel.this,
                        "Proses simpan penerimaan terganggu.",
                        "Peringatan",
                        JOptionPane.WARNING_MESSAGE
                    );
                } catch (ExecutionException e) {
                    JOptionPane.showMessageDialog(
                        PenerimaanPanel.this,
                        "Gagal menyimpan penerimaan (perubahan dibatalkan/rollback): " + ambilPesanError(e),
                        "Error",
                        JOptionPane.ERROR_MESSAGE
                    );
                }
            }
        };

        worker.execute();
    }

    private void muatRiwayat() {
        btnRefreshRiwayat.setEnabled(false);

        SwingWorker<List<PenerimaanBarang>, Void> worker = new SwingWorker<>() {
            @Override
            protected List<PenerimaanBarang> doInBackground() throws Exception {
                return penerimaanService.getAllPenerimaan();
            }

            @Override
            protected void done() {
                btnRefreshRiwayat.setEnabled(true);
                try {
                    List<PenerimaanBarang> daftar = get();
                    modelRiwayat.setRowCount(0);
                    modelDetailRiwayat.setRowCount(0);

                    for (PenerimaanBarang pb : daftar) {
                        String tanggalTeks = "-";
                        if (pb.getTanggal() != null) {
                            tanggalTeks = pb.getTanggal().format(FORMAT_TANGGAL);
                        }

                        modelRiwayat.addRow(new Object[]{
                            pb.getIdPenerimaan(),
                            pb.getNoPenerimaan(),
                            tanggalTeks,
                            pb.getNamaPemasok(),
                            pb.getNamaPengguna(),
                            pb.getTotal()
                        });
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    JOptionPane.showMessageDialog(
                        PenerimaanPanel.this,
                        "Proses memuat riwayat terganggu.",
                        "Peringatan",
                        JOptionPane.WARNING_MESSAGE
                    );
                } catch (ExecutionException e) {
                    JOptionPane.showMessageDialog(
                        PenerimaanPanel.this,
                        "Gagal memuat riwayat penerimaan: " + ambilPesanError(e),
                        "Error",
                        JOptionPane.ERROR_MESSAGE
                    );
                }
            }
        };

        worker.execute();
    }

    private void muatDetailRiwayat(int idPenerimaan) {
        SwingWorker<List<DetailPenerimaan>, Void> worker = new SwingWorker<>() {
            @Override
            protected List<DetailPenerimaan> doInBackground() throws Exception {
                return penerimaanService.getDetailByPenerimaan(idPenerimaan);
            }

            @Override
            protected void done() {
                try {
                    List<DetailPenerimaan> details = get();
                    modelDetailRiwayat.setRowCount(0);
                    if (details == null) {
                        return;
                    }

                    for (DetailPenerimaan detail : details) {
                        modelDetailRiwayat.addRow(new Object[]{
                            detail.getNamaProduk(),
                            detail.getSatuan(),
                            detail.getQty(),
                            detail.getHargaBeli(),
                            detail.getSubtotal()
                        });
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    JOptionPane.showMessageDialog(
                        PenerimaanPanel.this,
                        "Proses memuat rincian penerimaan terganggu.",
                        "Peringatan",
                        JOptionPane.WARNING_MESSAGE
                    );
                } catch (ExecutionException e) {
                    JOptionPane.showMessageDialog(
                        PenerimaanPanel.this,
                        "Gagal memuat rincian penerimaan: " + ambilPesanError(e),
                        "Error",
                        JOptionPane.ERROR_MESSAGE
                    );
                }
            }
        };

        worker.execute();
    }

    private void resetFormInput() {
        daftarItem.clear();
        perbaruiTabelItem();
        txtQty.setText("");
        if (cmbPemasok.getItemCount() > 0) {
            cmbPemasok.setSelectedIndex(0);
        }
        if (cmbProduk.getItemCount() > 0) {
            cmbProduk.setSelectedIndex(0);
            Produk produk = (Produk) cmbProduk.getSelectedItem();
            if (produk != null) {
                txtHargaBeli.setText(produk.getHargaBeli().toPlainString());
            }
        }
    }

    private BigDecimal parseAngka(String teks, String namaField) {
        String bersih = teks.trim().replace(",", ".");
        if (bersih.isEmpty()) {
            JOptionPane.showMessageDialog(
                this,
                namaField + " harus diisi angka.",
                "Peringatan",
                JOptionPane.WARNING_MESSAGE
            );
            return null;
        }

        try {
            return new BigDecimal(bersih);
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(
                this,
                namaField + " harus berupa angka yang valid.",
                "Peringatan",
                JOptionPane.WARNING_MESSAGE
            );
            return null;
        }
    }

    private String ambilPesanError(ExecutionException e) {
        if (e.getCause() != null && e.getCause().getMessage() != null) {
            return e.getCause().getMessage();
        }
        return e.getMessage();
    }

    private static class DataAwalResult {
        private final String noPenerimaan;
        private final List<Pemasok> daftarPemasok;
        private final List<Produk> daftarProduk;

        private DataAwalResult(String noPenerimaan, List<Pemasok> daftarPemasok, List<Produk> daftarProduk) {
            this.noPenerimaan = noPenerimaan;
            this.daftarPemasok = daftarPemasok;
            this.daftarProduk = daftarProduk;
        }
    }
}
