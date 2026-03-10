import streamlit as st
import pandas as pd
import mysql.connector
import joblib
import numpy as np

# Load model & tools
model = joblib.load('model/random_forest_genset.pkl')
scaler = joblib.load('scaler.pkl')
le = joblib.load('label_encoder.pkl')

# Streamlit UI
st.set_page_config(page_title="Prediksi Status Genset", layout="centered")
st.title("⚡ Prediksi Status Genset")
st.markdown("Membaca data sensor terbaru dari database dan memprediksi status genset.")

# Tombol prediksi
if st.button("Prediksi Data baru"):

    try:
        # Koneksi ke MySQL
        db = mysql.connector.connect(
            host="localhost",
            user="root",
            password="",
            database="genset"
        )
        cursor = db.cursor()

        # Ambil data sensor terbaru
        cursor.execute("""
        SELECT id, oil_pressure, coolant_temp, engine_RPM, vibration,
               baterei, genset_voltage, genset_current,
               genset_frekuensi, genset_power
        FROM sensor
        ORDER BY timestamp DESC
        LIMIT 1
        """)
        row = cursor.fetchone()

        if row:
            sensor_id = row[0]
            columns_raw = [
                'oil_pressure', 'coolant_temp', 'engine_RPM', 'vibration',
                'baterei', 'genset_voltage', 'genset_current',
                'genset_frekuensi', 'genset_power'
            ]
            df_raw = pd.DataFrame([row[1:]], columns=columns_raw)

            # Rename agar cocok dengan model
            df_input = df_raw.rename(columns={
                'oil_pressure': 'oilPressure',
                'coolant_temp': 'coolantTemperature',
                'engine_RPM': 'engineRPM',
                'vibration': 'engineVibration',
                'baterei': 'batteryVoltageDC',
                'genset_voltage': 'gensetVoltageAC',
                'genset_current': 'gensetCurrentAC',
                'genset_frekuensi': 'gensetFrequencyAC',
                'genset_power': 'gensetPowerAC'
            })

            # Tampilkan input
            st.subheader("📥 Data Sensor Terbaru")
            st.dataframe(df_input)

            # Prediksi
            input_scaled = scaler.transform(df_input)
            prediction = model.predict(input_scaled)[0]
            label = le.inverse_transform([prediction])[0]
            st.success(f"✅ Status Genset: **{label}**")

            # Simpan ke sensor_prediksi
            insert_sql = """
            INSERT INTO sensor_prediksi (
                oilPressure, coolantTemperature, engineRPM, engineVibration,
                batteryVoltageDC, gensetVoltageAC, gensetCurrentAC,
                gensetFrequencyAC, gensetPowerAC, status_prediksi
            ) VALUES (%s, %s, %s, %s, %s, %s, %s, %s, %s, %s)
            """

            # Konversi nilai ke tipe Python asli
            cleaned_values = (
                float(df_input['oilPressure'].values[0]),
                float(df_input['coolantTemperature'].values[0]),
                int(df_input['engineRPM'].values[0]),
                int(df_input['engineVibration'].values[0]),
                float(df_input['batteryVoltageDC'].values[0]),
                float(df_input['gensetVoltageAC'].values[0]),
                float(df_input['gensetCurrentAC'].values[0]),
                float(df_input['gensetFrequencyAC'].values[0]),
                float(df_input['gensetPowerAC'].values[0]),
                str(label)
            )

            cursor.execute(insert_sql, cleaned_values)
            db.commit()
            st.info("📥 Hasil prediksi disimpan ke tabel `sensor_prediksi`.")

        else:
            st.warning("⚠️ Tidak ada data ditemukan di tabel sensor.")

        cursor.close()
        db.close()

    except mysql.connector.Error as err:
        st.error(f"❌ Database Error: {err}")
    except Exception as e:
        st.error(f"❌ Error: {e}")
else:
    st.info("Klik tombol **Prediksi Sekarang** untuk memulai prediksi.")
