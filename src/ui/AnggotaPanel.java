package ui;

import model.Anggota;
import service.AnggotaService;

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
        setLayout(new BorderLayout(10, 10));
        setBackground(Color.WHITE);
        setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));

        initComponents();
        muatDataAnggota();
    }

    private void initComponents() {
        JLabel title = new JLabel("Data Anggota Koperasi");
        title.setFont(new Font("Arial", Font.BOLD, 20));
        title.setForeground(new Color(35, 75, 55));

        add(title, BorderLayout.NORTH);

        JPanel formPanel = new JPanel(new GridLayout(4, 2, 10, 8));
        formPanel.setBorder(BorderFactory.createTitledBorder("Form Anggota"));
        formPanel.setBackground(Color.WHITE);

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

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        buttonPanel.setBackground(Color.WHITE);

        tambahButton = new JButton("Tambah");
        ubahButton = new JButton("Ubah");
        hapusButton = new JButton("Hapus");
        bersihkanButton = new JButton("Bersihkan");

        buttonPanel.add(tambahButton);
        buttonPanel.add(ubahButton);
        buttonPanel.add(hapusButton);
        buttonPanel.add(bersihkanButton);

        JPanel topPanel = new JPanel(new BorderLayout(5, 5));
        topPanel.setBackground(Color.WHITE);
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
        anggotaTable.setRowHeight(25);
        anggotaTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JScrollPane scrollPane = new JScrollPane(anggotaTable);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Daftar Anggota"));

        add(topPanel, BorderLayout.CENTER);
        add(scrollPane, BorderLayout.SOUTH);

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
            JOptionPane.showMessageDialog(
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
            JOptionPane.showMessageDialog(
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
            JOptionPane.showMessageDialog(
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
            JOptionPane.showMessageDialog(
                    this,
                    "Pilih anggota yang ingin dihapus.",
                    "Peringatan",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        int pilihan = JOptionPane.showConfirmDialog(
                this,
                "Apakah kamu yakin ingin menghapus anggota ini?",
                "Konfirmasi Hapus",
                JOptionPane.YES_NO_OPTION
        );

        if (pilihan == JOptionPane.YES_OPTION) {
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
                        JOptionPane.showMessageDialog(
                                AnggotaPanel.this,
                                pesanBerhasil,
                                "Berhasil",
                                JOptionPane.INFORMATION_MESSAGE
                        );

                        bersihkanForm();
                        muatDataAnggota();
                    } else {
                        JOptionPane.showMessageDialog(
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

        JOptionPane.showMessageDialog(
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