package ui;

import model.Pengguna;
import service.AuthService;
import util.Theme;

import javax.swing.*;
import java.awt.*;
import java.util.Arrays;
import java.util.concurrent.ExecutionException;

public class LoginFrame extends JFrame {

    private final AuthService authService = new AuthService();

    private JTextField usernameField;
    private JPasswordField passwordField;
    private JButton loginButton;

    public LoginFrame() {
        setTitle("KopDesMart - Login");
        setSize(460, 480);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel root = new JPanel(new GridBagLayout());
        root.setBackground(Theme.WARNA_BG_FORM);

        JPanel card = Theme.createCardPanel(28);
        card.setLayout(new GridBagLayout());
        card.setPreferredSize(new Dimension(360, 380));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 4, 6, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0;
        gbc.weightx = 1.0;

        // Logo KopDes (jika sudah ada di assets/logo_kopdes.png)
        ImageIcon logo = Theme.loadIcon("assets/logo_kopdes.png", 88, 64);
        if (logo != null) {
            JLabel logoLabel = new JLabel(logo, SwingConstants.CENTER);
            gbc.gridy = 0;
            card.add(logoLabel, gbc);
        }

        JLabel title = new JLabel("KopDesMart", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));
        title.setForeground(Theme.WARNA_UTAMA);
        gbc.gridy = 1;
        card.add(title, gbc);

        JLabel subtitle = new JLabel("Gerai Sembako Koperasi Merah Putih", SwingConstants.CENTER);
        subtitle.setFont(Theme.FONT_BIASA);
        subtitle.setForeground(Theme.WARNA_TEKS_REDUP);
        gbc.gridy = 2;
        gbc.insets = new Insets(0, 4, 18, 4);
        card.add(subtitle, gbc);

        gbc.insets = new Insets(4, 4, 4, 4);
        JLabel userLabel = new JLabel("Username");
        userLabel.setFont(Theme.FONT_LABEL_BOLD);
        userLabel.setForeground(Theme.WARNA_TEKS);
        gbc.gridy = 3;
        card.add(userLabel, gbc);

        usernameField = new JTextField(20);
        usernameField.setFont(Theme.FONT_BIASA);
        usernameField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.WARNA_BORDER),
                BorderFactory.createEmptyBorder(8, 10, 8, 10)
        ));
        gbc.gridy = 4;
        card.add(usernameField, gbc);

        JLabel passLabel = new JLabel("Password");
        passLabel.setFont(Theme.FONT_LABEL_BOLD);
        passLabel.setForeground(Theme.WARNA_TEKS);
        gbc.gridy = 5;
        gbc.insets = new Insets(10, 4, 4, 4);
        card.add(passLabel, gbc);

        passwordField = new JPasswordField(20);
        passwordField.setFont(Theme.FONT_BIASA);
        passwordField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.WARNA_BORDER),
                BorderFactory.createEmptyBorder(8, 10, 8, 10)
        ));
        gbc.gridy = 6;
        gbc.insets = new Insets(4, 4, 16, 4);
        card.add(passwordField, gbc);

        loginButton = new JButton("Masuk");
        Theme.styleButton(loginButton, Theme.WARNA_UTAMA, Theme.WARNA_PUTIH);
        loginButton.setFont(Theme.FONT_SUBJUDUL);
        gbc.gridy = 7;
        gbc.insets = new Insets(4, 4, 4, 4);
        card.add(loginButton, gbc);

        root.add(card);
        add(root);

        loginButton.addActionListener(e -> prosesLogin());
        getRootPane().setDefaultButton(loginButton);
    }

    private void prosesLogin() {
        String username = usernameField.getText().trim();
        char[] passwordChars = passwordField.getPassword();
        String password = new String(passwordChars);
        Arrays.fill(passwordChars, '\0');

        if (username.isEmpty() || password.isEmpty()) {
            Theme.tampilPesan(
                    this,
                    "Username dan password harus diisi.",
                    "Peringatan",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        loginButton.setEnabled(false);

        SwingWorker<Pengguna, Void> worker = new SwingWorker<>() {
            @Override
            protected Pengguna doInBackground() throws Exception {
                return authService.login(username, password);
            }

            @Override
            protected void done() {
                loginButton.setEnabled(true);
                try {
                    Pengguna pengguna = get();
                    if (pengguna != null) {
                        new DashboardFrame(pengguna).setVisible(true);
                        dispose();
                    } else {
                        Theme.tampilPesan(
                                LoginFrame.this,
                                "Username atau password salah.",
                                "Login Gagal",
                                JOptionPane.ERROR_MESSAGE
                        );
                        passwordField.setText("");
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    Theme.tampilPesan(LoginFrame.this, "Proses login terganggu.", "Peringatan", JOptionPane.WARNING_MESSAGE);
                } catch (ExecutionException e) {
                    Theme.tampilPesan(
                            LoginFrame.this,
                            "Terjadi kesalahan: " + e.getCause().getMessage(),
                            "Error",
                            JOptionPane.ERROR_MESSAGE
                    );
                }
            }
        };
        worker.execute();
    }
}
