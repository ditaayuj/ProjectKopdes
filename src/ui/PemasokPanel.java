package ui;

import model.Pemasok;
import service.PenerimaanService;
import util.Theme;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;
import java.util.concurrent.ExecutionException;

public class PemasokPanel extends JPanel {

    private final PenerimaanService penerimaanService = new PenerimaanService();

    private JTextField txtNamaPemasok;
    private JTextField txtNoTelepon;
    private JTextArea txtAlamat;
    private JButton btnTambah;
    private JButton btnUbah;
    private JButton btnHapus;
    private JButton btnReset;
    private JButton btnRefresh;
    private JTable tabelPemasok;
    private DefaultTableModel tableModel;

    private int selectedId = -1;

    public PemasokPanel() {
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

        JLabel title = new JLabel("Kelola Data Pemasok");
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
        formPanel.setBorder(BorderFactory.createTitledBorder("Form Pemasok"));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 8, 6, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.NORTHWEST;

        txtNamaPemasok = new JTextField(25);
        txtNoTelepon = new JTextField(20);
        txtAlamat = new JTextArea(3, 25);
        txtAlamat.setLineWrap(true);
        txtAlamat.setWrapStyleWord(true);
        JScrollPane scrollAlamat = new JScrollPane(txtAlamat);

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 0;
        formPanel.add(new JLabel("Nama Pemasok"), gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        formPanel.add(txtNamaPemasok, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.weightx = 0;
        formPanel.add(new JLabel("No. Telepon"), gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        formPanel.add(txtNoTelepon, gbc);

        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.weightx = 0;
        formPanel.add(new JLabel("Alamat"), gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        formPanel.add(scrollAlamat, gbc);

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
        gbc.gridy = 3;
        formPanel.add(panelTombol, gbc);

        return formPanel;
    }

    private JScrollPane buatTabelPanel() {
        String[] kolom = {"ID", "Nama Pemasok", "No. Telepon", "Alamat"};
        tableModel = new DefaultTableModel(kolom, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tabelPemasok = new JTable(tableModel);
        tabelPemasok.setRowHeight(24);
        tabelPemasok.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabelPemasok.getColumnModel().getColumn(0).setPreferredWidth(50);
        tabelPemasok.getColumnModel().getColumn(1).setPreferredWidth(200);
        tabelPemasok.getColumnModel().getColumn(2).setPreferredWidth(130);
        tabelPemasok.getColumnModel().getColumn(3).setPreferredWidth(260);

        return new JScrollPane(tabelPemasok);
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

        tabelPemasok.getSelectionModel().addListSelectionListener(e -> {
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

        SwingWorker<List<Pemasok>, Void> worker = new SwingWorker<>() {
            @Override
            protected List<Pemasok> doInBackground() throws Exception {
                return penerimaanService.getAllPemasok();
            }

            @Override
            protected void done() {
                setTombolAktif(true);
                try {
                    List<Pemasok> daftarPemasok = get();
                    tableModel.setRowCount(0);

                    for (Pemasok pemasok : daftarPemasok) {
                        String noTelepon = "";
                        if (pemasok.getNoTelepon() != null) {
                            noTelepon = pemasok.getNoTelepon();
                        }
                        String alamat = "";
                        if (pemasok.getAlamat() != null) {
                            alamat = pemasok.getAlamat();
                        }

                        tableModel.addRow(new Object[]{
                            pemasok.getIdPemasok(),
                            pemasok.getNamaPemasok(),
                            noTelepon,
                            alamat
                        });
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    JOptionPane.showMessageDialog(
                        PemasokPanel.this,
                        "Proses memuat data pemasok terganggu.",
                        "Peringatan",
                        JOptionPane.WARNING_MESSAGE
                    );
                } catch (ExecutionException e) {
                    JOptionPane.showMessageDialog(
                        PemasokPanel.this,
                        "Gagal memuat pemasok: " + ambilPesanError(e),
                        "Error",
                        JOptionPane.ERROR_MESSAGE
                    );
                }
            }
        };

        worker.execute();
    }

    private void prosesTambah() {
        String nama = txtNamaPemasok.getText().trim();
        String noTelepon = txtNoTelepon.getText().trim();
        String alamat = txtAlamat.getText().trim();

        if (nama.isEmpty()) {
            JOptionPane.showMessageDialog(
                this,
                "Nama pemasok harus diisi.",
                "Peringatan",
                JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        Pemasok pemasok = new Pemasok(0, nama, alamat, noTelepon);
        setTombolAktif(false);

        SwingWorker<Boolean, Void> worker = new SwingWorker<>() {
            @Override
            protected Boolean doInBackground() throws Exception {
                return penerimaanService.tambahPemasok(pemasok);
            }

            @Override
            protected void done() {
                setTombolAktif(true);
                try {
                    if (get()) {
                        JOptionPane.showMessageDialog(
                            PemasokPanel.this,
                            "Data pemasok berhasil ditambahkan.",
                            "Sukses",
                            JOptionPane.INFORMATION_MESSAGE
                        );
                        resetForm();
                        muatData();
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    JOptionPane.showMessageDialog(
                        PemasokPanel.this,
                        "Proses tambah pemasok terganggu.",
                        "Peringatan",
                        JOptionPane.WARNING_MESSAGE
                    );
                } catch (ExecutionException e) {
                    JOptionPane.showMessageDialog(
                        PemasokPanel.this,
                        "Gagal menambahkan pemasok: " + ambilPesanError(e),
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
                "Pilih pemasok yang ingin diubah dari tabel.",
                "Peringatan",
                JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        String nama = txtNamaPemasok.getText().trim();
        String noTelepon = txtNoTelepon.getText().trim();
        String alamat = txtAlamat.getText().trim();

        if (nama.isEmpty()) {
            JOptionPane.showMessageDialog(
                this,
                "Nama pemasok harus diisi.",
                "Peringatan",
                JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        Pemasok pemasok = new Pemasok(selectedId, nama, alamat, noTelepon);
        setTombolAktif(false);

        SwingWorker<Boolean, Void> worker = new SwingWorker<>() {
            @Override
            protected Boolean doInBackground() throws Exception {
                return penerimaanService.ubahPemasok(pemasok);
            }

            @Override
            protected void done() {
                setTombolAktif(true);
                try {
                    if (get()) {
                        JOptionPane.showMessageDialog(
                            PemasokPanel.this,
                            "Data pemasok berhasil diperbarui.",
                            "Sukses",
                            JOptionPane.INFORMATION_MESSAGE
                        );
                        resetForm();
                        muatData();
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    JOptionPane.showMessageDialog(
                        PemasokPanel.this,
                        "Proses ubah pemasok terganggu.",
                        "Peringatan",
                        JOptionPane.WARNING_MESSAGE
                    );
                } catch (ExecutionException e) {
                    JOptionPane.showMessageDialog(
                        PemasokPanel.this,
                        "Gagal mengubah pemasok: " + ambilPesanError(e),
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
                "Pilih pemasok yang ingin dihapus dari tabel.",
                "Peringatan",
                JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        int konfirmasi = JOptionPane.showConfirmDialog(
            this,
            "Yakin ingin menghapus data pemasok ini?",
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
                return penerimaanService.hapusPemasok(idHapus);
            }

            @Override
            protected void done() {
                setTombolAktif(true);
                try {
                    if (get()) {
                        JOptionPane.showMessageDialog(
                            PemasokPanel.this,
                            "Data pemasok berhasil dihapus.",
                            "Sukses",
                            JOptionPane.INFORMATION_MESSAGE
                        );
                        resetForm();
                        muatData();
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    JOptionPane.showMessageDialog(
                        PemasokPanel.this,
                        "Proses hapus pemasok terganggu.",
                        "Peringatan",
                        JOptionPane.WARNING_MESSAGE
                    );
                } catch (ExecutionException e) {
                    Throwable cause = e.getCause();
                    if (cause instanceof SQLException) {
                        JOptionPane.showMessageDialog(
                            PemasokPanel.this,
                            "Pemasok tidak dapat dihapus karena sudah tercatat pada riwayat penerimaan barang.\nDetail: " + cause.getMessage(),
                            "Gagal Hapus",
                            JOptionPane.WARNING_MESSAGE
                        );
                    } else {
                        JOptionPane.showMessageDialog(
                            PemasokPanel.this,
                            "Gagal menghapus pemasok: " + ambilPesanError(e),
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
        int row = tabelPemasok.getSelectedRow();
        if (row < 0) {
            return;
        }

        selectedId = (int) tableModel.getValueAt(row, 0);
        txtNamaPemasok.setText(String.valueOf(tableModel.getValueAt(row, 1)));
        txtNoTelepon.setText(String.valueOf(tableModel.getValueAt(row, 2)));
        txtAlamat.setText(String.valueOf(tableModel.getValueAt(row, 3)));
    }

    private void resetForm() {
        selectedId = -1;
        txtNamaPemasok.setText("");
        txtNoTelepon.setText("");
        txtAlamat.setText("");
        tabelPemasok.clearSelection();
    }

    private String ambilPesanError(ExecutionException e) {
        if (e.getCause() != null && e.getCause().getMessage() != null) {
            return e.getCause().getMessage();
        }
        return e.getMessage();
    }
}
