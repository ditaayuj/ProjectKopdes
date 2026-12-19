package ui;

import model.Pengguna;
import javax.swing.*;
import java.awt.*;

public class DashboardFrame extends JFrame {

    private Pengguna pengguna;
    private JPanel contentPanel;

    public DashboardFrame(Pengguna pengguna) {
        this.pengguna = pengguna;

        setTitle("KopDesMart - Dashboard");
        setSize(900, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(35, 75, 55));
        header.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));

        JLabel title = new JLabel("KopDesMart");
        title.setForeground(Color.WHITE);
        title.setFont(new Font("Arial", Font.BOLD, 22));

        JLabel infoPengguna = new JLabel(
            pengguna.getNama() + " | " + pengguna.getRole()
        );
        infoPengguna.setForeground(Color.WHITE);

        header.add(title, BorderLayout.WEST);
        header.add(infoPengguna, BorderLayout.EAST);

        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(new Color(240, 240, 240));
        sidebar.setPreferredSize(new Dimension(200, 0));
        sidebar.setBorder(BorderFactory.createEmptyBorder(15, 10, 15, 10));

        JLabel menuTitle = new JLabel("MENU UTAMA");
        menuTitle.setFont(new Font("Arial", Font.BOLD, 14));
        menuTitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        sidebar.add(menuTitle);
        sidebar.add(Box.createVerticalStrut(15));

        tambahMenu(sidebar, "Dashboard");

        String role = pengguna.getRole();

        switch (role) {
            case "Admin":
                tambahMenu(sidebar, "Pengguna");
                tambahMenu(sidebar, "Anggota");
                tambahMenu(sidebar, "Kategori");
                tambahMenu(sidebar, "Produk");
                tambahMenu(sidebar, "Pemasok");
                break;

            case "Kasir":
                tambahMenu(sidebar, "Kasir");
                tambahMenu(sidebar, "Riwayat Penjualan");
                break;

            case "Petugas Gudang":
                tambahMenu(sidebar, "Produk");
                tambahMenu(sidebar, "Pemasok");
                tambahMenu(sidebar, "Penerimaan Barang");
                break;

            case "Manajer":
                tambahMenu(sidebar, "Laporan");
                tambahMenu(sidebar, "Informasi Stok");
                break;
        }

        sidebar.add(Box.createVerticalGlue());

        JButton logoutButton = new JButton("Logout");
        logoutButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        logoutButton.setMaximumSize(new Dimension(180, 35));
        logoutButton.addActionListener(e -> logout());

        sidebar.add(logoutButton);

        contentPanel = new JPanel(new BorderLayout());
        contentPanel.setBackground(Color.WHITE);
        contentPanel.add(buatHalaman("Selamat Datang di KopDesMart"),
                BorderLayout.CENTER);

        add(header, BorderLayout.NORTH);
        add(sidebar, BorderLayout.WEST);
        add(contentPanel, BorderLayout.CENTER);
    }

    private void tambahMenu(JPanel sidebar, String namaMenu) {
        JButton button = new JButton(namaMenu);
        button.setAlignmentX(Component.CENTER_ALIGNMENT);
        button.setMaximumSize(new Dimension(180, 35));
        button.setFocusPainted(false);

        button.addActionListener(e -> tampilkanHalaman(namaMenu));

        sidebar.add(button);
        sidebar.add(Box.createVerticalStrut(8));
    }

    private JPanel buatHalaman(String teks) {
        JPanel panel = new JPanel(new GridBagLayout());
        JLabel label = new JLabel(teks);
        label.setFont(new Font("Arial", Font.BOLD, 22));
        panel.add(label);
        return panel;
    }

    private void tampilkanHalaman(String namaMenu) {
        contentPanel.removeAll();

        JPanel halaman;
        switch (namaMenu) {
            case "Kategori":
                halaman = new KategoriPanel();
                break;
            case "Produk":
                halaman = new ProdukPanel();
                break;
            case "Pemasok":
                halaman = new PemasokPanel();
                break;
            case "Penerimaan Barang":
                halaman = new PenerimaanPanel(pengguna);
                break;
            case "Informasi Stok":
                halaman = new ProdukPanel(true);
                break;
            case "Dashboard":
                halaman = buatHalaman("Selamat Datang di KopDesMart");
                break;
            default:
                halaman = buatHalaman("Halaman " + namaMenu);
                break;
        }

        contentPanel.add(halaman, BorderLayout.CENTER);
        contentPanel.revalidate();
        contentPanel.repaint();
    }

    private void logout() {
        int pilihan = JOptionPane.showConfirmDialog(
            this,
            "Apakah kamu yakin ingin logout?",
            "Konfirmasi Logout",
            JOptionPane.YES_NO_OPTION
        );

        if (pilihan == JOptionPane.YES_OPTION) {
            new LoginFrame().setVisible(true);
            dispose();
        }
    }
}