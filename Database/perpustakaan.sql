-- phpMyAdmin SQL Dump
-- version 5.2.1
-- https://www.phpmyadmin.net/
--
-- Host: 127.0.0.1
-- Waktu pembuatan: 20 Apr 2026 pada 16.46
-- Versi server: 10.4.32-MariaDB
-- Versi PHP: 8.5.4

SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
START TRANSACTION;
SET time_zone = "+00:00";


/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;

--
-- Database: `perpustakaann`
--

-- --------------------------------------------------------

--
-- Struktur dari tabel `anggota`
--

CREATE TABLE `anggota` (
  `id` int(11) NOT NULL,
  `nama` varchar(255) NOT NULL,
  `email` varchar(255) DEFAULT NULL,
  `telepon` varchar(20) DEFAULT NULL,
  `alamat` text DEFAULT NULL,
  `tanggal_daftar` date DEFAULT curdate(),
  `status` varchar(20) DEFAULT 'Aktif'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- --------------------------------------------------------

--
-- Struktur dari tabel `buku`
--

CREATE TABLE `buku` (
  `id` int(11) NOT NULL,
  `judul` varchar(255) NOT NULL,
  `penulis` varchar(255) NOT NULL,
  `penerbit` varchar(255) NOT NULL,
  `tahun_terbit` int(11) DEFAULT NULL,
  `isbn` varchar(50) DEFAULT NULL,
  `stok` int(11) DEFAULT 1,
  `harga` double DEFAULT 0,
  `status` varchar(30) DEFAULT 'Tersedia',
  `qr_code` varchar(100) DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data untuk tabel `buku`
--

INSERT INTO `buku` (`id`, `judul`, `penulis`, `penerbit`, `tahun_terbit`, `isbn`, `stok`, `harga`, `status`, `qr_code`, `created_at`) VALUES
(1, 'Laskar Pelangi', 'Andrea Hirata', 'Bentang', 2005, '978-979-10-0019-6', 4, 49900, 'Tersedia', '978-979-10-0019-6', '2026-04-19 13:20:39'),
(2, 'Filosofi Ketidaktahuan', 'Leonard Mlodinow', 'CV Arga', 2013, '978-602-8957-16-1', 2, 65000, 'Tersedia', NULL, '2026-04-19 13:20:39'),
(3, 'Drawing', 'Sidu', 'Sidu', 2020, '8991389221037', 56, 40000, 'Tersedia', '8991389221037', '2026-04-19 14:03:24'),
(5, 'Laskar Pelangi', 'Andrea Hirata', 'Bentang Pustaka', 2005, '9789793062792', 10, 85000, 'Tersedia', NULL, '2026-04-20 16:03:13'),
(6, 'Bumi Manusia', 'Pramoedya Ananta Toer', 'Lentera Dipantara', 1980, '9789799731234', 5, 120000, 'Tersedia', NULL, '2026-04-20 16:03:13'),
(7, 'Cantik Itu Luka', 'Eka Kurniawan', 'Gramedia', 2002, '9786022201150', 8, 115000, 'Tersedia', NULL, '2026-04-20 16:03:13'),
(8, 'Filosofi Teras', 'Henry Manampiring', 'Kompas', 2018, '9786024125189', 15, 98000, 'Tersedia', NULL, '2026-04-20 16:03:13'),
(9, 'Gadis Kretek', 'Ratih Kumala', 'Gramedia', 2012, '9789792281415', 12, 105000, 'Tersedia', NULL, '2026-04-20 16:03:13'),
(10, 'Hujan', 'Tere Liye', 'Gramedia', 2016, '9786020324784', 20, 95000, 'Tersedia', NULL, '2026-04-20 16:03:13'),
(11, 'Pulang', 'Leila S. Chudori', 'KPG', 2012, '9789799105158', 7, 110000, 'Tersedia', NULL, '2026-04-20 16:03:13'),
(12, 'Sang Pemimpi', 'Andrea Hirata', 'Bentang Pustaka', 2006, '9789791227032', 9, 79000, 'Tersedia', NULL, '2026-04-20 16:03:13'),
(13, 'Aroma Karsa', 'Dee Lestari', 'Bentang Pustaka', 2018, '9786022914631', 11, 125000, 'Tersedia', NULL, '2026-04-20 16:03:13'),
(14, 'Laut Bercerita', 'Leila S. Chudori', 'KPG', 2017, '9786024246976', 13, 100000, 'Tersedia', NULL, '2026-04-20 16:03:13');

-- --------------------------------------------------------

--
-- Struktur dari tabel `log_audit`
--

CREATE TABLE `log_audit` (
  `id` int(11) NOT NULL,
  `username` varchar(50) DEFAULT NULL,
  `action` varchar(255) DEFAULT NULL,
  `table_name` varchar(50) DEFAULT NULL,
  `record_id` int(11) DEFAULT NULL,
  `timestamp` timestamp NOT NULL DEFAULT current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- --------------------------------------------------------

--
-- Struktur dari tabel `peminjaman`
--

CREATE TABLE `peminjaman` (
  `id` int(11) NOT NULL,
  `username` varchar(50) DEFAULT NULL,
  `buku_id` int(11) DEFAULT NULL,
  `jumlah` int(11) DEFAULT 1,
  `tanggal_pinjam` date DEFAULT NULL,
  `tanggal_kembali` date DEFAULT NULL,
  `status` varchar(30) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data untuk tabel `peminjaman`
--

INSERT INTO `peminjaman` (`id`, `username`, `buku_id`, `jumlah`, `tanggal_pinjam`, `tanggal_kembali`, `status`) VALUES
(1, 'user1', 1, 2, '2026-04-19', '2026-04-20', 'Dikembalikan'),
(2, 'user1', 1, 1, '2026-04-19', '2026-04-19', 'Dikembalikan'),
(3, 'user1', 1, 1, '2026-04-19', '2026-04-20', 'Dikembalikan'),
(4, 'user1', 3, 20, '2026-04-19', '2026-04-20', 'Dikembalikan'),
(5, 'user1', 1, 1, '2026-04-19', '2026-04-20', 'Dikembalikan'),
(6, 'user1', 1, 1, '2026-04-19', '2026-04-20', 'Dikembalikan'),
(7, 'user1', 2, 2, '2026-04-20', NULL, 'Dipinjam'),
(8, 'user1', 14, 2, '2026-04-20', NULL, 'Dipinjam'),
(9, 'user1', 2, 1, '2026-04-20', NULL, 'Menunggu'),
(10, 'user1', 10, 2, '2026-04-20', NULL, 'Menunggu'),
(11, 'user1', 12, 4, '2026-04-20', NULL, 'Menunggu'),
(12, 'user1', 14, 6, '2026-04-20', NULL, 'Menunggu');

-- --------------------------------------------------------

--
-- Struktur dari tabel `reservasi`
--

CREATE TABLE `reservasi` (
  `id` int(11) NOT NULL,
  `anggota_id` int(11) DEFAULT NULL,
  `buku_id` int(11) DEFAULT NULL,
  `tanggal_reservasi` date DEFAULT curdate(),
  `status` varchar(20) DEFAULT 'Menunggu'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- --------------------------------------------------------

--
-- Struktur dari tabel `users`
--

CREATE TABLE `users` (
  `id` int(11) NOT NULL,
  `username` varchar(50) NOT NULL,
  `password` varchar(255) NOT NULL,
  `role` varchar(20) NOT NULL DEFAULT 'user',
  `created_at` timestamp NOT NULL DEFAULT current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data untuk tabel `users`
--

INSERT INTO `users` (`id`, `username`, `password`, `role`, `created_at`) VALUES
(1, 'admin', '240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9', 'admin', '2026-04-19 13:20:39'),
(2, 'user1', 'e606e38b0d8c19b24cf0ee3808183162ea7cd63ff7912dbb22b5e803286b4446', 'user', '2026-04-19 13:20:39');

--
-- Indexes for dumped tables
--

--
-- Indeks untuk tabel `anggota`
--
ALTER TABLE `anggota`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `email` (`email`);

--
-- Indeks untuk tabel `buku`
--
ALTER TABLE `buku`
  ADD PRIMARY KEY (`id`);

--
-- Indeks untuk tabel `log_audit`
--
ALTER TABLE `log_audit`
  ADD PRIMARY KEY (`id`);

--
-- Indeks untuk tabel `peminjaman`
--
ALTER TABLE `peminjaman`
  ADD PRIMARY KEY (`id`),
  ADD KEY `buku_id` (`buku_id`);

--
-- Indeks untuk tabel `reservasi`
--
ALTER TABLE `reservasi`
  ADD PRIMARY KEY (`id`),
  ADD KEY `anggota_id` (`anggota_id`),
  ADD KEY `buku_id` (`buku_id`);

--
-- Indeks untuk tabel `users`
--
ALTER TABLE `users`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `username` (`username`);

--
-- AUTO_INCREMENT untuk tabel yang dibuang
--

--
-- AUTO_INCREMENT untuk tabel `anggota`
--
ALTER TABLE `anggota`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT untuk tabel `buku`
--
ALTER TABLE `buku`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=15;

--
-- AUTO_INCREMENT untuk tabel `log_audit`
--
ALTER TABLE `log_audit`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT untuk tabel `peminjaman`
--
ALTER TABLE `peminjaman`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=13;

--
-- AUTO_INCREMENT untuk tabel `reservasi`
--
ALTER TABLE `reservasi`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT untuk tabel `users`
--
ALTER TABLE `users`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=3;


ALTER TABLE `peminjaman`
  ADD CONSTRAINT `peminjaman_ibfk_1` FOREIGN KEY (`buku_id`) REFERENCES `buku` (`id`) ON DELETE CASCADE;

ALTER TABLE `reservasi`
  ADD CONSTRAINT `reservasi_ibfk_1` FOREIGN KEY (`anggota_id`) REFERENCES `anggota` (`id`) ON DELETE CASCADE,
  ADD CONSTRAINT `reservasi_ibfk_2` FOREIGN KEY (`buku_id`) REFERENCES `buku` (`id`) ON DELETE CASCADE;
COMMIT;

