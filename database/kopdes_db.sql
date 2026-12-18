-- =====================================================================
-- Database: kopdes_db
-- Project : KopDesMart - Sistem Kasir dan Manajemen Persediaan
--           Gerai Sembako Koperasi Merah Putih
-- Engine  : MySQL / MariaDB (InnoDB)
-- =====================================================================

DROP DATABASE IF EXISTS kopdes_db;
CREATE DATABASE kopdes_db
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE kopdes_db;

-- 1. Tabel Pengguna
CREATE TABLE pengguna (
    id_pengguna INT AUTO_INCREMENT PRIMARY KEY,
    username    VARCHAR(50)  NOT NULL UNIQUE,
    password    VARCHAR(255) NOT NULL,
    nama        VARCHAR(100) NOT NULL,
    role        ENUM('ADMIN', 'KASIR', 'PETUGAS_GUDANG', 'MANAJER') NOT NULL
) ENGINE=InnoDB;

-- 2. Tabel Anggota Koperasi
CREATE TABLE anggota (
    id_anggota INT AUTO_INCREMENT PRIMARY KEY,
    no_anggota VARCHAR(30)  NOT NULL UNIQUE,
    nama       VARCHAR(100) NOT NULL,
    alamat     VARCHAR(255),
    no_telepon VARCHAR(20)
) ENGINE=InnoDB;

-- 3. Tabel Pemasok
CREATE TABLE pemasok (
    id_pemasok   INT AUTO_INCREMENT PRIMARY KEY,
    nama_pemasok VARCHAR(100) NOT NULL,
    alamat       VARCHAR(255),
    no_telepon   VARCHAR(20)
) ENGINE=InnoDB;

-- 4. Tabel Kategori Produk
CREATE TABLE kategori (
    id_kategori   INT AUTO_INCREMENT PRIMARY KEY,
    nama_kategori VARCHAR(100) NOT NULL UNIQUE,
    deskripsi     VARCHAR(255)
) ENGINE=InnoDB;

