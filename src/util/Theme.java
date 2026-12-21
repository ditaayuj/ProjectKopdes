package util;

import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.io.File;

/**
 * Menyimpan konstanta warna, font, dan helper styling agar seluruh GUI konsisten (Tema Merah Putih).
 */
public class Theme {

    // Warna utama Merah Putih dan netral
    public static final Color WARNA_UTAMA = new Color(185, 28, 28);        // Merah Koperasi (#B91C1C)
    public static final Color WARNA_UTAMA_GELAP = new Color(153, 27, 27);  // Merah gelap aktif/hover
    public static final Color WARNA_PUTIH = Color.WHITE;
    public static final Color WARNA_BG_FORM = new Color(245, 246, 248);    // Abu-abu lembut (#F5F6F8)
    public static final Color WARNA_BORDER = new Color(226, 232, 240);     // Garis tepi tipis (#E2E8F0)
    public static final Color WARNA_TEKS = new Color(30, 41, 59);          // Hitam arang (#1E293B)
    public static final Color WARNA_TEKS_REDUP = new Color(100, 116, 139); // Abu-abu teks (#64748B)

    // Warna tombol aksi
    public static final Color WARNA_SUKSES = new Color(21, 128, 61);       // Hijau simpan/sukses
    public static final Color WARNA_TOMBOL_UBAH = new Color(37, 99, 235);  // Biru ubah
    public static final Color WARNA_TOMBOL_HAPUS = new Color(220, 38, 38); // Merah hapus
    public static final Color WARNA_TOMBOL_RESET = new Color(100, 116, 139);
    public static final Color WARNA_TOMBOL_REFRESH = new Color(185, 28, 28);

    // Warna status stok
    public static final Color WARNA_BANNER_AMAN_BG = new Color(236, 253, 245);
    public static final Color WARNA_BANNER_AMAN_BORDER = new Color(110, 231, 183);
    public static final Color WARNA_BARIS_MINIMUM = new Color(254, 226, 226);
    public static final Color WARNA_BANNER_PERINGATAN_BORDER = new Color(248, 113, 113);
    public static final Color WARNA_TEKS_PERINGATAN = new Color(153, 27, 27);
    public static final Color WARNA_BARIS_NONAKTIF = new Color(241, 245, 249);

    // Font modern (Segoe UI bawaan Windows)
    public static final Font FONT_JUDUL = new Font("Segoe UI", Font.BOLD, 20);
    public static final Font FONT_TOTAL = new Font("Segoe UI", Font.BOLD, 18);
    public static final Font FONT_SUBJUDUL = new Font("Segoe UI", Font.BOLD, 14);
    public static final Font FONT_LABEL_BOLD = new Font("Segoe UI", Font.BOLD, 12);
    public static final Font FONT_BIASA = new Font("Segoe UI", Font.PLAIN, 13);

    private Theme() {
    }

    /**
     * Membuat panel kartu putih dengan border tipis dan padding yang rapi.
     */
    public static JPanel createCardPanel(int padding) {
        JPanel card = new JPanel();
        card.setBackground(WARNA_PUTIH);
        Border line = BorderFactory.createLineBorder(WARNA_BORDER, 1);
        Border empty = BorderFactory.createEmptyBorder(padding, padding, padding, padding);
        card.setBorder(BorderFactory.createCompoundBorder(line, empty));
        return card;
    }

