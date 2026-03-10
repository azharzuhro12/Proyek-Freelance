-- phpMyAdmin SQL Dump
-- version 5.2.1
-- https://www.phpmyadmin.net/
--
-- Host: 127.0.0.1
-- Waktu pembuatan: 15 Jul 2025 pada 02.25
-- Versi server: 10.4.32-MariaDB
-- Versi PHP: 8.2.12

SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
START TRANSACTION;
SET time_zone = "+00:00";


/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;

--
-- Database: `genset`
--

-- --------------------------------------------------------

--
-- Struktur dari tabel `sensor`
--

CREATE TABLE `sensor` (
  `id` int(11) NOT NULL,
  `timestamp` timestamp NOT NULL DEFAULT current_timestamp(),
  `oil_pressure` float NOT NULL,
  `coolant_temp` float NOT NULL,
  `engine_RPM` int(11) NOT NULL,
  `vibration` int(11) NOT NULL,
  `baterei` float NOT NULL,
  `fuel_level` int(11) NOT NULL,
  `hours_meter` float NOT NULL,
  `genset_voltage` float NOT NULL,
  `genset_current` float NOT NULL,
  `genset_frekuensi` float NOT NULL,
  `genset_power` float NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data untuk tabel `sensor`
--

INSERT INTO `sensor` (`id`, `timestamp`, `oil_pressure`, `coolant_temp`, `engine_RPM`, `vibration`, `baterei`, `fuel_level`, `hours_meter`, `genset_voltage`, `genset_current`, `genset_frekuensi`, `genset_power`) VALUES
(1, '2025-07-14 03:00:00', 4, 70, 1500, 110, 13, 85, 1500, 220, 5, 50, 2300),
(2, '2025-07-14 03:01:00', 4, 75, 1500, 160, 13, 82, 1500, 220, 3, 47, 2100),
(3, '2025-07-14 03:02:00', 5, 85, 2000, 190, 12, 70, 1600, 180, 10, 30, 500),
(4, '2025-07-14 03:05:00', 0.5, 95, 700, 120, 9.8, 75, 1400, 160, 3, 40, 2000),
(5, '2025-07-14 03:20:00', 0, 110, 2900, 200, 10, 60, 1600, 150, 4, 30, 500),
(6, '2025-07-14 23:31:39', 2.4, 60, 1800, 90, 11.5, 10, 1352.72, 190, 9, 48, 8000),
(7, '2025-07-14 23:32:13', 3.6, 30, 1550, 45, 13, 15, 1357, 230, 16, 50, 12000),
(8, '2025-07-14 23:32:59', 0.5, 95, 700, 120, 9.8, 20, 1365, 160, 3, 40, 2000),
(9, '2025-07-14 23:40:16', 4, 74, 1524, 180, 13, 83, 1532, 220, 3, 50, 2350),
(10, '2025-07-14 23:42:07', 4, 74, 1524, 180, 13, 83, 1532, 220, 3, 50, 23500);

--
-- Indexes for dumped tables
--

--
-- Indeks untuk tabel `sensor`
--
ALTER TABLE `sensor`
  ADD PRIMARY KEY (`id`);

--
-- AUTO_INCREMENT untuk tabel yang dibuang
--

--
-- AUTO_INCREMENT untuk tabel `sensor`
--
ALTER TABLE `sensor`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=20;
COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
