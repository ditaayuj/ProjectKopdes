package ui;

import dao.PenggunaDAO;
import model.Pengguna;
import service.AuthService;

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
        setLayout(new BorderLayout(10, 10));
        setBackground(Color.WHITE);
        setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));

        initComponents();
        muatDataPengguna();
    }

    private void initComponents() {
        JLabel title = new JLabel("Manajemen Pengguna");
        title.setFont(new Font("Arial", Font.BOLD, 20));
        title.setForeground(new Color(35, 75, 55));

        add(title, BorderLayout.NORTH);

        JPanel formPanel = new JPanel(new GridLayout(4, 2, 10, 8));
        formPanel.setBorder(BorderFactory.createTitledBorder("Form Pengguna"));
        formPanel.setBackground(Color.WHITE);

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
        penggunaTable.setRowHeight(25);
        penggunaTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JScrollPane scrollPane = new JScrollPane(penggunaTable);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Daftar Pengguna"));

        JPanel centerPanel = new JPanel(new BorderLayout(10, 10));
        centerPanel.setBackground(Color.WHITE);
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
            JOptionPane.showMessageDialog(
                    this,
                    "Nama, username, dan password harus diisi.",
                    "Peringatan",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        if (nama.length() > 100 || username.length() > 50) {
            JOptionPane.showMessageDialog(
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
            JOptionPane.showMessageDialog(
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
            JOptionPane.showMessageDialog(
                    this,
                    "Nama dan username harus diisi.",
                    "Peringatan",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        if (nama.length() > 100 || username.length() > 50) {
            JOptionPane.showMessageDialog(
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
            JOptionPane.showMessageDialog(
                    this,
                    "Pilih pengguna yang ingin dihapus.",
                    "Peringatan",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        int pilihan = JOptionPane.showConfirmDialog(
                this,
                "Apakah kamu yakin ingin menghapus pengguna ini?",
                "Konfirmasi Hapus",
                JOptionPane.YES_NO_OPTION
        );

        if (pilihan == JOptionPane.YES_OPTION) {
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
                        JOptionPane.showMessageDialog(
                                PenggunaPanel.this,
                                pesanBerhasil,
                                "Berhasil",
                                JOptionPane.INFORMATION_MESSAGE
                        );

                        bersihkanForm();
                        muatDataPengguna();

                    } else {
                        JOptionPane.showMessageDialog(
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

        JOptionPane.showMessageDialog(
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