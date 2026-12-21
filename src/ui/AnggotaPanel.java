package ui;

import model.Anggota;
import service.AnggotaService;
import util.Theme;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;
import java.util.concurrent.ExecutionException;

public class AnggotaPanel extends JPanel {

    private final AnggotaService anggotaService = new AnggotaService();

    private JTextField noAnggotaField;
    private JTextField namaField;
    private JTextField teleponField;
    private JTextField alamatField;

    private JTable anggotaTable;
    private DefaultTableModel tableModel;

    private JButton tambahButton;
    private JButton ubahButton;
    private JButton hapusButton;
    private JButton bersihkanButton;

    private List<Anggota> daftarAnggota;
    private int idAnggotaTerpilih = 0;

    public AnggotaPanel() {
        setLayout(new BorderLayout(12, 12));
        setBackground(Theme.WARNA_BG_FORM);
        setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));

        initComponents();
        muatDataAnggota();
    }

    private void initComponents() {
        JLabel title = new JLabel("Data Anggota Koperasi");
        title.setFont(Theme.FONT_JUDUL);
        title.setForeground(Theme.WARNA_UTAMA);

        add(title, BorderLayout.NORTH);

        JPanel formPanel = new JPanel(new GridLayout(4, 2, 10, 8));
        formPanel.setBorder(BorderFactory.createTitledBorder("Form Anggota"));
        formPanel.setBackground(Theme.WARNA_PUTIH);

        noAnggotaField = new JTextField();
        namaField = new JTextField();
        teleponField = new JTextField();
        alamatField = new JTextField();

        formPanel.add(new JLabel("Nomor Anggota"));
        formPanel.add(noAnggotaField);

        formPanel.add(new JLabel("Nama"));
        formPanel.add(namaField);

        formPanel.add(new JLabel("Nomor Telepon"));
        formPanel.add(teleponField);

        formPanel.add(new JLabel("Alamat"));
        formPanel.add(alamatField);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        buttonPanel.setBackground(Theme.WARNA_PUTIH);

        tambahButton = new JButton("Tambah");
        ubahButton = new JButton("Ubah");
        hapusButton = new JButton("Hapus");
        bersihkanButton = new JButton("Bersihkan");

        Theme.styleButton(tambahButton, Theme.WARNA_UTAMA, Theme.WARNA_PUTIH);
        Theme.styleButton(ubahButton, Theme.WARNA_TOMBOL_UBAH, Theme.WARNA_PUTIH);
        Theme.styleButton(hapusButton, Theme.WARNA_TOMBOL_HAPUS, Theme.WARNA_PUTIH);
        Theme.styleButton(bersihkanButton, Theme.WARNA_TOMBOL_RESET, Theme.WARNA_PUTIH);

        buttonPanel.add(tambahButton);
        buttonPanel.add(ubahButton);
        buttonPanel.add(hapusButton);
        buttonPanel.add(bersihkanButton);

        JPanel topPanel = Theme.createCardPanel(10);
        topPanel.setLayout(new BorderLayout(8, 8));
        topPanel.add(formPanel, BorderLayout.CENTER);
        topPanel.add(buttonPanel, BorderLayout.SOUTH);

        String[] kolom = {
                "ID",
                "Nomor Anggota",
                "Nama",
                "Nomor Telepon",
                "Alamat"
        };

        tableModel = new DefaultTableModel(kolom, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        anggotaTable = new JTable(tableModel);
        Theme.styleTable(anggotaTable);
        anggotaTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JScrollPane scrollPane = new JScrollPane(anggotaTable);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Daftar Anggota"));
        scrollPane.getViewport().setBackground(Theme.WARNA_PUTIH);

        JPanel centerPanel = new JPanel(new BorderLayout(12, 12));
        centerPanel.setBackground(Theme.WARNA_BG_FORM);
        centerPanel.add(topPanel, BorderLayout.NORTH);
        centerPanel.add(scrollPane, BorderLayout.CENTER);

        add(centerPanel, BorderLayout.CENTER);

        tambahButton.addActionListener(e -> tambahAnggota());
        ubahButton.addActionListener(e -> ubahAnggota());
        hapusButton.addActionListener(e -> hapusAnggota());
        bersihkanButton.addActionListener(e -> bersihkanForm());

        anggotaTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                pilihAnggota();
            }
        });
    }

    private void muatDataAnggota() {
        setTombolAktif(false);

        SwingWorker<List<Anggota>, Void> worker = new SwingWorker<>() {

            @Override
            protected List<Anggota> doInBackground() throws Exception {
                return anggotaService.getAll();
            }

            @Override
            protected void done() {
                try {
                    daftarAnggota = get();
                    tableModel.setRowCount(0);

                    for (Anggota anggota : daftarAnggota) {
                        tableModel.addRow(new Object[]{
                                anggota.getIdAnggota(),
                                anggota.getNoAnggota(),
                                anggota.getNama(),
                                anggota.getNoTelepon(),
                                anggota.getAlamat()
                        });
                    }

                } catch (Exception ex) {
                    tampilkanError(ex);
                } finally {
                    setTombolAktif(true);
                }
            }
        };

        worker.execute();
    }

    private void tambahAnggota() {
        Anggota anggota;

        try {
            anggota = ambilDataForm(0);
        } catch (Exception ex) {
            Theme.tampilPesan(
                    this,
                    ex.getMessage(),
                    "Peringatan",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        jalankanAksi(() -> anggotaService.tambahAnggota(anggota),
                "Anggota berhasil ditambahkan.");
    }

    private void ubahAnggota() {
        if (idAnggotaTerpilih == 0) {
            Theme.tampilPesan(
                    this,
                    "Pilih anggota yang ingin diubah.",
                    "Peringatan",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        Anggota anggota;

        try {
            anggota = ambilDataForm(idAnggotaTerpilih);
        } catch (Exception ex) {
            Theme.tampilPesan(
                    this,
                    ex.getMessage(),
                    "Peringatan",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        jalankanAksi(() -> anggotaService.ubahAnggota(anggota),
                "Data anggota berhasil diubah.");
    }

    private void hapusAnggota() {
        if (idAnggotaTerpilih == 0) {
            Theme.tampilPesan(
                    this,
                    "Pilih anggota yang ingin dihapus.",
                    "Peringatan",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        if (Theme.tampilKonfirmasi(this, "Apakah kamu yakin ingin menghapus anggota ini?", "Konfirmasi Hapus")) {
            int id = idAnggotaTerpilih;

            jalankanAksi(() -> anggotaService.hapusAnggota(id),
                    "Anggota berhasil dihapus.");
        }
    }

    private Anggota ambilDataForm(int id) {
        String noAnggota = noAnggotaField.getText().trim();
        String nama = namaField.getText().trim();
        String telepon = teleponField.getText().trim();
        String alamat = alamatField.getText().trim();

        if (noAnggota.isEmpty() || nama.isEmpty()) {
            throw new IllegalArgumentException(
                    "Nomor anggota dan nama harus diisi."
            );
        }

        return new Anggota(
                id,
                noAnggota,
                nama,
                telepon.isEmpty() ? null : telepon,
                alamat.isEmpty() ? null : alamat
        );
    }

    private void pilihAnggota() {
        int row = anggotaTable.getSelectedRow();

        if (row < 0 || daftarAnggota == null) {
            return;
        }

        int modelRow = anggotaTable.convertRowIndexToModel(row);
        Anggota anggota = daftarAnggota.get(modelRow);

        idAnggotaTerpilih = anggota.getIdAnggota();

        noAnggotaField.setText(anggota.getNoAnggota());
        namaField.setText(anggota.getNama());
        teleponField.setText(
                anggota.getNoTelepon() != null ? anggota.getNoTelepon() : ""
        );
        alamatField.setText(
                anggota.getAlamat() != null ? anggota.getAlamat() : ""
        );
    }

    private void bersihkanForm() {
        idAnggotaTerpilih = 0;

        noAnggotaField.setText("");
        namaField.setText("");
        teleponField.setText("");
        alamatField.setText("");

        anggotaTable.clearSelection();
    }

    private void jalankanAksi(OperasiAnggota operasi, String pesanBerhasil) {
        setTombolAktif(false);

        SwingWorker<Boolean, Void> worker = new SwingWorker<>() {

            @Override
            protected Boolean doInBackground() throws Exception {
                return operasi.jalankan();
            }

            @Override
            protected void done() {
                try {
                    if (get()) {
                        Theme.tampilPesan(
                                AnggotaPanel.this,
                                pesanBerhasil,
                                "Berhasil",
                                JOptionPane.INFORMATION_MESSAGE
                        );

                        bersihkanForm();
                        muatDataAnggota();
                    } else {
                        Theme.tampilPesan(
                                AnggotaPanel.this,
                                "Operasi gagal dilakukan.",
                                "Peringatan",
                                JOptionPane.WARNING_MESSAGE
                        );

                        setTombolAktif(true);
                    }

                } catch (Exception ex) {
                    tampilkanError(ex);
                    setTombolAktif(true);
                }
            }
        };

        worker.execute();
    }

    private void setTombolAktif(boolean aktif) {
        tambahButton.setEnabled(aktif);
        ubahButton.setEnabled(aktif);
        hapusButton.setEnabled(aktif);
        bersihkanButton.setEnabled(aktif);
    }

    private void tampilkanError(Exception ex) {
        Throwable penyebab = ex;

        if (ex instanceof ExecutionException && ex.getCause() != null) {
            penyebab = ex.getCause();
        }

        Theme.tampilPesan(
                this,
                penyebab.getMessage(),
                "Error",
                JOptionPane.ERROR_MESSAGE
        );
    }

    private interface OperasiAnggota {
        boolean jalankan() throws Exception;
    }
}