    /**
     * Menata gaya tombol agar terlihat bersih dan modern.
     */
    public static void styleButton(JButton btn, Color bg, Color fg) {
        btn.setBackground(bg);
        btn.setForeground(fg);
        btn.setFont(FONT_LABEL_BOLD);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setOpaque(true);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));
    }

    /**
     * Menata gaya JTable agar rapi dan mudah dibaca.
     */
    public static void styleTable(JTable table) {
        table.setFont(FONT_BIASA);
        table.setRowHeight(28);
        table.setGridColor(WARNA_BORDER);
        table.setShowVerticalLines(false);
        table.setSelectionBackground(new Color(254, 226, 226));
        table.setSelectionForeground(WARNA_TEKS);

        JTableHeader header = table.getTableHeader();
        header.setBackground(WARNA_UTAMA);
        header.setForeground(WARNA_PUTIH);
        header.setFont(FONT_LABEL_BOLD);
        header.setPreferredSize(new Dimension(0, 32));
        header.setReorderingAllowed(false);
    }

    /**
     * Memuat gambar dari folder assets secara aman (mengembalikan null jika file belum ada).
     */
    public static ImageIcon loadIcon(String path, int width, int height) {
        File file = new File(path);
        if (!file.exists()) {
            return null;
        }
        ImageIcon raw = new ImageIcon(path);
        Image scaled = raw.getImage().getScaledInstance(width, height, Image.SCALE_SMOOTH);
        return new ImageIcon(scaled);
    }

    /**
     * Menampilkan pop-up pesan bertema Merah Putih.
     */
    public static void tampilPesan(Component parent, String pesan, String judul, int tipe) {
        Window owner = parent != null ? SwingUtilities.getWindowAncestor(parent) : null;
        if (parent instanceof Window) {
            owner = (Window) parent;
        }
        JDialog dialog = new JDialog(owner, judul, Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setResizable(false);

        String simbol = "i";
        Color aksen = WARNA_UTAMA;
        if (tipe == JOptionPane.INFORMATION_MESSAGE) {
            aksen = WARNA_SUKSES;
            simbol = "✓";
        } else if (tipe == JOptionPane.WARNING_MESSAGE) {
            aksen = new Color(217, 119, 6);
            simbol = "!";
        } else if (tipe == JOptionPane.ERROR_MESSAGE) {
            aksen = WARNA_TOMBOL_HAPUS;
            simbol = "×";
        }

        JPanel root = new JPanel(new BorderLayout(14, 14));
        root.setBackground(WARNA_PUTIH);
        root.setBorder(BorderFactory.createEmptyBorder(18, 20, 16, 20));

        JPanel iconBadge = buatBadgeIkon(simbol, aksen);
        JLabel msgLabel = new JLabel("<html><body style='width: 260px'>" + pesan + "</body></html>");
        msgLabel.setFont(FONT_BIASA);
        msgLabel.setForeground(WARNA_TEKS);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        btnPanel.setBackground(WARNA_PUTIH);
        JButton okBtn = new JButton("OK");
        styleButton(okBtn, WARNA_UTAMA, WARNA_PUTIH);
        okBtn.addActionListener(e -> dialog.dispose());
        btnPanel.add(okBtn);

        root.add(iconBadge, BorderLayout.WEST);
        root.add(msgLabel, BorderLayout.CENTER);
        root.add(btnPanel, BorderLayout.SOUTH);

        dialog.setContentPane(root);
        dialog.getRootPane().setDefaultButton(okBtn);
        dialog.pack();
        dialog.setLocationRelativeTo(parent);
        dialog.setVisible(true);
    }

    /**
     * Menampilkan pop-up konfirmasi Ya/Batal bertema Merah Putih.
     */
    public static boolean tampilKonfirmasi(Component parent, String pesan, String judul) {
        Window owner = parent != null ? SwingUtilities.getWindowAncestor(parent) : null;
        if (parent instanceof Window) {
            owner = (Window) parent;
        }
        final boolean[] hasil = {false};
        JDialog dialog = new JDialog(owner, judul, Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setResizable(false);

        JPanel root = new JPanel(new BorderLayout(14, 16));
        root.setBackground(WARNA_PUTIH);
        root.setBorder(BorderFactory.createEmptyBorder(18, 20, 16, 20));

        JPanel iconBadge = buatBadgeIkon("?", WARNA_UTAMA);
        JLabel msgLabel = new JLabel("<html><body style='width: 260px'>" + pesan + "</body></html>");
        msgLabel.setFont(FONT_BIASA);
        msgLabel.setForeground(WARNA_TEKS);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        btnPanel.setBackground(WARNA_PUTIH);

        JButton batalBtn = new JButton("Batal");
        styleButton(batalBtn, WARNA_TOMBOL_RESET, WARNA_PUTIH);
        batalBtn.addActionListener(e -> dialog.dispose());

        JButton yaBtn = new JButton("Ya");
        styleButton(yaBtn, WARNA_UTAMA, WARNA_PUTIH);
        yaBtn.addActionListener(e -> {
            hasil[0] = true;
            dialog.dispose();
        });

        btnPanel.add(batalBtn);
        btnPanel.add(yaBtn);

        root.add(iconBadge, BorderLayout.WEST);
        root.add(msgLabel, BorderLayout.CENTER);
        root.add(btnPanel, BorderLayout.SOUTH);

        dialog.setContentPane(root);
        dialog.getRootPane().setDefaultButton(yaBtn);
        dialog.pack();
        dialog.setLocationRelativeTo(parent);
        dialog.setVisible(true);
        return hasil[0];
    }

    /**
     * Menampilkan pop-up teks panjang (struk/laporan/detail) bertema Merah Putih.
     */
    public static void tampilTeks(Component parent, String teks, String judul) {
        Window owner = parent != null ? SwingUtilities.getWindowAncestor(parent) : null;
        if (parent instanceof Window) {
            owner = (Window) parent;
        }
        JDialog dialog = new JDialog(owner, judul, Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setSize(460, 480);
        dialog.setLocationRelativeTo(parent);

        JPanel root = new JPanel(new BorderLayout(0, 12));
        root.setBackground(WARNA_PUTIH);
        root.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(4, 0, 0, 0, WARNA_UTAMA),
                BorderFactory.createEmptyBorder(16, 18, 14, 18)
        ));

        JTextArea area = new JTextArea(teks);
        area.setFont(new Font("Monospaced", Font.PLAIN, 12));
        area.setEditable(false);
        area.setBackground(WARNA_BG_FORM);
        area.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JScrollPane scroll = new JScrollPane(area);
        scroll.setBorder(BorderFactory.createLineBorder(WARNA_BORDER));

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        btnPanel.setBackground(WARNA_PUTIH);
        JButton tutupBtn = new JButton("Tutup");
        styleButton(tutupBtn, WARNA_UTAMA, WARNA_PUTIH);
        tutupBtn.addActionListener(e -> dialog.dispose());
        btnPanel.add(tutupBtn);

        root.add(scroll, BorderLayout.CENTER);
        root.add(btnPanel, BorderLayout.SOUTH);

        dialog.setContentPane(root);
        dialog.getRootPane().setDefaultButton(tutupBtn);
        dialog.setVisible(true);
    }

    private static JPanel buatBadgeIkon(String simbol, Color warna) {
        JLabel badge = new JLabel(simbol, SwingConstants.CENTER);
        badge.setFont(new Font("Segoe UI", Font.BOLD, 18));
        badge.setForeground(WARNA_PUTIH);
        badge.setOpaque(true);
        badge.setBackground(warna);
        badge.setPreferredSize(new Dimension(36, 36));

        JPanel wrapper = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        wrapper.setBackground(WARNA_PUTIH);
        wrapper.add(badge);
        return wrapper;
    }
}
