package util;

import java.awt.Color;
import java.awt.Font;

// Menyimpan konstanta warna dan font agar tampilan seluruh GUI konsisten.
public class Theme {

    // Warna utama dan netral
    public static final Color WARNA_UTAMA = new Color(35, 75, 55);
    public static final Color WARNA_PUTIH = Color.WHITE;
    public static final Color WARNA_BG_FORM = new Color(248, 250, 248);
    public static final Color WARNA_TEKS = Color.BLACK;
    public static final Color WARNA_TEKS_REDUP = Color.DARK_GRAY;

    // Warna tombol aksi
    public static final Color WARNA_TOMBOL_UBAH = new Color(45, 105, 160);
    public static final Color WARNA_TOMBOL_HAPUS = new Color(175, 55, 55);
    public static final Color WARNA_TOMBOL_RESET = new Color(110, 110, 110);
    public static final Color WARNA_TOMBOL_REFRESH = new Color(70, 120, 95);

    // Warna status stok
    public static final Color WARNA_BANNER_AMAN_BG = new Color(235, 245, 238);
    public static final Color WARNA_BANNER_AMAN_BORDER = new Color(120, 175, 140);
    public static final Color WARNA_BARIS_MINIMUM = new Color(255, 232, 224);
    public static final Color WARNA_BANNER_PERINGATAN_BORDER = new Color(210, 110, 80);
    public static final Color WARNA_TEKS_PERINGATAN = new Color(145, 35, 20);
    public static final Color WARNA_BARIS_NONAKTIF = new Color(235, 235, 235);

    // Font
    public static final Font FONT_JUDUL = new Font("Arial", Font.BOLD, 20);
    public static final Font FONT_TOTAL = new Font("Arial", Font.BOLD, 16);
    public static final Font FONT_SUBJUDUL = new Font("Arial", Font.BOLD, 14);
    public static final Font FONT_LABEL_BOLD = new Font("Arial", Font.BOLD, 12);
    public static final Font FONT_BIASA = new Font("Arial", Font.PLAIN, 12);

    private Theme() {
    }
}
