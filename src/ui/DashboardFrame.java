package ui;

import config.DatabaseConnection;
import model.Pengguna;
import util.Theme;

import javax.swing.*;
import java.awt.*;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.ArrayList;
import java.util.List;

public class DashboardFrame extends JFrame {

    private final Pengguna pengguna;
    private final JPanel contentPanel;
    private final List<JButton> menuButtons = new ArrayList<>();

    public DashboardFrame(Pengguna pengguna) {
        this.pengguna = pengguna;

        setTitle("KopDesMart - Dashboard");
        setSize(1080, 680);
        setMinimumSize(new Dimension(920, 600));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // Header atas putih bersih dengan aksen garis bawah tipis
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Theme.WARNA_PUTIH);
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.WARNA_BORDER),
                BorderFactory.createEmptyBorder(12, 20, 12, 20)
        ));

        JLabel title = new JLabel("KopDesMart  |  Gerai Koperasi Merah Putih");
        title.setForeground(Theme.WARNA_UTAMA);
        title.setFont(Theme.FONT_JUDUL);

        JLabel infoPengguna = new JLabel(pengguna.getNama() + "  (" + pengguna.getRole() + ")");
        infoPengguna.setForeground(Theme.WARNA_TEKS_REDUP);
        infoPengguna.setFont(Theme.FONT_LABEL_BOLD);

        header.add(title, BorderLayout.WEST);
        header.add(infoPengguna, BorderLayout.EAST);

        // Sidebar kiri berwarna Merah Koperasi
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(Theme.WARNA_UTAMA);
        sidebar.setPreferredSize(new Dimension(220, 0));
        sidebar.setBorder(BorderFactory.createEmptyBorder(18, 12, 18, 12));

        ImageIcon logo = Theme.loadIcon("assets/logo_kopdes.png", 100, 72);
        if (logo != null) {
            JPanel logoBox = new JPanel(new GridBagLayout());
            logoBox.setBackground(Theme.WARNA_PUTIH);
            logoBox.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
            logoBox.setMaximumSize(new Dimension(196, 92));
            logoBox.setAlignmentX(Component.CENTER_ALIGNMENT);
            logoBox.add(new JLabel(logo));
            sidebar.add(logoBox);
            sidebar.add(Box.createVerticalStrut(12));
        }

        JLabel menuTitle = new JLabel("MENU UTAMA");
        menuTitle.setFont(Theme.FONT_LABEL_BOLD);
        menuTitle.setForeground(new Color(254, 202, 202));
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
        Theme.styleButton(logoutButton, Theme.WARNA_UTAMA_GELAP, Theme.WARNA_PUTIH);
        logoutButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        logoutButton.setMaximumSize(new Dimension(196, 38));
        logoutButton.addActionListener(e -> logout());
        sidebar.add(logoutButton);

        contentPanel = new JPanel(new BorderLayout());
        contentPanel.setBackground(Theme.WARNA_BG_FORM);

        add(header, BorderLayout.NORTH);
        add(sidebar, BorderLayout.WEST);
        add(contentPanel, BorderLayout.CENTER);

        tampilkanHalaman("Dashboard");
    }

    private void tambahMenu(JPanel sidebar, String namaMenu) {
        JButton button = new JButton(namaMenu);
        Theme.styleButton(button, Theme.WARNA_UTAMA, Theme.WARNA_PUTIH);
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setAlignmentX(Component.CENTER_ALIGNMENT);
        button.setMaximumSize(new Dimension(196, 38));
        button.setFont(Theme.FONT_BIASA);

        button.addActionListener(e -> tampilkanHalaman(namaMenu));

        menuButtons.add(button);
        sidebar.add(button);
        sidebar.add(Box.createVerticalStrut(6));
    }

    private void setMenuAktif(String namaMenu) {
        for (JButton btn : menuButtons) {
            if (btn.getText().equals(namaMenu)) {
                btn.setBackground(Theme.WARNA_PUTIH);
                btn.setForeground(Theme.WARNA_UTAMA);
                btn.setFont(Theme.FONT_LABEL_BOLD);
            } else {
                btn.setBackground(Theme.WARNA_UTAMA);
                btn.setForeground(Theme.WARNA_PUTIH);
                btn.setFont(Theme.FONT_BIASA);
            }
        }
    }

    private void tampilkanHalaman(String namaMenu) {
        setMenuAktif(namaMenu);
        JPanel halaman;

        switch (namaMenu) {
            case "Dashboard":
                halaman = buatDashboardHome();
                break;

            case "Pengguna":
            case "Anggota":
                halaman = bukaPanelLain(namaMenu);
                break;

            case "Kategori":
                halaman = new KategoriPanel();
                break;

            case "Produk":
                halaman = new ProdukPanel();
                break;

            case "Pemasok":
                halaman = new PemasokPanel();
                break;

            case "Kasir":
                halaman = new KasirPanel(pengguna);
                break;

            case "Riwayat Penjualan":
                halaman = new RiwayatPenjualanPanel();
                break;

            case "Penerimaan Barang":
                halaman = new PenerimaanPanel(pengguna);
                break;

            case "Laporan":
                halaman = new LaporanPanel();
                break;

            case "Informasi Stok":
                halaman = new ProdukPanel(true);
                break;

            default:
                halaman = buatHalaman("Halaman " + namaMenu);
                break;
        }

        contentPanel.removeAll();
        contentPanel.add(halaman, BorderLayout.CENTER);
        contentPanel.revalidate();
        contentPanel.repaint();
    }

    private JPanel buatDashboardHome() {
        JPanel wrapper = new JPanel(new BorderLayout(16, 16));
        wrapper.setBackground(Theme.WARNA_BG_FORM);
        wrapper.setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));

        // Kartu sambutan
        JPanel welcomeCard = Theme.createCardPanel(20);
        welcomeCard.setLayout(new BorderLayout(8, 6));
        JLabel sapaan = new JLabel("Selamat Datang, " + pengguna.getNama());
        sapaan.setFont(Theme.FONT_JUDUL);
        sapaan.setForeground(Theme.WARNA_TEKS);
        JLabel peran = new JLabel("Anda login sebagai " + pengguna.getRole() + " — Unit Gerai Sembako Koperasi Merah Putih");
        peran.setFont(Theme.FONT_BIASA);
        peran.setForeground(Theme.WARNA_TEKS_REDUP);
        welcomeCard.add(sapaan, BorderLayout.NORTH);
        welcomeCard.add(peran, BorderLayout.CENTER);

        // 3 Kartu ringkasan angka
        JPanel cardsGrid = new JPanel(new GridLayout(1, 3, 16, 16));
        cardsGrid.setBackground(Theme.WARNA_BG_FORM);

        JLabel valProduk = new JLabel("...");
        JLabel valStokMin = new JLabel("...");
        JLabel valTransaksi = new JLabel("...");

        cardsGrid.add(buatSummaryCard("Produk Aktif", valProduk, Theme.WARNA_UTAMA));
        cardsGrid.add(buatSummaryCard("Stok Menipis", valStokMin, Theme.WARNA_TOMBOL_HAPUS));
        cardsGrid.add(buatSummaryCard("Transaksi Hari Ini", valTransaksi, Theme.WARNA_SUKSES));

        JPanel topArea = new JPanel(new BorderLayout(16, 16));
        topArea.setBackground(Theme.WARNA_BG_FORM);
        topArea.add(welcomeCard, BorderLayout.NORTH);
        topArea.add(cardsGrid, BorderLayout.CENTER);

        // Bagian Tengah: Katalog Produk Gerai (Preview Bergambar)
        JPanel produkSection = Theme.createCardPanel(18);
        produkSection.setLayout(new BorderLayout(0, 12));

        JLabel produkTitle = new JLabel("Produk Gerai Sembako");
        produkTitle.setFont(Theme.FONT_SUBJUDUL);
        produkTitle.setForeground(Theme.WARNA_TEKS);

        JPanel produkGrid = new JPanel(new GridLayout(1, 5, 12, 12));
        produkGrid.setBackground(Theme.WARNA_PUTIH);

        produkSection.add(produkTitle, BorderLayout.NORTH);
        produkSection.add(produkGrid, BorderLayout.CENTER);

        // Bagian Bawah: Banner Status Stok Minimum yang ringkas
        JPanel statusCard = Theme.createCardPanel(14);
        statusCard.setLayout(new BorderLayout());
        JLabel statusStokLabel = new JLabel("Memuat status stok...");
        statusStokLabel.setFont(Theme.FONT_LABEL_BOLD);
        statusStokLabel.setForeground(Theme.WARNA_TEKS_REDUP);
        statusCard.add(statusStokLabel, BorderLayout.WEST);

        wrapper.add(topArea, BorderLayout.NORTH);
        wrapper.add(produkSection, BorderLayout.CENTER);
        wrapper.add(statusCard, BorderLayout.SOUTH);

        // Muat angka ringkasan, preview produk, & status stok di background thread
        new Thread(() -> {
            String produkCount = "-";
            String stokMinCount = "-";
            String trxCount = "-";
            List<JPanel> kartuProdukList = new ArrayList<>();
            List<String> namaStokMenipis = new ArrayList<>();

            try (Connection conn = DatabaseConnection.getConnection()) {
                produkCount = queryCount(conn, "SELECT COUNT(*) FROM produk WHERE status_aktif = 1");
                stokMinCount = queryCount(conn, "SELECT COUNT(*) FROM produk WHERE status_aktif = 1 AND stok <= stok_minimum");
                trxCount = queryCount(conn, "SELECT COUNT(*) FROM penjualan WHERE DATE(tanggal) = CURDATE()");

                String sqlProduk = "SELECT nama_produk, harga_jual, stok, stok_minimum, satuan FROM produk "
                        + "WHERE status_aktif = 1 ORDER BY id_produk ASC LIMIT 5";
                try (PreparedStatement ps = conn.prepareStatement(sqlProduk);
                     ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        String nama = rs.getString("nama_produk");
                        BigDecimal harga = rs.getBigDecimal("harga_jual");
                        int stok = rs.getInt("stok");
                        int stokMin = rs.getInt("stok_minimum");
                        String satuan = rs.getString("satuan");
                        kartuProdukList.add(buatKartuProduk(nama, harga, stok, stokMin, satuan));
                    }
                }

                String sqlMenipis = "SELECT nama_produk, stok, satuan FROM produk "
                        + "WHERE status_aktif = 1 AND stok <= stok_minimum ORDER BY stok ASC";
                try (PreparedStatement ps = conn.prepareStatement(sqlMenipis);
                     ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        namaStokMenipis.add(rs.getString("nama_produk") + " (" + rs.getInt("stok") + " " + rs.getString("satuan") + ")");
                    }
                }
            } catch (Exception ignored) {
            }

            String p = produkCount;
            String s = stokMinCount;
            String t = trxCount;
            SwingUtilities.invokeLater(() -> {
                valProduk.setText(p);
                valStokMin.setText(s);
                valTransaksi.setText(t);

                produkGrid.removeAll();
                if (kartuProdukList.isEmpty()) {
                    produkGrid.add(new JLabel("Belum ada data produk aktif.", SwingConstants.CENTER));
                } else {
                    for (JPanel kartu : kartuProdukList) {
                        produkGrid.add(kartu);
                    }
                }
                produkGrid.revalidate();
                produkGrid.repaint();

                if (namaStokMenipis.isEmpty()) {
                    statusCard.setBackground(Theme.WARNA_BANNER_AMAN_BG);
                    statusStokLabel.setText("Status Persediaan: Semua stok produk saat ini dalam kondisi aman.");
                    statusStokLabel.setForeground(Theme.WARNA_SUKSES);
                } else {
                    statusCard.setBackground(Theme.WARNA_BARIS_MINIMUM);
                    statusStokLabel.setText("Perhatian Stok Menipis: " + String.join(", ", namaStokMenipis));
                    statusStokLabel.setForeground(Theme.WARNA_TEKS_PERINGATAN);
                }
            });
        }).start();

        return wrapper;
    }

    private JPanel buatKartuProduk(String nama, BigDecimal harga, int stok, int stokMin, String satuan) {
        JPanel card = new JPanel(new BorderLayout(0, 8));
        card.setBackground(Theme.WARNA_BG_FORM);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.WARNA_BORDER),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));

        ImageIcon icon = cariGambarProduk(nama);
        JLabel imgLabel = new JLabel("", SwingConstants.CENTER);
        imgLabel.setPreferredSize(new Dimension(80, 80));
        if (icon != null) {
            imgLabel.setIcon(icon);
        } else {
            imgLabel.setText("Foto Produk");
            imgLabel.setFont(new Font("Segoe UI", Font.ITALIC, 11));
            imgLabel.setForeground(Theme.WARNA_TEKS_REDUP);
            imgLabel.setOpaque(true);
            imgLabel.setBackground(Theme.WARNA_PUTIH);
            imgLabel.setBorder(BorderFactory.createLineBorder(Theme.WARNA_BORDER));
        }

        JPanel info = new JPanel();
        info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));
        info.setBackground(Theme.WARNA_BG_FORM);

        JLabel namaLabel = new JLabel("<html><b>" + nama + "</b></html>");
        namaLabel.setFont(Theme.FONT_BIASA);
        namaLabel.setForeground(Theme.WARNA_TEKS);
        namaLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel hargaLabel = new JLabel(formatRupiah(harga));
        hargaLabel.setFont(Theme.FONT_LABEL_BOLD);
        hargaLabel.setForeground(Theme.WARNA_UTAMA);
        hargaLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel stokLabel = new JLabel("Stok: " + stok + " " + satuan);
        stokLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        stokLabel.setForeground(stok <= stokMin ? Theme.WARNA_TOMBOL_HAPUS : Theme.WARNA_TEKS_REDUP);
        stokLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        info.add(namaLabel);
        info.add(Box.createVerticalStrut(4));
        info.add(hargaLabel);
        info.add(Box.createVerticalStrut(2));
        info.add(stokLabel);

        card.add(imgLabel, BorderLayout.NORTH);
        card.add(info, BorderLayout.CENTER);
        return card;
    }

    private ImageIcon cariGambarProduk(String namaProduk) {
        String lower = namaProduk != null ? namaProduk.toLowerCase() : "";
        String path = "assets/produk/default.png";
        if (lower.contains("beras")) {
            path = "assets/produk/beras.png";
        } else if (lower.contains("minyak")) {
            path = "assets/produk/minyak.png";
        } else if (lower.contains("gula")) {
            path = "assets/produk/gula.png";
        } else if (lower.contains("air") || lower.contains("mineral")) {
            path = "assets/produk/air_mineral.png";
        } else if (lower.contains("deterjen")) {
            path = "assets/produk/deterjen.png";
        }
        ImageIcon icon = Theme.loadIcon(path, 76, 76);
        if (icon == null) {
            icon = Theme.loadIcon("assets/produk/default.png", 76, 76);
        }
        return icon;
    }

    private String formatRupiah(BigDecimal nominal) {
        if (nominal == null) {
            return "Rp 0";
        }
        DecimalFormatSymbols symbols = new DecimalFormatSymbols();
        symbols.setGroupingSeparator('.');
        symbols.setDecimalSeparator(',');
        return "Rp " + new DecimalFormat("#,##0", symbols).format(nominal);
    }

    private JPanel buatSummaryCard(String judul, JLabel valueLabel, Color accentColor) {
        JPanel card = Theme.createCardPanel(18);
        card.setLayout(new BorderLayout(6, 8));

        JLabel titleLabel = new JLabel(judul);
        titleLabel.setFont(Theme.FONT_SUBJUDUL);
        titleLabel.setForeground(Theme.WARNA_TEKS_REDUP);

        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
        valueLabel.setForeground(accentColor);

        card.add(titleLabel, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);
        return card;
    }

    private String queryCount(Connection conn, String sql) throws Exception {
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return String.valueOf(rs.getInt(1));
            }
        }
        return "0";
    }

    private JPanel bukaPanelLain(String namaMenu) {
        String namaKelas = namaMenu.equals("Pengguna") ? "PenggunaPanel" : "AnggotaPanel";
        try {
            Class<?> kelas = Class.forName("ui." + namaKelas);
            try {
                Object objek = kelas.getConstructor(Pengguna.class).newInstance(pengguna);
                if (objek instanceof JPanel) {
                    return (JPanel) objek;
                }
            } catch (NoSuchMethodException ex) {
                Object objek = kelas.getConstructor().newInstance();
                if (objek instanceof JPanel) {
                    return (JPanel) objek;
                }
            }
        } catch (Exception ex) {
            return buatHalaman("Panel " + namaMenu + " belum tersedia.");
        }
        return buatHalaman("Panel " + namaMenu + " belum tersedia.");
    }

    private JPanel buatHalaman(String teks) {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Theme.WARNA_BG_FORM);
        JLabel label = new JLabel(teks);
        label.setFont(Theme.FONT_JUDUL);
        label.setForeground(Theme.WARNA_TEKS_REDUP);
        panel.add(label);
        return panel;
    }

    private void logout() {
        JDialog dialog = new JDialog(this, "Konfirmasi Logout", true);
        dialog.setSize(360, 170);
        dialog.setResizable(false);
        dialog.setLocationRelativeTo(this);

        JPanel panel = new JPanel(new BorderLayout(12, 16));
        panel.setBackground(Theme.WARNA_PUTIH);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 22, 18, 22));

        JLabel pesan = new JLabel("Apakah Anda yakin ingin keluar dari KopDesMart?", SwingConstants.CENTER);
        pesan.setFont(Theme.FONT_BIASA);
        pesan.setForeground(Theme.WARNA_TEKS);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 0));
        btnPanel.setBackground(Theme.WARNA_PUTIH);

        JButton batalBtn = new JButton("Batal");
        Theme.styleButton(batalBtn, Theme.WARNA_TOMBOL_RESET, Theme.WARNA_PUTIH);
        batalBtn.addActionListener(e -> dialog.dispose());

        JButton yaBtn = new JButton("Ya, Logout");
        Theme.styleButton(yaBtn, Theme.WARNA_UTAMA, Theme.WARNA_PUTIH);
        yaBtn.addActionListener(e -> {
            dialog.dispose();
            new LoginFrame().setVisible(true);
            dispose();
        });

        btnPanel.add(batalBtn);
        btnPanel.add(yaBtn);

        panel.add(pesan, BorderLayout.CENTER);
        panel.add(btnPanel, BorderLayout.SOUTH);

        dialog.setContentPane(panel);
        dialog.setVisible(true);
    }
}
