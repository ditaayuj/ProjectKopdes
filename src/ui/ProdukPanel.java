package ui;

import model.Kategori;
import model.Produk;
import service.ProdukService;
import util.Theme;
import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutionException;

public class ProdukPanel extends JPanel {

    private final ProdukService produkService = new ProdukService();
    private final boolean modeReadOnly;

    private JLabel lblPeringatanStok;
    private JPanel panelPeringatan;

    private JTextField txtCari;
    private JCheckBox chkHanyaStokMinimum;
    private JButton btnCari;
    private JButton btnRefresh;

    private JComboBox<Kategori> cmbKategori;
    private JTextField txtNamaProduk;
    private JTextField txtSatuan;
    private JTextField txtHargaBeli;
    private JTextField txtHargaJual;
    private JTextField txtStok;
    private JTextField txtStokMinimum;
    private JCheckBox chkStatusAktif;

    private JButton btnTambah;
    private JButton btnUbah;
    private JButton btnHapus;
    private JButton btnReset;

    private JTable tabelProduk;
    private DefaultTableModel tableModel;
    private List<Produk> daftarProdukTampil = new ArrayList<>();

    private int selectedId = -1;

    public ProdukPanel() {
        this(false);
    }

    public ProdukPanel(boolean modeReadOnly) {
        this.modeReadOnly = modeReadOnly;

        setLayout(new BorderLayout(10, 10));
        setBackground(Theme.WARNA_PUTIH);
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        add(buatHeader(), BorderLayout.NORTH);
        add(buatKonten(), BorderLayout.CENTER);

        pasangListener();
        muatKategoriDanProduk();
    }