-- 5. Tabel Produk
CREATE TABLE produk (
    id_produk    INT AUTO_INCREMENT PRIMARY KEY,
    id_kategori  INT NOT NULL,
    nama_produk  VARCHAR(150) NOT NULL,
    satuan       VARCHAR(30)  NOT NULL,
    harga_beli   DECIMAL(12,2) NOT NULL DEFAULT 0.00,
    harga_jual   DECIMAL(12,2) NOT NULL DEFAULT 0.00,
    stok         INT NOT NULL DEFAULT 0,
    stok_minimum INT NOT NULL DEFAULT 5,
    status_aktif TINYINT(1) NOT NULL DEFAULT 1,
    CONSTRAINT fk_produk_kategori
        FOREIGN KEY (id_kategori) REFERENCES kategori(id_kategori)
        ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE=InnoDB;

-- 6. Tabel Penerimaan Barang
CREATE TABLE penerimaan_barang (
    id_penerimaan INT AUTO_INCREMENT PRIMARY KEY,
    no_penerimaan VARCHAR(50) NOT NULL UNIQUE,
    tanggal       DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    id_pemasok    INT NOT NULL,
    id_pengguna   INT NOT NULL,
    total         DECIMAL(14,2) NOT NULL DEFAULT 0.00,
    CONSTRAINT fk_penerimaan_pemasok
        FOREIGN KEY (id_pemasok) REFERENCES pemasok(id_pemasok)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT fk_penerimaan_pengguna
        FOREIGN KEY (id_pengguna) REFERENCES pengguna(id_pengguna)
        ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE=InnoDB;

-- 7. Tabel Detail Penerimaan Barang
CREATE TABLE detail_penerimaan (
    id_detail_penerimaan INT AUTO_INCREMENT PRIMARY KEY,
    id_penerimaan        INT NOT NULL,
    id_produk            INT NOT NULL,
    qty                  INT NOT NULL,
    harga_beli           DECIMAL(12,2) NOT NULL,
    subtotal             DECIMAL(14,2) NOT NULL,
    CONSTRAINT fk_detail_penerimaan_header
        FOREIGN KEY (id_penerimaan) REFERENCES penerimaan_barang(id_penerimaan)
        ON UPDATE CASCADE ON DELETE CASCADE,
    CONSTRAINT fk_detail_penerimaan_produk
        FOREIGN KEY (id_produk) REFERENCES produk(id_produk)
        ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE=InnoDB;

-- 8. Tabel Penjualan
CREATE TABLE penjualan (
    id_penjualan INT AUTO_INCREMENT PRIMARY KEY,
    no_transaksi VARCHAR(50) NOT NULL UNIQUE,
    tanggal      DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    id_pengguna  INT NOT NULL,
    id_anggota   INT NULL,
    total        DECIMAL(14,2) NOT NULL DEFAULT 0.00,
    uang_bayar   DECIMAL(14,2) NOT NULL DEFAULT 0.00,
    kembalian    DECIMAL(14,2) NOT NULL DEFAULT 0.00,
    CONSTRAINT fk_penjualan_pengguna
        FOREIGN KEY (id_pengguna) REFERENCES pengguna(id_pengguna)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT fk_penjualan_anggota
        FOREIGN KEY (id_anggota) REFERENCES anggota(id_anggota)
        ON UPDATE CASCADE ON DELETE SET NULL
) ENGINE=InnoDB;

-- 9. Tabel Detail Penjualan
CREATE TABLE detail_penjualan (
    id_detail_penjualan INT AUTO_INCREMENT PRIMARY KEY,
    id_penjualan        INT NOT NULL,
    id_produk           INT NOT NULL,
    qty                 INT NOT NULL,
    harga_jual          DECIMAL(12,2) NOT NULL,
    subtotal            DECIMAL(14,2) NOT NULL,
    CONSTRAINT fk_detail_penjualan_header
        FOREIGN KEY (id_penjualan) REFERENCES penjualan(id_penjualan)
        ON UPDATE CASCADE ON DELETE CASCADE,
    CONSTRAINT fk_detail_penjualan_produk
        FOREIGN KEY (id_produk) REFERENCES produk(id_produk)
        ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE=InnoDB;

-- =====================================================================
-- Data Awal (Seed Data) untuk Pengujian
-- =====================================================================

INSERT INTO pengguna (username, password, nama, role) VALUES
('admin',   'admin123',   'Admin Koperasi',   'ADMIN'),
('kasir',   'kasir123',   'Kasir Gerai',      'KASIR'),
('gudang',  'gudang123',  'Petugas Gudang',   'PETUGAS_GUDANG'),
('manajer', 'manajer123', 'Manajer Koperasi', 'MANAJER');

INSERT INTO kategori (nama_kategori, deskripsi) VALUES
('Sembako', 'Kebutuhan pokok sehari-hari seperti beras, gula, minyak goreng'),
('Minuman', 'Air mineral, teh, kopi, dan minuman kemasan'),
('Makanan Ringan', 'Biskuit, keripik, dan camilan'),
('Kebutuhan Rumah Tangga', 'Sabun, deterjen, dan perlengkapan kebersihan');

INSERT INTO pemasok (nama_pemasok, alamat, no_telepon) VALUES
('PT Sumber Pangan Nusantara', 'Jl. Industri No. 12, Mataram', '081234567890'),
('CV Berkah Distribusi', 'Jl. Brawijaya No. 45, Mataram', '081298765432');

INSERT INTO anggota (no_anggota, nama, alamat, no_telepon) VALUES
('ANG-001', 'Budi Santoso', 'Jl. Pejanggik No. 10', '085200001111'),
('ANG-002', 'Siti Aminah',  'Jl. Sriwijaya No. 25', '085200002222');

INSERT INTO produk (id_kategori, nama_produk, satuan, harga_beli, harga_jual, stok, stok_minimum, status_aktif) VALUES
(1, 'Beras Premium 5kg',        'Karung', 62000.00, 70000.00, 40, 10, 1),
(1, 'Minyak Goreng 1L',         'Pouch',  15500.00, 18000.00, 60, 15, 1),
(1, 'Gula Pasir 1kg',           'Kg',     15000.00, 17500.00, 50, 10, 1),
(2, 'Air Mineral 600ml',        'Botol',   2500.00,  3500.00, 100, 20, 1),
(4, 'Deterjen Bubuk 800g',      'Bungkus',18000.00, 22000.00, 25, 8,  1);
