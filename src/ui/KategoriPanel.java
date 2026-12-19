package ui;

import model.Kategori;
import service.ProdukService;
import util.Theme;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;
import java.util.concurrent.ExecutionException;

public class KategoriPanel extends JPanel {

    private final ProdukService produkService = new ProdukService();

    private JTextField txtNamaKategori;
    private JTextArea txtDeskripsi;
    private JButton btnTambah;
    private JButton btnUbah;
    private JButton btnHapus;
    private JButton btnReset;
    private JButton btnRefresh;
    private JTable tabelKategori;
    private DefaultTableModel tableModel;

    private int selectedId = -1;

    public KategoriPanel() {
        setLayout(new BorderLayout(10, 10));
        setBackground(Theme.WARNA_PUTIH);
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        add(buatHeader(), BorderLayout.NORTH);
        add(buatKonten(), BorderLayout.CENTER);

        pasangListener();
        muatData();
    }

    private JPanel buatHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Theme.WARNA_PUTIH);
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 2, 0, Theme.WARNA_UTAMA));

        JLabel title = new JLabel("Kelola Kategori Produk");
        title.setFont(Theme.FONT_JUDUL);
        title.setForeground(Theme.WARNA_UTAMA);
        title.setBorder(BorderFactory.createEmptyBorder(0, 0, 8, 0));

        header.add(title, BorderLayout.WEST);
        return header;
    }

    private JPanel buatKonten() {
        JPanel konten = new JPanel(new BorderLayout(10, 10));
        konten.setBackground(Theme.WARNA_PUTIH);

        konten.add(buatFormPanel(), BorderLayout.NORTH);
        konten.add(buatTabelPanel(), BorderLayout.CENTER);

        return konten;
    }

    private JPanel buatFormPanel() {
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(Theme.WARNA_BG_FORM);
        formPanel.setBorder(BorderFactory.createTitledBorder("Form Kategori"));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 8, 6, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.NORTHWEST;

        txtNamaKategori = new JTextField(25);
        txtDeskripsi = new JTextArea(3, 25);
        txtDeskripsi.setLineWrap(true);
        txtDeskripsi.setWrapStyleWord(true);
        JScrollPane scrollDeskripsi = new JScrollPane(txtDeskripsi);

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 0;
        formPanel.add(new JLabel("Nama Kategori"), gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        formPanel.add(txtNamaKategori, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.weightx = 0;
        formPanel.add(new JLabel("Deskripsi"), gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        formPanel.add(scrollDeskripsi, gbc);

        JPanel panelTombol = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        panelTombol.setBackground(Theme.WARNA_BG_FORM);

        btnTambah = buatTombol("Tambah", Theme.WARNA_UTAMA);
        btnUbah = buatTombol("Ubah", Theme.WARNA_TOMBOL_UBAH);
        btnHapus = buatTombol("Hapus", Theme.WARNA_TOMBOL_HAPUS);
        btnReset = buatTombol("Reset", Theme.WARNA_TOMBOL_RESET);
        btnRefresh = buatTombol("Refresh", Theme.WARNA_TOMBOL_REFRESH);

        panelTombol.add(btnTambah);
        panelTombol.add(btnUbah);
        panelTombol.add(btnHapus);
        panelTombol.add(btnReset);
        panelTombol.add(btnRefresh);

        gbc.gridx = 1;
        gbc.gridy = 2;
        formPanel.add(panelTombol, gbc);

        return formPanel;
    }

    private JScrollPane buatTabelPanel() {
        String[] kolom = {"ID", "Nama Kategori", "Deskripsi"};
        tableModel = new DefaultTableModel(kolom, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tabelKategori = new JTable(tableModel);
        tabelKategori.setRowHeight(24);
        tabelKategori.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabelKategori.getColumnModel().getColumn(0).setPreferredWidth(50);
        tabelKategori.getColumnModel().getColumn(1).setPreferredWidth(200);
        tabelKategori.getColumnModel().getColumn(2).setPreferredWidth(380);

        return new JScrollPane(tabelKategori);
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
        btnTambah.addActionListener(e -> prosesTambah());
        btnUbah.addActionListener(e -> prosesUbah());
        btnHapus.addActionListener(e -> prosesHapus());
        btnReset.addActionListener(e -> resetForm());
        btnRefresh.addActionListener(e -> muatData());

        tabelKategori.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                isiFormDariTabel();
            }
        });
    }

    private void setTombolAktif(boolean aktif) {
        btnTambah.setEnabled(aktif);
        btnUbah.setEnabled(aktif);
        btnHapus.setEnabled(aktif);
        btnReset.setEnabled(aktif);
        btnRefresh.setEnabled(aktif);
    }

    private void muatData() {
        setTombolAktif(false);

        SwingWorker<List<Kategori>, Void> worker = new SwingWorker<>() {
            @Override
            protected List<Kategori> doInBackground() throws Exception {
                return produkService.getAllKategori();
            }

            @Override
            protected void done() {
                setTombolAktif(true);
                try {
                    List<Kategori> daftarKategori = get();
                    tableModel.setRowCount(0);

                    for (Kategori kategori : daftarKategori) {
                        String deskripsi = "";
                        if (kategori.getDeskripsi() != null) {
                            deskripsi = kategori.getDeskripsi();
                        }

                        tableModel.addRow(new Object[]{
                            kategori.getIdKategori(),
                            kategori.getNamaKategori(),
                            deskripsi
                        });
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    JOptionPane.showMessageDialog(
                        KategoriPanel.this,
                        "Proses memuat data kategori terganggu.",
                        "Peringatan",
                        JOptionPane.WARNING_MESSAGE
                    );
                } catch (ExecutionException e) {
                    JOptionPane.showMessageDialog(
                        KategoriPanel.this,
                        "Gagal memuat kategori: " + ambilPesanError(e),
                        "Error",
                        JOptionPane.ERROR_MESSAGE
                    );
                }
            }
        };

        worker.execute();
    }

    private void prosesTambah() {
        String nama = txtNamaKategori.getText().trim();
        String deskripsi = txtDeskripsi.getText().trim();

        if (nama.isEmpty()) {
            JOptionPane.showMessageDialog(
                this,
                "Nama kategori harus diisi.",
                "Peringatan",
                JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        Kategori kategori = new Kategori(0, nama, deskripsi);
        setTombolAktif(false);

        SwingWorker<Boolean, Void> worker = new SwingWorker<>() {
            @Override
            protected Boolean doInBackground() throws Exception {
                return produkService.tambahKategori(kategori);
            }

            @Override
            protected void done() {
                setTombolAktif(true);
                try {
                    if (get()) {
                        JOptionPane.showMessageDialog(
                            KategoriPanel.this,
                            "Kategori berhasil ditambahkan.",
                            "Sukses",
                            JOptionPane.INFORMATION_MESSAGE
                        );
                        resetForm();
                        muatData();
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    JOptionPane.showMessageDialog(
                        KategoriPanel.this,
                        "Proses tambah kategori terganggu.",
                        "Peringatan",
                        JOptionPane.WARNING_MESSAGE
                    );
                } catch (ExecutionException e) {
                    JOptionPane.showMessageDialog(
                        KategoriPanel.this,
                        "Gagal menambahkan kategori: " + ambilPesanError(e),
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
                "Pilih kategori yang ingin diubah dari tabel.",
                "Peringatan",
                JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        String nama = txtNamaKategori.getText().trim();
        String deskripsi = txtDeskripsi.getText().trim();

        if (nama.isEmpty()) {
            JOptionPane.showMessageDialog(
                this,
                "Nama kategori harus diisi.",
                "Peringatan",
                JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        Kategori kategori = new Kategori(selectedId, nama, deskripsi);
        setTombolAktif(false);

        SwingWorker<Boolean, Void> worker = new SwingWorker<>() {
            @Override
            protected Boolean doInBackground() throws Exception {
                return produkService.ubahKategori(kategori);
            }

            @Override
            protected void done() {
                setTombolAktif(true);
                try {
                    if (get()) {
                        JOptionPane.showMessageDialog(
                            KategoriPanel.this,
                            "Kategori berhasil diperbarui.",
                            "Sukses",
                            JOptionPane.INFORMATION_MESSAGE
                        );
                        resetForm();
                        muatData();
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    JOptionPane.showMessageDialog(
                        KategoriPanel.this,
                        "Proses ubah kategori terganggu.",
                        "Peringatan",
                        JOptionPane.WARNING_MESSAGE
                    );
                } catch (ExecutionException e) {
                    JOptionPane.showMessageDialog(
                        KategoriPanel.this,
                        "Gagal mengubah kategori: " + ambilPesanError(e),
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
                "Pilih kategori yang ingin dihapus dari tabel.",
                "Peringatan",
                JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        int konfirmasi = JOptionPane.showConfirmDialog(
            this,
            "Yakin ingin menghapus kategori ini?",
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
                return produkService.hapusKategori(idHapus);
            }

            @Override
            protected void done() {
                setTombolAktif(true);
                try {
                    if (get()) {
                        JOptionPane.showMessageDialog(
                            KategoriPanel.this,
                            "Kategori berhasil dihapus.",
                            "Sukses",
                            JOptionPane.INFORMATION_MESSAGE
                        );
                        resetForm();
                        muatData();
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    JOptionPane.showMessageDialog(
                        KategoriPanel.this,
                        "Proses hapus kategori terganggu.",
                        "Peringatan",
                        JOptionPane.WARNING_MESSAGE
                    );
                } catch (ExecutionException e) {
                    Throwable cause = e.getCause();
                    if (cause instanceof SQLException) {
                        JOptionPane.showMessageDialog(
                            KategoriPanel.this,
                            "Kategori tidak dapat dihapus karena masih digunakan oleh data produk.\nDetail: " + cause.getMessage(),
                            "Gagal Hapus",
                            JOptionPane.WARNING_MESSAGE
                        );
                    } else {
                        JOptionPane.showMessageDialog(
                            KategoriPanel.this,
                            "Gagal menghapus kategori: " + ambilPesanError(e),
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
        int row = tabelKategori.getSelectedRow();
        if (row < 0) {
            return;
        }

        selectedId = (int) tableModel.getValueAt(row, 0);
        txtNamaKategori.setText(String.valueOf(tableModel.getValueAt(row, 1)));
        txtDeskripsi.setText(String.valueOf(tableModel.getValueAt(row, 2)));
    }

    private void resetForm() {
        selectedId = -1;
        txtNamaKategori.setText("");
        txtDeskripsi.setText("");
        tabelKategori.clearSelection();
    }

    private String ambilPesanError(ExecutionException e) {
        if (e.getCause() != null && e.getCause().getMessage() != null) {
            return e.getCause().getMessage();
        }
        return e.getMessage();
    }
}
