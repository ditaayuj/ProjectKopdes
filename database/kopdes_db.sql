-- --------------------------------------------------------
-- Host:                         127.0.0.1
-- Server version:               8.4.3 - MySQL Community Server - GPL
-- Server OS:                    Win64
-- HeidiSQL Version:             12.8.0.6908
-- --------------------------------------------------------

/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET NAMES utf8 */;
/*!50503 SET NAMES utf8mb4 */;
/*!40103 SET @OLD_TIME_ZONE=@@TIME_ZONE */;
/*!40103 SET TIME_ZONE='+00:00' */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;


-- Dumping database structure for kopdes_db
CREATE DATABASE IF NOT EXISTS `kopdes_db` /*!40100 DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci */ /*!80016 DEFAULT ENCRYPTION='N' */;
USE `kopdes_db`;

-- Dumping structure for table kopdes_db.anggota
CREATE TABLE IF NOT EXISTS `anggota` (
  `id_anggota` int NOT NULL AUTO_INCREMENT,
  `no_anggota` varchar(30) COLLATE utf8mb4_unicode_ci NOT NULL,
  `nama` varchar(100) COLLATE utf8mb4_unicode_ci NOT NULL,
  `alamat` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `no_telepon` varchar(20) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  PRIMARY KEY (`id_anggota`),
  UNIQUE KEY `no_anggota` (`no_anggota`)
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Dumping data for table kopdes_db.anggota: ~2 rows (approximately)
INSERT INTO `anggota` (`id_anggota`, `no_anggota`, `nama`, `alamat`, `no_telepon`) VALUES
	(1, 'ANG-001', 'Budi Santoso', 'Jl. Pejanggik No. 10', '085200001111'),
	(2, 'ANG-002', 'Siti Aminah', 'Jl. Sriwijaya No. 25', '085200002222');

-- Dumping structure for table kopdes_db.detail_penerimaan
CREATE TABLE IF NOT EXISTS `detail_penerimaan` (
  `id_detail_penerimaan` int NOT NULL AUTO_INCREMENT,
  `id_penerimaan` int NOT NULL,
  `id_produk` int NOT NULL,
  `qty` decimal(10,2) NOT NULL,
  `harga_beli` decimal(12,2) NOT NULL,
  `subtotal` decimal(14,2) NOT NULL,
  PRIMARY KEY (`id_detail_penerimaan`),
  KEY `fk_detail_penerimaan_header` (`id_penerimaan`),
  KEY `fk_detail_penerimaan_produk` (`id_produk`),
  CONSTRAINT `fk_detail_penerimaan_header` FOREIGN KEY (`id_penerimaan`) REFERENCES `penerimaan_barang` (`id_penerimaan`) ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT `fk_detail_penerimaan_produk` FOREIGN KEY (`id_produk`) REFERENCES `produk` (`id_produk`) ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Dumping data for table kopdes_db.detail_penerimaan: ~0 rows (approximately)

-- Dumping structure for table kopdes_db.detail_penjualan
CREATE TABLE IF NOT EXISTS `detail_penjualan` (
  `id_detail_penjualan` int NOT NULL AUTO_INCREMENT,
  `id_penjualan` int NOT NULL,
  `id_produk` int NOT NULL,
  `qty` decimal(10,2) NOT NULL,
  `harga_jual` decimal(12,2) NOT NULL,
  `subtotal` decimal(14,2) NOT NULL,
  PRIMARY KEY (`id_detail_penjualan`),
  KEY `fk_detail_penjualan_header` (`id_penjualan`),
  KEY `fk_detail_penjualan_produk` (`id_produk`),
  CONSTRAINT `fk_detail_penjualan_header` FOREIGN KEY (`id_penjualan`) REFERENCES `penjualan` (`id_penjualan`) ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT `fk_detail_penjualan_produk` FOREIGN KEY (`id_produk`) REFERENCES `produk` (`id_produk`) ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Dumping data for table kopdes_db.detail_penjualan: ~0 rows (approximately)

-- Dumping structure for table kopdes_db.kategori
CREATE TABLE IF NOT EXISTS `kategori` (
  `id_kategori` int NOT NULL AUTO_INCREMENT,
  `nama_kategori` varchar(100) COLLATE utf8mb4_unicode_ci NOT NULL,
  `deskripsi` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  PRIMARY KEY (`id_kategori`),
  UNIQUE KEY `nama_kategori` (`nama_kategori`)
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Dumping data for table kopdes_db.kategori: ~4 rows (approximately)
INSERT INTO `kategori` (`id_kategori`, `nama_kategori`, `deskripsi`) VALUES
	(1, 'Sembako', 'Kebutuhan pokok sehari-hari seperti beras, gula, minyak goreng'),
	(2, 'Minuman', 'Air mineral, teh, kopi, dan minuman kemasan'),
	(3, 'Makanan Ringan', 'Biskuit, keripik, dan camilan'),
	(4, 'Kebutuhan Rumah Tangga', 'Sabun, deterjen, dan perlengkapan kebersihan');

-- Dumping structure for table kopdes_db.pemasok
CREATE TABLE IF NOT EXISTS `pemasok` (
  `id_pemasok` int NOT NULL AUTO_INCREMENT,
  `nama_pemasok` varchar(100) COLLATE utf8mb4_unicode_ci NOT NULL,
  `alamat` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `no_telepon` varchar(20) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  PRIMARY KEY (`id_pemasok`)
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Dumping data for table kopdes_db.pemasok: ~2 rows (approximately)
INSERT INTO `pemasok` (`id_pemasok`, `nama_pemasok`, `alamat`, `no_telepon`) VALUES
	(1, 'PT Sumber Pangan Nusantara', 'Jl. Industri No. 12, Mataram', '081234567890'),
	(2, 'CV Berkah Distribusi', 'Jl. Brawijaya No. 45, Mataram', '081298765432');

-- Dumping structure for table kopdes_db.penerimaan_barang
CREATE TABLE IF NOT EXISTS `penerimaan_barang` (
  `id_penerimaan` int NOT NULL AUTO_INCREMENT,
  `no_penerimaan` varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL,
  `tanggal` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `id_pemasok` int NOT NULL,
  `id_pengguna` int NOT NULL,
  `total` decimal(14,2) NOT NULL DEFAULT '0.00',
  PRIMARY KEY (`id_penerimaan`),
  UNIQUE KEY `no_penerimaan` (`no_penerimaan`),
  KEY `fk_penerimaan_pemasok` (`id_pemasok`),
  KEY `fk_penerimaan_pengguna` (`id_pengguna`),
  CONSTRAINT `fk_penerimaan_pemasok` FOREIGN KEY (`id_pemasok`) REFERENCES `pemasok` (`id_pemasok`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `fk_penerimaan_pengguna` FOREIGN KEY (`id_pengguna`) REFERENCES `pengguna` (`id_pengguna`) ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Dumping data for table kopdes_db.penerimaan_barang: ~0 rows (approximately)

-- Dumping structure for table kopdes_db.pengguna
CREATE TABLE IF NOT EXISTS `pengguna` (
  `id_pengguna` int NOT NULL AUTO_INCREMENT,
  `username` varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL,
  `password` varchar(255) COLLATE utf8mb4_unicode_ci NOT NULL,
  `nama` varchar(100) COLLATE utf8mb4_unicode_ci NOT NULL,
  `role` enum('Admin','Kasir','Petugas Gudang','Manajer') COLLATE utf8mb4_unicode_ci NOT NULL,
  PRIMARY KEY (`id_pengguna`),
  UNIQUE KEY `username` (`username`)
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Dumping data for table kopdes_db.pengguna: ~4 rows (approximately)
INSERT INTO `pengguna` (`id_pengguna`, `username`, `password`, `nama`, `role`) VALUES
	(1, 'admin', 'admin123', 'Admin Koperasi', 'Admin'),
	(2, 'kasir', 'kasir123', 'Kasir Gerai', 'Kasir'),
	(3, 'gudang', 'gudang123', 'Petugas Gudang', 'Petugas Gudang'),
	(4, 'manajer', 'manajer123', 'Manajer Koperasi', 'Manajer');

-- Dumping structure for table kopdes_db.penjualan
CREATE TABLE IF NOT EXISTS `penjualan` (
  `id_penjualan` int NOT NULL AUTO_INCREMENT,
  `no_transaksi` varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL,
  `tanggal` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `id_pengguna` int NOT NULL,
  `id_anggota` int DEFAULT NULL,
  `total` decimal(14,2) NOT NULL DEFAULT '0.00',
  `uang_bayar` decimal(14,2) NOT NULL DEFAULT '0.00',
  `kembalian` decimal(14,2) NOT NULL DEFAULT '0.00',
  PRIMARY KEY (`id_penjualan`),
  UNIQUE KEY `no_transaksi` (`no_transaksi`),
  KEY `fk_penjualan_pengguna` (`id_pengguna`),
  KEY `fk_penjualan_anggota` (`id_anggota`),
  CONSTRAINT `fk_penjualan_anggota` FOREIGN KEY (`id_anggota`) REFERENCES `anggota` (`id_anggota`) ON DELETE SET NULL ON UPDATE CASCADE,
  CONSTRAINT `fk_penjualan_pengguna` FOREIGN KEY (`id_pengguna`) REFERENCES `pengguna` (`id_pengguna`) ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Dumping data for table kopdes_db.penjualan: ~0 rows (approximately)

-- Dumping structure for table kopdes_db.produk
CREATE TABLE IF NOT EXISTS `produk` (
  `id_produk` int NOT NULL AUTO_INCREMENT,
  `id_kategori` int NOT NULL,
  `nama_produk` varchar(150) COLLATE utf8mb4_unicode_ci NOT NULL,
  `satuan` varchar(30) COLLATE utf8mb4_unicode_ci NOT NULL,
  `harga_beli` decimal(12,2) NOT NULL DEFAULT '0.00',
  `harga_jual` decimal(12,2) NOT NULL DEFAULT '0.00',
  `stok` decimal(10,2) NOT NULL DEFAULT '0.00',
  `stok_minimum` decimal(10,2) NOT NULL DEFAULT '5.00',
  `status_aktif` tinyint(1) NOT NULL DEFAULT '1',
  PRIMARY KEY (`id_produk`),
  KEY `fk_produk_kategori` (`id_kategori`),
  CONSTRAINT `fk_produk_kategori` FOREIGN KEY (`id_kategori`) REFERENCES `kategori` (`id_kategori`) ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB AUTO_INCREMENT=6 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Dumping data for table kopdes_db.produk: ~5 rows (approximately)
INSERT INTO `produk` (`id_produk`, `id_kategori`, `nama_produk`, `satuan`, `harga_beli`, `harga_jual`, `stok`, `stok_minimum`, `status_aktif`) VALUES
	(1, 1, 'Beras Premium 5kg', 'Karung', 62000.00, 70000.00, 40.00, 10.00, 1),
	(2, 1, 'Minyak Goreng 1L', 'Pouch', 15500.00, 18000.00, 60.00, 15.00, 1),
	(3, 1, 'Gula Pasir 1kg', 'Kg', 15000.00, 17500.00, 50.00, 10.00, 1),
	(4, 2, 'Air Mineral 600ml', 'Botol', 2500.00, 3500.00, 100.00, 20.00, 1),
	(5, 4, 'Deterjen Bubuk 800g', 'Bungkus', 18000.00, 22000.00, 25.00, 8.00, 1);

/*!40103 SET TIME_ZONE=IFNULL(@OLD_TIME_ZONE, 'system') */;
/*!40101 SET SQL_MODE=IFNULL(@OLD_SQL_MODE, '') */;
/*!40014 SET FOREIGN_KEY_CHECKS=IFNULL(@OLD_FOREIGN_KEY_CHECKS, 1) */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40111 SET SQL_NOTES=IFNULL(@OLD_SQL_NOTES, 1) */;
