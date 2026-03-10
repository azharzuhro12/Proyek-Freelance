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
-- Struktur dari tabel `sensor_prediksi`
--

CREATE TABLE `sensor_prediksi` (
  `id` int(11) NOT NULL,
  `timestamp` timestamp NOT NULL DEFAULT current_timestamp(),
  `oil_pressure` float DEFAULT NULL,
  `coolant_temp` float DEFAULT NULL,
  `engine_RPM` int(11) DEFAULT NULL,
  `vibration` int(11) DEFAULT NULL,
  `baterei` float DEFAULT NULL,
  `fuel_level` float DEFAULT NULL,
  `hours_meter` float DEFAULT NULL,
  `genset_voltage` float DEFAULT NULL,
  `genset_current` float DEFAULT NULL,
  `genset_frekuensi` float DEFAULT NULL,
  `genset_power` float DEFAULT NULL,
  `status_prediksi` varchar(50) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data untuk tabel `sensor_prediksi`
--

INSERT INTO `sensor_prediksi` (`id`, `timestamp`, `oil_pressure`, `coolant_temp`, `engine_RPM`, `vibration`, `baterei`, `fuel_level`, `hours_meter`, `genset_voltage`, `genset_current`, `genset_frekuensi`, `genset_power`, `status_prediksi`) VALUES
(1, '2025-07-14 23:31:47', 2.4, 60, 1800, 90, 11.5, 190, 9, 48, 8000, 10, 1352.72, 'Anomaly'),
(2, '2025-07-14 23:32:22', 3.6, 30, 1550, 45, 13, 230, 16, 50, 12000, 15, 1357, 'Normal'),
(3, '2025-07-14 23:33:09', 0.5, 95, 700, 120, 9.8, 160, 3, 40, 2000, 20, 1365, 'Failure'),
(4, '2025-07-14 23:40:23', 4, 74, 1524, 180, 13, 220, 3, 50, 2350, 83, 1532, 'Failure'),
(5, '2025-07-14 23:42:11', 4, 74, 1524, 180, 13, 220, 3, 50, 23500, 83, 1532, 'Normal');

--
-- Indexes for dumped tables
--

--
-- Indeks untuk tabel `sensor_prediksi`
--
ALTER TABLE `sensor_prediksi`
  ADD PRIMARY KEY (`id`);

--
-- AUTO_INCREMENT untuk tabel yang dibuang
--

--
-- AUTO_INCREMENT untuk tabel `sensor_prediksi`
--
ALTER TABLE `sensor_prediksi`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=9;
COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
