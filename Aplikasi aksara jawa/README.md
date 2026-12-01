# Aksara Jawa Recognition App (Deep Learning CNN & On-Device Android TFLite)

![TensorFlow](https://img.shields.io/badge/Deep%20Learning-TensorFlow%20%2F%20Keras-FF6F00?logo=tensorflow)
![TFLite](https://img.shields.io/badge/Edge%20Deployment-TensorFlow%20Lite%20(1.1MB)-FFA000)
![Android](https://img.shields.io/badge/Mobile-Android%20Kotlin-3DDC84?logo=android)
![Accuracy](https://img.shields.io/badge/Val%20Accuracy-95.39%25-brightgreen)

---

## 1. Project Overview

**Aksara Jawa Recognition App** adalah sistem **Computer Vision & Deep Learning** end-to-end untuk mengklasifikasikan 20 karakter dasar **Aksara Jawa (*Carakan*)** dari citra tulisan tangan/cetak dan menerapkannya secara *on-device* (offline, latensi rendah) pada aplikasi mobile **Android (Kotlin)** menggunakan **TensorFlow Lite (TFLite)**.

Proyek ini mencakup seluruh siklus R&D Computer Vision: persiapan & augmentasi dataset citra, perancangan arsitektur **5-Block 2D CNN**, pelatihan dengan *custom early stopping*, konversi/kompresi bobot dari `.keras`/`.h5` (`3.39 MB`) menjadi `.tflite` (`1.11 MB` — kompresi **3×**), hingga integrasi langsung ke aplikasi Android melalui **Android ML Model Binding**.


### Permasalahan
1. **Kesulitan Pembelajaran & Identifikasi Mandiri:** Pelajar maupun masyarakat umum sering kesulitan mengenali dan membedakan 20 karakter dasar Aksara Jawa (*Carakan*) yang memiliki kemiripan bentuk lengkungan, terutama pada tulisan tangan yang bervariasi.
2. **Keterbatasan Akses Evaluasi Cepat:** Proses verifikasi bacaan/tulisan Aksara Jawa secara manual memerlukan pendampingan pengajar dan belum banyak alat bantu pengenalan visual yang akurat di perangkat mobile.
3. **Ketergantungan Internet pada Model Cloud:** Menjalankan model deep learning di server eksternal menimbulkan latensi dan tidak dapat digunakan secara *offline* di lingkungan sekolah atau lapangan.

### Tujuan
- Membangun model **2D CNN** yang akurat (`>= 95%` validation accuracy) dan tahan terhadap variasi rotasi, ukuran, serta kemiringan tulisan tangan Aksara Jawa.
- Mengompresi model terlatih menjadi **TensorFlow Lite (`.tflite`, `1.11 MB`)** agar dapat berjalan secara **offline & real-time (*on-device*)** di aplikasi Android sebagai media bantu pembelajaran dan pelestarian Aksara Jawa.

---

## 2. Key Features

- **20-Class Aksara Jawa Classification:** Mengenali 20 karakter dasar Aksara Jawa (*Ha, Na, Ca, Ra, Ka, Da, Ta, Sa, Wa, La, Pa, Dha, Ja, Ya, Nya, Ma, Ga, Ba, Tha, Nga*).
- **Custom 5-Block 2D CNN Architecture:** Dirancang ringan untuk citra *grayscale* `224×224×1` dengan regularisasi `Dropout(0.5)` untuk mencegah *overfitting*.
- **High Generalization Accuracy:** Mencapai **`95.21%` training accuracy** dan **`95.39%` validation accuracy** (`val_loss = 0.1825`) hanya dalam 17 epoch.
- **On-Device Android Edge Deployment:** Model diekspor ke `model_aksara.tflite` (`1.11 MB`) dan diintegrasikan langsung di `aksarajawaapp/app/src/main/ml/` untuk inferensi *offline* tanpa memerlukan server eksternal.

---

## 3. Model Architecture

```text
Input (224 x 224 x 1, Grayscale, Rescaled 1/255)
  ├── Conv2D(16, 3x3, ReLU) -> MaxPool2D(2x2)
  ├── Conv2D(32, 3x3, ReLU) -> MaxPool2D(2x2)
  ├── Conv2D(32, 3x3, ReLU) -> MaxPool2D(2x2)
  ├── Conv2D(64, 3x3, ReLU) -> MaxPool2D(2x2)
  ├── Conv2D(64, 3x3, ReLU) -> MaxPool2D(2x2)
  ├── Flatten -> Dropout(0.5)
  ├── Dense(128, ReLU)
  └── Dense(20, Softmax) -> 20 Aksara Jawa Classes
```

- **Loss Function:** `categorical_crossentropy`
- **Optimizer:** `Adam`
- **Callback:** `CustomEarlyStopping` (otomatis berhenti saat `accuracy >= 0.95` dan `val_accuracy >= 0.95`)

---

## 4. Dataset & Preprocessing

| Parameter | Detail |
| :--- | :--- |
| **Total Citra** | `4.787` gambar *grayscale* (`224×224×1`) |
| **Train / Test Split** | `3.488` training · `1.299` testing |
| **Jumlah Kelas** | `20` kelas karakter Aksara Jawa (*Carakan*) |
| **Augmentasi Training** | `rescale=1/255`, `rotation_range=20°`, `zoom_range=0.2`, `shear_range=0.1` |

---

## 5. Evaluation & Results

| Metrik | Nilai Aktual (Epoch 17) |
| :--- | :---: |
| **Training Accuracy** | **`95.21%`** |
| **Training Loss** | `0.1441` |
| **Validation / Test Accuracy** | **`95.39%`** |
| **Validation / Test Loss** | **`0.1825`** |
| **Ukuran Model (Keras → TFLite)** | `3.39 MB` → **`1.11 MB`** (*kompresi ~3× untuk edge mobile*) |

---

## 6. Project Structure

```text
Aplikasi aksara jawa/
├── aksara jawa Clasification/
│   ├── Clasification_Aksara_Jawa.ipynb     # Eksperimen baseline CNN
│   ├── Clasification_Aksara_Jawa_1.ipynb   # Training final (95.39% val accuracy) & ekspor model
│   ├── model.h5                            # Bobot model format HDF5 (3.39 MB)
│   └── model.keras                         # Bobot model format Keras native (3.39 MB)
├── aksarajawaapp/                          # Proyek Android Studio (Kotlin / Gradle)
│   └── app/src/main/
│       ├── ml/model_aksara.tflite          # Model TensorFlow Lite terkompresi (1.11 MB)
│       ├── java/                           # Logika aplikasi & inferensi ML Model Binding
│       └── res/                            # UI layout & resource Android
└── README.md
```

---

## 7. How to Run

### A. Training & Evaluasi Model (Python / Jupyter)
1. Buka `aksara jawa Clasification/Clasification_Aksara_Jawa_1.ipynb` di Jupyter Notebook atau Google Colab.
2. Siapkan folder `datasetv4/training` dan `datasetv4/testing` berisi 20 subfolder kelas Aksara Jawa.
3. Jalankan seluruh sel untuk melatih CNN, mengevaluasi akurasi/loss, dan mengekspor `model.keras`, `model.h5`, serta `model_aksara.tflite`.

### B. Menjalankan Aplikasi Android
1. Buka folder `aksarajawaapp/` menggunakan **Android Studio**.
2. Sinkronisasi Gradle (`Sync Project with Gradle Files`).
3. Jalankan pada emulator atau perangkat Android fisik (`Run > Run app`).

---

## 8. Technologies

- **Deep Learning & Computer Vision:** Python, TensorFlow, Keras, TensorFlow Lite (TFLite), NumPy, Matplotlib
- **Mobile Edge Deployment:** Android Studio, Kotlin, Gradle, Android ML Model Binding
