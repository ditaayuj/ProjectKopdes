package ui;

import model.Pengguna;
import service.AuthService;
import javax.swing.*;
import java.awt.*;
import java.util.concurrent.ExecutionException;

public class LoginFrame extends JFrame {

    private final AuthService authService = new AuthService();

    private JTextField usernameField;
    private JPasswordField passwordField;
    private JButton loginButton;

    public LoginFrame() {
        setTitle("KopDesMart - Login");
        setSize(400, 300);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();

        JLabel title = new JLabel("KopDesMart");
        title.setFont(new Font("Arial", Font.BOLD, 24));

        usernameField = new JTextField(20);
        passwordField = new JPasswordField(20);
        loginButton = new JButton("Login");

        gbc.insets = new Insets(8, 10, 8, 10);
        gbc.gridx = 0;
        gbc.gridwidth = 2;
        gbc.gridy = 0;
        panel.add(title, gbc);

        gbc.gridwidth = 1;
        gbc.gridy = 1;
        gbc.gridx = 0;
        panel.add(new JLabel("Username"), gbc);

        gbc.gridx = 1;
        panel.add(usernameField, gbc);

        gbc.gridy = 2;
        gbc.gridx = 0;
        panel.add(new JLabel("Password"), gbc);

        gbc.gridx = 1;
        panel.add(passwordField, gbc);

        gbc.gridy = 3;
        gbc.gridx = 0;
        gbc.gridwidth = 2;
        panel.add(loginButton, gbc);

        add(panel);

        loginButton.addActionListener(e -> prosesLogin());
        getRootPane().setDefaultButton(loginButton);
    }

    private void prosesLogin() {
        String username = usernameField.getText().trim();
        char[] passwordChars = passwordField.getPassword();
        String password = new String(passwordChars);
        java.util.Arrays.fill(passwordChars, '\0');

        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(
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
                        JOptionPane.showMessageDialog(
                            LoginFrame.this,
                            "Login berhasil. Selamat datang, " + pengguna.getNama() + "!",
                            "Login Berhasil",
                            JOptionPane.INFORMATION_MESSAGE
                        );
                        passwordField.setText("");
                    } else {
                        JOptionPane.showMessageDialog(
                            LoginFrame.this,
                            "Username atau password salah.",
                            "Login Gagal",
                            JOptionPane.ERROR_MESSAGE
                        );
                        passwordField.setText("");
                    }

                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    JOptionPane.showMessageDialog(
                        LoginFrame.this,
                        "Proses login terganggu."
                    );

                } catch (ExecutionException e) {
                    JOptionPane.showMessageDialog(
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