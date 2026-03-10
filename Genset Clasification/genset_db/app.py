import streamlit as st
import pandas as pd
import mysql.connector
import joblib
import numpy as np

# Load model 
model = joblib.load('model/random_forest_genset.pkl')
scaler = joblib.load('scaler.pkl')
le = joblib.load('label_encoder.pkl')

# Konfigurasi Streamlit
st.set_page_config(page_title="Prediksi Status Genset", layout="centered")
st.title("⚡ Prediksi Status Genset")
st.markdown("Ambil data sensor terbaru dari database dan prediksi statusnya.")

# Tombol prediksi
if st.button("Prediksi Sekarang"):

    try:
        # Koneksi ke database MySQL
        db = mysql.connector.connect(
            host="localhost",
            user="root",
            password="",
            database="genset"
        )
        cursor = db.cursor()

        # Ambil 1 data sensor terbaru
        cursor.execute("""
            SELECT id, oil_pressure, coolant_temp, engine_RPM, vibration,
                   baterei, genset_voltage, genset_current,
                   genset_frekuensi, genset_power, fuel_level, hours_meter
            FROM sensor
            ORDER BY timestamp DESC
            LIMIT 1
        """)
        row = cursor.fetchone()

        if row:
            columns_raw = [
                'oil_pressure', 'coolant_temp', 'engine_RPM', 'vibration',
                'baterei', 'genset_voltage', 'genset_current',
                'genset_frekuensi', 'genset_power', 'fuel_level', 'hours_meter'
            ]
            df_raw = pd.DataFrame([row[1:]], columns=columns_raw)

            # Ubah nama kolom agar cocok dengan model
            df_input = df_raw.rename(columns={
                'oil_pressure': 'oilPressure',
                'coolant_temp': 'coolantTemperature',
                'engine_RPM': 'engineRPM',
                'vibration': 'engineVibration',
                'baterei': 'batteryVoltageDC',
                'genset_voltage': 'gensetVoltageAC',
                'genset_current': 'gensetCurrentAC',
                'genset_frekuensi': 'gensetFrequencyAC',
                'genset_power': 'gensetPowerAC',
                'fuel_level': 'fuelLevel',
                'hours_meter': 'hoursMeter'
            })

            # Tampilkan data
            st.subheader("Data Sensor Terbaru")
            st.dataframe(df_input)

            # Prediksi
            model_input = df_input[[
                'oilPressure', 'coolantTemperature', 'engineRPM', 'engineVibration',
                'batteryVoltageDC', 'gensetVoltageAC', 'gensetCurrentAC',
                'gensetFrequencyAC', 'gensetPowerAC', 'fuelLevel', 'hoursMeter'
            ]]
            input_scaled = scaler.transform(model_input)
            prediction = model.predict(input_scaled)[0]
            label = le.inverse_transform([prediction])[0]

            st.success(f"Status Genset: **{label}**")

            # Simpan hasil ke sensor_prediksi
            insert_sql = """
                INSERT INTO sensor_prediksi (
                    oil_pressure, coolant_temp, engine_RPM, vibration,
                    baterei, fuel_level, hours_meter,
                    genset_voltage, genset_current, genset_frekuensi, genset_power,
                    status_prediksi
                ) VALUES (%s, %s, %s, %s, %s, %s, %s, %s, %s, %s, %s, %s)
            """

            values = (
                float(df_input['oilPressure'][0]),
                float(df_input['coolantTemperature'][0]),
                int(df_input['engineRPM'][0]),
                int(df_input['engineVibration'][0]),
                float(df_input['batteryVoltageDC'][0]),
                float(df_input['gensetVoltageAC'][0]),
                float(df_input['gensetCurrentAC'][0]),
                float(df_input['gensetFrequencyAC'][0]),
                float(df_input['gensetPowerAC'][0]),
                float(df_input['fuelLevel'][0]),
                float(df_input['hoursMeter'][0]),
                str(label)
            )
            cursor.execute(insert_sql, values)
            db.commit()

            st.info("📊 Data dan hasil prediksi berhasil disimpan ke `sensor_prediksi`.")

        else:
            st.warning("Tidak ditemukan data di tabel `sensor`.")

        cursor.close()
        db.close()

    except mysql.connector.Error as err:
        st.error(f"Kesalahan Database: {err}")
    except Exception as e:
        st.error(f"Kesalahan Umum: {e}")

else:
    st.info("Klik **Prediksi Sekarang** untuk memulai.")
