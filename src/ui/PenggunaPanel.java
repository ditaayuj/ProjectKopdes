package ui;

import dao.PenggunaDAO;
import model.Pengguna;
import service.AuthService;
import util.Theme;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;
import java.util.concurrent.ExecutionException;

public class PenggunaPanel extends JPanel {

    private final PenggunaDAO penggunaDAO = new PenggunaDAO();
    private final AuthService authService = new AuthService();

    private JTextField namaField;
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JComboBox<String> roleCombo;

    private JTable penggunaTable;
    private DefaultTableModel tableModel;

    private JButton tambahButton;
    private JButton ubahButton;
    private JButton hapusButton;
    private JButton bersihkanButton;

    private List<Pengguna> daftarPengguna;
    private int idPenggunaTerpilih = 0;

    public PenggunaPanel() {
        setLayout(new BorderLayout(12, 12));
        setBackground(Theme.WARNA_BG_FORM);
        setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));

        initComponents();
        muatDataPengguna();
    }

    private void initComponents() {
        JLabel title = new JLabel("Manajemen Pengguna");
        title.setFont(Theme.FONT_JUDUL);
        title.setForeground(Theme.WARNA_UTAMA);

        add(title, BorderLayout.NORTH);

        JPanel formPanel = new JPanel(new GridLayout(4, 2, 10, 8));
        formPanel.setBorder(BorderFactory.createTitledBorder("Form Pengguna"));
        formPanel.setBackground(Theme.WARNA_PUTIH);

        namaField = new JTextField();
        usernameField = new JTextField();
        passwordField = new JPasswordField();

        roleCombo = new JComboBox<>(new String[]{
                "Admin",
                "Kasir",
                "Petugas Gudang",
                "Manajer"
        });

        formPanel.add(new JLabel("Nama"));
        formPanel.add(namaField);

        formPanel.add(new JLabel("Username"));
        formPanel.add(usernameField);

        formPanel.add(new JLabel("Password"));
        formPanel.add(passwordField);

        formPanel.add(new JLabel("Role"));
        formPanel.add(roleCombo);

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
                "Nama",
                "Username",
                "Role"
        };

        tableModel = new DefaultTableModel(kolom, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        penggunaTable = new JTable(tableModel);
        Theme.styleTable(penggunaTable);
        penggunaTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JScrollPane scrollPane = new JScrollPane(penggunaTable);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Daftar Pengguna"));
        scrollPane.getViewport().setBackground(Theme.WARNA_PUTIH);

        JPanel centerPanel = new JPanel(new BorderLayout(12, 12));
        centerPanel.setBackground(Theme.WARNA_BG_FORM);
        centerPanel.add(topPanel, BorderLayout.NORTH);
        centerPanel.add(scrollPane, BorderLayout.CENTER);

        add(centerPanel, BorderLayout.CENTER);

        tambahButton.addActionListener(e -> tambahPengguna());
        ubahButton.addActionListener(e -> ubahPengguna());
        hapusButton.addActionListener(e -> hapusPengguna());
        bersihkanButton.addActionListener(e -> bersihkanForm());

        penggunaTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                pilihPengguna();
            }
        });
    }

    private void muatDataPengguna() {
        setTombolAktif(false);

        SwingWorker<List<Pengguna>, Void> worker = new SwingWorker<>() {

            @Override
            protected List<Pengguna> doInBackground() throws Exception {
                return penggunaDAO.getAll();
            }

            @Override
            protected void done() {
                try {
                    daftarPengguna = get();
                    tableModel.setRowCount(0);

                    for (Pengguna pengguna : daftarPengguna) {
                        tableModel.addRow(new Object[]{
                                pengguna.getIdPengguna(),
                                pengguna.getNama(),
                                pengguna.getUsername(),
                                pengguna.getRole()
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

    private void tambahPengguna() {
        String nama = namaField.getText().trim();
        String username = usernameField.getText().trim();
        String password = ambilPassword();
        String role = (String) roleCombo.getSelectedItem();

        if (nama.isEmpty() || username.isEmpty() || password.isEmpty()) {
            Theme.tampilPesan(
                    this,
                    "Nama, username, dan password harus diisi.",
                    "Peringatan",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        if (nama.length() > 100 || username.length() > 50) {
            Theme.tampilPesan(
                    this,
                    "Nama atau username melebihi batas karakter.",
                    "Peringatan",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        String passwordHash = authService.hashPassword(password);

        Pengguna pengguna = new Pengguna(
                0,
                nama,
                username,
                passwordHash,
                role
        );

        jalankanAksi(
                () -> penggunaDAO.insert(pengguna),
                "Pengguna berhasil ditambahkan."
        );
    }

    private void ubahPengguna() {
        if (idPenggunaTerpilih == 0) {
            Theme.tampilPesan(
                    this,
                    "Pilih pengguna yang ingin diubah.",
                    "Peringatan",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        String nama = namaField.getText().trim();
        String username = usernameField.getText().trim();
        String password = ambilPassword();
        String role = (String) roleCombo.getSelectedItem();

        if (nama.isEmpty() || username.isEmpty()) {
            Theme.tampilPesan(
                    this,
                    "Nama dan username harus diisi.",
                    "Peringatan",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        if (nama.length() > 100 || username.length() > 50) {
            Theme.tampilPesan(
                    this,
                    "Nama atau username melebihi batas karakter.",
                    "Peringatan",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        Pengguna pengguna = new Pengguna(
                idPenggunaTerpilih,
                nama,
                username,
                "",
                role
        );

        jalankanAksi(() -> {
            boolean berhasil = penggunaDAO.update(pengguna);

            if (berhasil && !password.isEmpty()) {
                if (password.length() > 100) {
                    throw new IllegalArgumentException(
                            "Password terlalu panjang."
                    );
                }

                String passwordHash = authService.hashPassword(password);

                return penggunaDAO.updatePassword(
                        idPenggunaTerpilih,
                        passwordHash
                );
            }

            return berhasil;
        }, "Data pengguna berhasil diubah.");
    }

    private void hapusPengguna() {
        if (idPenggunaTerpilih == 0) {
            Theme.tampilPesan(
                    this,
                    "Pilih pengguna yang ingin dihapus.",
                    "Peringatan",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        if (Theme.tampilKonfirmasi(this, "Apakah kamu yakin ingin menghapus pengguna ini?", "Konfirmasi Hapus")) {
            int id = idPenggunaTerpilih;

            jalankanAksi(
                    () -> penggunaDAO.delete(id),
                    "Pengguna berhasil dihapus."
            );
        }
    }

    private String ambilPassword() {
        char[] karakter = passwordField.getPassword();
        String password = new String(karakter);
        java.util.Arrays.fill(karakter, '\0');
        return password;
    }

    private void pilihPengguna() {
        int row = penggunaTable.getSelectedRow();

        if (row < 0 || daftarPengguna == null) {
            return;
        }

        int modelRow = penggunaTable.convertRowIndexToModel(row);
        Pengguna pengguna = daftarPengguna.get(modelRow);

        idPenggunaTerpilih = pengguna.getIdPengguna();

        namaField.setText(pengguna.getNama());
        usernameField.setText(pengguna.getUsername());
        passwordField.setText("");
        roleCombo.setSelectedItem(pengguna.getRole());
    }

    private void bersihkanForm() {
        idPenggunaTerpilih = 0;

        namaField.setText("");
        usernameField.setText("");
        passwordField.setText("");
        roleCombo.setSelectedIndex(0);

        penggunaTable.clearSelection();
    }

    private void jalankanAksi(OperasiPengguna operasi, String pesanBerhasil) {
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
                                PenggunaPanel.this,
                                pesanBerhasil,
                                "Berhasil",
                                JOptionPane.INFORMATION_MESSAGE
                        );

                        bersihkanForm();
                        muatDataPengguna();

                    } else {
                        Theme.tampilPesan(
                                PenggunaPanel.this,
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

    private interface OperasiPengguna {
        boolean jalankan() throws Exception;
    }
}