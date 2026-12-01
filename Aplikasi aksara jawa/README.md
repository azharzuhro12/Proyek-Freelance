# Aksara Jawa Recognition App (Deep Learning CNN & On-Device Android TFLite)

![TensorFlow](https://img.shields.io/badge/Deep%20Learning-TensorFlow%20%2F%20Keras-FF6F00?logo=tensorflow)
![TFLite](https://img.shields.io/badge/Edge%20Deployment-TensorFlow%20Lite%20(1.1MB)-FFA000)
![Android](https://img.shields.io/badge/Mobile-Android%20Kotlin-3DDC84?logo=android)
![Accuracy](https://img.shields.io/badge/Val%20Accuracy-95.39%25-brightgreen)

---

## 1. Project Overview

**Aksara Jawa Recognition App** adalah sistem **Computer Vision & Deep Learning** end-to-end untuk mengklasifikasikan 20 karakter dasar **Aksara Jawa (*Carakan*)** dari citra tulisan tangan/cetak dan menerapkannya secara *on-device* (offline, latensi rendah) pada aplikasi mobile **Android (Kotlin)** menggunakan **TensorFlow Lite (TFLite)**.

Proyek ini mencakup seluruh siklus R&D Computer Vision: persiapan & augmentasi dataset citra, perancangan arsitektur **5-Block 2D CNN**, pelatihan dengan *custom early stopping*, konversi/kompresi bobot dari / () menjadi  ( — kompresi **3×**), hingga integrasi langsung ke aplikasi Android melalui **Android ML Model Binding**.

---

## 2. Key Features

- **20-Class Aksara Jawa Classification:** Mengenali 20 karakter dasar Aksara Jawa (*Ha, Na, Ca, Ra, Ka, Da, Ta, Sa, Wa, La, Pa, Dha, Ja, Ya, Nya, Ma, Ga, Ba, Tha, Nga*).
- **Custom 5-Block 2D CNN Architecture:** Dirancang ringan untuk citra *grayscale*  dengan regularisasi  untuk mencegah *overfitting*.
- **High Generalization Accuracy:** Mencapai ** training accuracy** dan ** validation accuracy** () hanya dalam 17 epoch.
- **On-Device Android Edge Deployment:** Model diekspor ke  () dan diintegrasikan langsung di  untuk inferensi *offline* tanpa memerlukan server eksternal.

---

## 3. Model Architecture



- **Loss Function:** 
- **Optimizer:** 
- **Callback:**  (otomatis berhenti saat  dan )

---

## 4. Dataset & Preprocessing

| Parameter | Detail |
| :--- | :--- |
| **Total Citra** |  gambar *grayscale* () |
| **Train / Test Split** |  training ·  testing |
| **Jumlah Kelas** |  kelas karakter Aksara Jawa (*Carakan*) |
| **Augmentasi Training** | , , ,  |

---

## 5. Evaluation & Results

| Metrik | Nilai Aktual (Epoch 17) |
| :--- | :---: |
| **Training Accuracy** | **** |
| **Training Loss** |  |
| **Validation / Test Accuracy** | **** |
| **Validation / Test Loss** | **** |
| **Ukuran Model (Keras → TFLite)** |  → **** (*kompresi ~3× untuk edge mobile*) |

---

## 6. Project Structure



---

## 7. How to Run

### A. Training & Evaluasi Model (Python / Jupyter)
1. Buka  di Jupyter Notebook atau Google Colab.
2. Siapkan folder  dan  berisi 20 subfolder kelas Aksara Jawa.
3. Jalankan seluruh sel untuk melatih CNN, mengevaluasi akurasi/loss, dan mengekspor , , serta .

### B. Menjalankan Aplikasi Android
1. Buka folder  menggunakan **Android Studio**.
2. Sinkronisasi Gradle ().
3. Jalankan pada emulator atau perangkat Android fisik ().

---

## 8. Technologies

- **Deep Learning & Computer Vision:** Python, TensorFlow, Keras, TensorFlow Lite (TFLite), NumPy, Matplotlib
- **Mobile Edge Deployment:** Android Studio, Kotlin, Gradle, Android ML Model Binding