    private JPanel buatHeader() {
        JPanel wrapper = new JPanel(new BorderLayout(0, 8));
        wrapper.setBackground(Theme.WARNA_PUTIH);

        JPanel titleBar = new JPanel(new BorderLayout());
        titleBar.setBackground(Theme.WARNA_PUTIH);
        titleBar.setBorder(BorderFactory.createMatteBorder(0, 0, 2, 0, Theme.WARNA_UTAMA));

        String judul;
        if (modeReadOnly) {
            judul = "Informasi Stok Produk";
        } else {
            judul = "Kelola Produk & Stok";
        }

        JLabel title = new JLabel(judul);
        title.setFont(Theme.FONT_JUDUL);
        title.setForeground(Theme.WARNA_UTAMA);
        title.setBorder(BorderFactory.createEmptyBorder(0, 0, 8, 0));
        titleBar.add(title, BorderLayout.WEST);

        panelPeringatan = new JPanel(new BorderLayout());
        panelPeringatan.setBackground(Theme.WARNA_BANNER_AMAN_BG);
        panelPeringatan.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Theme.WARNA_BANNER_AMAN_BORDER),
            BorderFactory.createEmptyBorder(6, 10, 6, 10)
        ));

        lblPeringatanStok = new JLabel("Memuat status stok...");
        lblPeringatanStok.setFont(Theme.FONT_LABEL_BOLD);
        lblPeringatanStok.setForeground(Theme.WARNA_UTAMA);
        panelPeringatan.add(lblPeringatanStok, BorderLayout.WEST);

        wrapper.add(titleBar, BorderLayout.NORTH);
        wrapper.add(panelPeringatan, BorderLayout.SOUTH);
        return wrapper;
    }

    private JPanel buatKonten() {
        JPanel konten = new JPanel(new BorderLayout(10, 10));
        konten.setBackground(Theme.WARNA_PUTIH);

        JPanel bagianAtas = new JPanel(new BorderLayout(0, 8));
        bagianAtas.setBackground(Theme.WARNA_PUTIH);

        if (!modeReadOnly) {
            bagianAtas.add(buatFormPanel(), BorderLayout.NORTH);
        }
        bagianAtas.add(buatFilterPanel(), BorderLayout.SOUTH);

        konten.add(bagianAtas, BorderLayout.NORTH);
        konten.add(buatTabelPanel(), BorderLayout.CENTER);
        return konten;
    }

    private JPanel buatFormPanel() {
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(Theme.WARNA_BG_FORM);
        formPanel.setBorder(BorderFactory.createTitledBorder("Form Produk"));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 8, 5, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        cmbKategori = new JComboBox<>();
        txtNamaProduk = new JTextField(18);
        txtSatuan = new JTextField(10);
        txtHargaBeli = new JTextField(12);
        txtHargaJual = new JTextField(12);
        txtStok = new JTextField(10);
        txtStokMinimum = new JTextField(10);
        chkStatusAktif = new JCheckBox("Produk Aktif", true);
        chkStatusAktif.setBackground(Theme.WARNA_BG_FORM);

        // Baris 0
        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0;
        formPanel.add(new JLabel("Kategori"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        formPanel.add(cmbKategori, gbc);

        gbc.gridx = 2; gbc.weightx = 0;
        formPanel.add(new JLabel("Harga Beli"), gbc);
        gbc.gridx = 3; gbc.weightx = 1.0;
        formPanel.add(txtHargaBeli, gbc);

        // Baris 1
        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0;
        formPanel.add(new JLabel("Nama Produk"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        formPanel.add(txtNamaProduk, gbc);

        gbc.gridx = 2; gbc.weightx = 0;
        formPanel.add(new JLabel("Harga Jual"), gbc);
        gbc.gridx = 3; gbc.weightx = 1.0;
        formPanel.add(txtHargaJual, gbc);

        // Baris 2
        gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0;
        formPanel.add(new JLabel("Satuan"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        formPanel.add(txtSatuan, gbc);

        gbc.gridx = 2; gbc.weightx = 0;
        formPanel.add(new JLabel("Stok"), gbc);
        gbc.gridx = 3; gbc.weightx = 1.0;
        formPanel.add(txtStok, gbc);

        // Baris 3
        gbc.gridx = 0; gbc.gridy = 3; gbc.weightx = 0;
        formPanel.add(new JLabel("Status"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        formPanel.add(chkStatusAktif, gbc);

        gbc.gridx = 2; gbc.weightx = 0;
        formPanel.add(new JLabel("Stok Minimum"), gbc);
        gbc.gridx = 3; gbc.weightx = 1.0;
        formPanel.add(txtStokMinimum, gbc);

        // Baris tombol
        JPanel panelTombol = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        panelTombol.setBackground(Theme.WARNA_BG_FORM);

        btnTambah = buatTombol("Tambah", Theme.WARNA_UTAMA);
        btnUbah = buatTombol("Ubah", Theme.WARNA_TOMBOL_UBAH);
        btnHapus = buatTombol("Hapus", Theme.WARNA_TOMBOL_HAPUS);
        btnReset = buatTombol("Reset", Theme.WARNA_TOMBOL_RESET);

        panelTombol.add(btnTambah);
        panelTombol.add(btnUbah);
        panelTombol.add(btnHapus);
        panelTombol.add(btnReset);

        gbc.gridx = 0;
        gbc.gridy = 4;
        gbc.gridwidth = 4;
        formPanel.add(panelTombol, gbc);

        return formPanel;
    }

    private JPanel buatFilterPanel() {
        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        filterPanel.setBackground(Theme.WARNA_PUTIH);

        txtCari = new JTextField(20);
        chkHanyaStokMinimum = new JCheckBox("Hanya Stok Minimum");
        chkHanyaStokMinimum.setBackground(Theme.WARNA_PUTIH);

        btnCari = buatTombol("Cari", Theme.WARNA_TOMBOL_REFRESH);
        btnRefresh = buatTombol("Refresh", Theme.WARNA_TOMBOL_REFRESH);

        filterPanel.add(new JLabel("Cari Produk / Kategori:"));
        filterPanel.add(txtCari);
        filterPanel.add(chkHanyaStokMinimum);
        filterPanel.add(btnCari);
        filterPanel.add(btnRefresh);

        return filterPanel;
    }

    private JScrollPane buatTabelPanel() {
        String[] kolom = {
            "ID", "Kategori", "Nama Produk", "Satuan",
            "Harga Beli", "Harga Jual", "Stok", "Stok Min.", "Status", "Info Stok"
        };
        tableModel = new DefaultTableModel(kolom, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tabelProduk = new JTable(tableModel);
        tabelProduk.setRowHeight(24);
        tabelProduk.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabelProduk.getColumnModel().getColumn(0).setPreferredWidth(40);
        tabelProduk.getColumnModel().getColumn(1).setPreferredWidth(110);
        tabelProduk.getColumnModel().getColumn(2).setPreferredWidth(170);
        tabelProduk.getColumnModel().getColumn(3).setPreferredWidth(65);
        tabelProduk.getColumnModel().getColumn(4).setPreferredWidth(85);
        tabelProduk.getColumnModel().getColumn(5).setPreferredWidth(85);
        tabelProduk.getColumnModel().getColumn(6).setPreferredWidth(60);
        tabelProduk.getColumnModel().getColumn(7).setPreferredWidth(70);
        tabelProduk.getColumnModel().getColumn(8).setPreferredWidth(70);
        tabelProduk.getColumnModel().getColumn(9).setPreferredWidth(105);

        tabelProduk.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(
                    JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                Component comp = super.getTableCellRendererComponent(
                    table, value, isSelected, hasFocus, row, column
                );

                if (!isSelected) {
                    String status = String.valueOf(tableModel.getValueAt(row, 8));
                    String infoStok = String.valueOf(tableModel.getValueAt(row, 9));

                    if ("Nonaktif".equals(status)) {
                        comp.setBackground(Theme.WARNA_BARIS_NONAKTIF);
                        comp.setForeground(Theme.WARNA_TEKS_REDUP);
                    } else if ("STOK MINIMUM".equals(infoStok)) {
                        comp.setBackground(Theme.WARNA_BARIS_MINIMUM);
                        comp.setForeground(Theme.WARNA_TEKS_PERINGATAN);
                    } else {
                        comp.setBackground(Theme.WARNA_PUTIH);
                        comp.setForeground(Theme.WARNA_TEKS);
                    }
                }
                return comp;
            }
        });

        return new JScrollPane(tabelProduk);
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
        btnCari.addActionListener(e -> muatProduk());
        btnRefresh.addActionListener(e -> {
            txtCari.setText("");
            chkHanyaStokMinimum.setSelected(false);
            muatKategoriDanProduk();
        });
        chkHanyaStokMinimum.addActionListener(e -> muatProduk());
        txtCari.addActionListener(e -> muatProduk());

        if (!modeReadOnly) {
            btnTambah.addActionListener(e -> prosesTambah());
            btnUbah.addActionListener(e -> prosesUbah());
            btnHapus.addActionListener(e -> prosesHapus());
            btnReset.addActionListener(e -> resetForm());

            tabelProduk.getSelectionModel().addListSelectionListener(e -> {
                if (!e.getValueIsAdjusting()) {
                    isiFormDariTabel();
                }
            });
        }
    }

    private void setTombolAktif(boolean aktif) {
        btnCari.setEnabled(aktif);
        btnRefresh.setEnabled(aktif);
        chkHanyaStokMinimum.setEnabled(aktif);

        if (!modeReadOnly) {
            btnTambah.setEnabled(aktif);
            btnUbah.setEnabled(aktif);
            btnHapus.setEnabled(aktif);
            btnReset.setEnabled(aktif);
        }
    }

    private void muatKategoriDanProduk() {
        setTombolAktif(false);

        SwingWorker<List<Kategori>, Void> worker = new SwingWorker<>() {
            @Override
            protected List<Kategori> doInBackground() throws Exception {
                return produkService.getAllKategori();
            }

            @Override
            protected void done() {
                try {
                    List<Kategori> daftarKategori = get();
                    if (!modeReadOnly) {
                        cmbKategori.removeAllItems();
                        for (Kategori kategori : daftarKategori) {
                            cmbKategori.addItem(kategori);
                        }
                    }
                    muatProduk();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    setTombolAktif(true);
                    JOptionPane.showMessageDialog(
                        ProdukPanel.this,
                        "Proses memuat kategori terganggu.",
                        "Peringatan",
                        JOptionPane.WARNING_MESSAGE
                    );
                } catch (ExecutionException e) {
                    setTombolAktif(true);
                    JOptionPane.showMessageDialog(
                        ProdukPanel.this,
                        "Gagal memuat kategori: " + ambilPesanError(e),
                        "Error",
                        JOptionPane.ERROR_MESSAGE
                    );
                }
            }
        };

        worker.execute();
    }

    private void muatProduk() {
        String keyword = txtCari.getText().trim();
        boolean hanyaMinimum = chkHanyaStokMinimum.isSelected();
        setTombolAktif(false);

        SwingWorker<DataProdukResult, Void> worker = new SwingWorker<>() {
            @Override
            protected DataProdukResult doInBackground() throws Exception {
                List<Produk> tampil;
                if (hanyaMinimum) {
                    tampil = produkService.getStokMinimum();
                } else if (!keyword.isEmpty()) {
                    tampil = produkService.cariProduk(keyword);
                } else {
                    tampil = produkService.getAll();
                }

                List<Produk> daftarMinimum = produkService.getStokMinimum();
                return new DataProdukResult(tampil, daftarMinimum);
            }

            @Override
            protected void done() {
                setTombolAktif(true);
                try {
                    DataProdukResult hasil = get();
                    daftarProdukTampil = hasil.daftarTampil;
                    tampilkanProdukKeTabel(hasil.daftarTampil);
                    perbaruiBannerStokMinimum(hasil.daftarMinimum);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    JOptionPane.showMessageDialog(
                        ProdukPanel.this,
                        "Proses memuat data produk terganggu.",
                        "Peringatan",
                        JOptionPane.WARNING_MESSAGE
                    );
                } catch (ExecutionException e) {
                    JOptionPane.showMessageDialog(
                        ProdukPanel.this,
                        "Gagal memuat produk: " + ambilPesanError(e),
                        "Error",
                        JOptionPane.ERROR_MESSAGE
                    );
                }
            }
        };

        worker.execute();
    }

    private void tampilkanProdukKeTabel(List<Produk> daftarProduk) {
        tableModel.setRowCount(0);

        for (Produk produk : daftarProduk) {
            String statusTeks;
            if (produk.isStatusAktif()) {
                statusTeks = "Aktif";
            } else {
                statusTeks = "Nonaktif";
            }

            String infoStok;
            if (!produk.isStatusAktif()) {
                infoStok = "-";
            } else if (produk.isStokMinimum()) {
                infoStok = "STOK MINIMUM";
            } else {
                infoStok = "AMAN";
            }

            tableModel.addRow(new Object[]{
                produk.getIdProduk(),
                produk.getNamaKategori(),
                produk.getNamaProduk(),
                produk.getSatuan(),
                produk.getHargaBeli(),
                produk.getHargaJual(),
                produk.getStok(),
                produk.getStokMinimum(),
                statusTeks,
                infoStok
            });
        }
    }

    private void perbaruiBannerStokMinimum(List<Produk> daftarMinimum) {
        if (daftarMinimum.isEmpty()) {
            panelPeringatan.setBackground(Theme.WARNA_BANNER_AMAN_BG);
            panelPeringatan.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.WARNA_BANNER_AMAN_BORDER),
                BorderFactory.createEmptyBorder(6, 10, 6, 10)
            ));
            lblPeringatanStok.setForeground(Theme.WARNA_UTAMA);
            lblPeringatanStok.setText("Semua stok produk aktif berada di atas batas minimum.");
        } else {
            StringBuilder contoh = new StringBuilder();
            int batas = Math.min(3, daftarMinimum.size());
            for (int i = 0; i < batas; i++) {
                if (i > 0) {
                    contoh.append(", ");
                }
                contoh.append(daftarMinimum.get(i).getNamaProduk());
            }
            if (daftarMinimum.size() > batas) {
                contoh.append(", ...");
            }

            panelPeringatan.setBackground(Theme.WARNA_BARIS_MINIMUM);
            panelPeringatan.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.WARNA_BANNER_PERINGATAN_BORDER),
                BorderFactory.createEmptyBorder(6, 10, 6, 10)
            ));
            lblPeringatanStok.setForeground(Theme.WARNA_TEKS_PERINGATAN);
            lblPeringatanStok.setText(
                "PERINGATAN STOK MINIMUM: " + daftarMinimum.size() +
                " produk perlu segera restock (" + contoh + ")."
            );
        }
    }

    private Produk ambilProdukDariForm(int idProduk) {
        Kategori kategoriDipilih = (Kategori) cmbKategori.getSelectedItem();
        if (kategoriDipilih == null) {
            JOptionPane.showMessageDialog(
                this,
                "Kategori produk harus dipilih. Tambahkan kategori terlebih dahulu jika masih kosong.",
                "Peringatan",
                JOptionPane.WARNING_MESSAGE
            );
            return null;
        }

        String namaProduk = txtNamaProduk.getText().trim();
        String satuan = txtSatuan.getText().trim();
        if (namaProduk.isEmpty() || satuan.isEmpty()) {
            JOptionPane.showMessageDialog(
                this,
                "Nama produk dan satuan harus diisi.",
                "Peringatan",
                JOptionPane.WARNING_MESSAGE
            );
            return null;
        }

        BigDecimal hargaBeli = parseAngka(txtHargaBeli.getText(), "Harga Beli");
        if (hargaBeli == null) {
            return null;
        }
        BigDecimal hargaJual = parseAngka(txtHargaJual.getText(), "Harga Jual");
        if (hargaJual == null) {
            return null;
        }
        BigDecimal stok = parseAngka(txtStok.getText(), "Stok");
        if (stok == null) {
            return null;
        }
        BigDecimal stokMinimum = parseAngka(txtStokMinimum.getText(), "Stok Minimum");
        if (stokMinimum == null) {
            return null;
        }

        return new Produk(
            idProduk,
            kategoriDipilih.getIdKategori(),
            namaProduk,
            satuan,
            hargaBeli,
            hargaJual,
            stok,
            stokMinimum,
            chkStatusAktif.isSelected()
        );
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

    private void prosesTambah() {
        Produk produk = ambilProdukDariForm(0);
        if (produk == null) {
            return;
        }

        setTombolAktif(false);

        SwingWorker<Boolean, Void> worker = new SwingWorker<>() {
            @Override
            protected Boolean doInBackground() throws Exception {
                return produkService.tambahProduk(produk);
            }

            @Override
            protected void done() {
                setTombolAktif(true);
                try {
                    if (get()) {
                        JOptionPane.showMessageDialog(
                            ProdukPanel.this,
                            "Produk berhasil ditambahkan.",
                            "Sukses",
                            JOptionPane.INFORMATION_MESSAGE
                        );
                        resetForm();
                        muatProduk();
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    JOptionPane.showMessageDialog(
                        ProdukPanel.this,
                        "Proses tambah produk terganggu.",
                        "Peringatan",
                        JOptionPane.WARNING_MESSAGE
                    );
                } catch (ExecutionException e) {
                    JOptionPane.showMessageDialog(
                        ProdukPanel.this,
                        "Gagal menambahkan produk: " + ambilPesanError(e),
                        "Error",
                        JOptionPane.ERROR_MESSAGE
                    );
                }
            }
        };

        worker.execute();
    }

    private void prosesUbah() {
        if (selectedId <= 0) {
            JOptionPane.showMessageDialog(
                this,
                "Pilih produk yang ingin diubah dari tabel.",
                "Peringatan",
                JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        Produk produk = ambilProdukDariForm(selectedId);
        if (produk == null) {
            return;
        }

        setTombolAktif(false);

        SwingWorker<Boolean, Void> worker = new SwingWorker<>() {
            @Override
            protected Boolean doInBackground() throws Exception {
                return produkService.ubahProduk(produk);
            }

            @Override
            protected void done() {
                setTombolAktif(true);
                try {
                    if (get()) {
                        JOptionPane.showMessageDialog(
                            ProdukPanel.this,
                            "Produk berhasil diperbarui.",
                            "Sukses",
                            JOptionPane.INFORMATION_MESSAGE
                        );
                        resetForm();
                        muatProduk();
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    JOptionPane.showMessageDialog(
                        ProdukPanel.this,
                        "Proses ubah produk terganggu.",
                        "Peringatan",
                        JOptionPane.WARNING_MESSAGE
                    );
                } catch (ExecutionException e) {
                    JOptionPane.showMessageDialog(
                        ProdukPanel.this,
                        "Gagal mengubah produk: " + ambilPesanError(e),
                        "Error",
                        JOptionPane.ERROR_MESSAGE
                    );
                }
            }
        };

        worker.execute();
    }

    private void prosesHapus() {
        if (selectedId <= 0) {
            JOptionPane.showMessageDialog(
                this,
                "Pilih produk yang ingin dihapus dari tabel.",
                "Peringatan",
                JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        int konfirmasi = JOptionPane.showConfirmDialog(
            this,
            "Yakin ingin menghapus produk ini?",
            "Konfirmasi Hapus",
            JOptionPane.YES_NO_OPTION
        );

        if (konfirmasi != JOptionPane.YES_OPTION) {
            return;
        }

        int idHapus = selectedId;
        setTombolAktif(false);

        SwingWorker<Boolean, Void> worker = new SwingWorker<>() {
            @Override
            protected Boolean doInBackground() throws Exception {
                return produkService.hapusProduk(idHapus);
            }

            @Override
            protected void done() {
                setTombolAktif(true);
                try {
                    if (get()) {
                        JOptionPane.showMessageDialog(
                            ProdukPanel.this,
                            "Produk berhasil dihapus.",
                            "Sukses",
                            JOptionPane.INFORMATION_MESSAGE
                        );
                        resetForm();
                        muatProduk();
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    JOptionPane.showMessageDialog(
                        ProdukPanel.this,
                        "Proses hapus produk terganggu.",
                        "Peringatan",
                        JOptionPane.WARNING_MESSAGE
                    );
                } catch (ExecutionException e) {
                    Throwable cause = e.getCause();
                    if (cause instanceof SQLException) {
                        JOptionPane.showMessageDialog(
                            ProdukPanel.this,
                            "Produk tidak dapat dihapus karena sudah tercatat pada transaksi.\n" +
                            "Nonaktifkan produk melalui centang 'Produk Aktif' jika sudah tidak dijual.\n" +
                            "Detail: " + cause.getMessage(),
                            "Gagal Hapus",
                            JOptionPane.WARNING_MESSAGE
                        );
                    } else {
                        JOptionPane.showMessageDialog(
                            ProdukPanel.this,
                            "Gagal menghapus produk: " + ambilPesanError(e),
                            "Error",
                            JOptionPane.ERROR_MESSAGE
                        );
                    }
                }
            }
        };

        worker.execute();
    }

    private void isiFormDariTabel() {
        int row = tabelProduk.getSelectedRow();
        if (row < 0 || row >= daftarProdukTampil.size()) {
            return;
        }

        Produk produk = daftarProdukTampil.get(row);
        selectedId = produk.getIdProduk();

        for (int i = 0; i < cmbKategori.getItemCount(); i++) {
            Kategori item = cmbKategori.getItemAt(i);
            if (item.getIdKategori() == produk.getIdKategori()) {
                cmbKategori.setSelectedIndex(i);
                break;
            }
        }

        txtNamaProduk.setText(produk.getNamaProduk());
        txtSatuan.setText(produk.getSatuan());
        txtHargaBeli.setText(produk.getHargaBeli().toPlainString());
        txtHargaJual.setText(produk.getHargaJual().toPlainString());
        txtStok.setText(produk.getStok().toPlainString());
        txtStokMinimum.setText(produk.getStokMinimum().toPlainString());
        chkStatusAktif.setSelected(produk.isStatusAktif());
    }

    private void resetForm() {
        selectedId = -1;
        if (cmbKategori.getItemCount() > 0) {
            cmbKategori.setSelectedIndex(0);
        }
        txtNamaProduk.setText("");
        txtSatuan.setText("");
        txtHargaBeli.setText("");
        txtHargaJual.setText("");
        txtStok.setText("");
        txtStokMinimum.setText("");
        chkStatusAktif.setSelected(true);
        tabelProduk.clearSelection();
    }

    private String ambilPesanError(ExecutionException e) {
        if (e.getCause() != null && e.getCause().getMessage() != null) {
            return e.getCause().getMessage();
        }
        return e.getMessage();
    }

    private static class DataProdukResult {
        private final List<Produk> daftarTampil;
        private final List<Produk> daftarMinimum;

        private DataProdukResult(List<Produk> daftarTampil, List<Produk> daftarMinimum) {
            this.daftarTampil = daftarTampil;
            this.daftarMinimum = daftarMinimum;
        }
    }
}
