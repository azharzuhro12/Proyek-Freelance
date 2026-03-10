package com.example.ocraksarajawa

import android.Manifest
import android.app.AlertDialog
import android.content.ClipData
import android.content.ClipboardManager
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.*
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.util.Log
import android.view.Surface
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.camera.core.*
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.example.ocraksarajawa.ml.ModelAksara
import com.google.android.material.bottomsheet.BottomSheetDialog
import org.tensorflow.lite.DataType
import org.tensorflow.lite.support.tensorbuffer.TensorBuffer
import java.io.*
import java.nio.ByteBuffer
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors

class CameraActivity : AppCompatActivity() {

    private lateinit var previewView: PreviewView
    private lateinit var cameraExecutor: ExecutorService
    private var imageCapture: ImageCapture? = null
    private lateinit var buttonGallery: ImageButton
    private var loadingDialog: BottomSheetDialog? = null

    override fun onBackPressed() {
        super.onBackPressed()
        val intent = Intent(this, MainActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
        startActivity(intent)
        finish()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_camera)

        previewView = findViewById(R.id.previewView)
        val buttonCapture: ImageButton = findViewById(R.id.buttonCapture)
        buttonGallery = findViewById(R.id.buttonGallery)

        if (allPermissionsGranted()) {
            startCamera()
        } else {
            ActivityCompat.requestPermissions(this, REQUIRED_PERMISSIONS, REQUEST_CODE_PERMISSIONS)
        }

        buttonCapture.setOnClickListener { takePhoto() }
        buttonGallery.setOnClickListener { openGallery() }

        cameraExecutor = Executors.newSingleThreadExecutor()
    }

    private fun startCamera() {
        val cameraProviderFuture = ProcessCameraProvider.getInstance(this)
        cameraProviderFuture.addListener({
            val cameraProvider = cameraProviderFuture.get()

            val preview = Preview.Builder()
                .setTargetRotation(windowManager.defaultDisplay.rotation)
                .build().also {
                    it.setSurfaceProvider(previewView.surfaceProvider)
                }

            imageCapture = ImageCapture.Builder()
                .setTargetRotation(Surface.ROTATION_0)
                .build()

            val cameraSelector = CameraSelector.DEFAULT_BACK_CAMERA

            try {
                cameraProvider.unbindAll()
                cameraProvider.bindToLifecycle(this, cameraSelector, preview, imageCapture)
            } catch (e: Exception) {
                Log.e("CameraActivity", "Use case binding failed", e)
            }
        }, ContextCompat.getMainExecutor(this))
    }

    private fun takePhoto() {
        val imageCapture = imageCapture ?: return

        imageCapture.takePicture(ContextCompat.getMainExecutor(this), object : ImageCapture.OnImageCapturedCallback() {
            override fun onCaptureSuccess(image: ImageProxy) {
                val bitmap = imageProxyToBitmap(image)
                val croppedBitmap = cropToScannerArea(bitmap)
                showImagePopup(croppedBitmap)
                saveImageToGallery(croppedBitmap)
                image.close()
            }

            override fun onError(exc: ImageCaptureException) {
                Log.e("CameraActivity", "Photo capture failed: ${exc.message}", exc)
            }
        })
    }

    private fun showImagePopup(bitmap: Bitmap) {
        val imageView = ImageView(this).apply {
            setImageBitmap(bitmap)
            adjustViewBounds = true
        }

        AlertDialog.Builder(this)
            .setTitle("Preview Gambar")
            .setView(imageView)
            .setPositiveButton("OK") { dialog, _ ->
                dialog.dismiss()
                predictWithTFLite(bitmap)
            }
            .show()
    }

    private fun predictWithTFLite(bitmap: Bitmap) {
        try {
            val model = ModelAksara.newInstance(this)
            val byteBuffer = convertBitmapToByteBuffer(bitmap)
            val inputFeature0 = TensorBuffer.createFixedSize(intArrayOf(1, 224, 224, 1), DataType.FLOAT32)
            inputFeature0.loadBuffer(byteBuffer)

            val outputs = model.process(inputFeature0)
            val outputFeature0 = outputs.outputFeature0AsTensorBuffer
            val outputArray = outputFeature0.floatArray

            val predictedIndex = outputArray.indices.maxByOrNull { outputArray[it] } ?: -1
            val labels = listOf("ba", "ca", "da", "dha", "ga", "ha", "ja", "ka", "la", "ma",
                "na", "nga", "nya", "pa", "ra", "sa", "ta", "tha", "wa", "ya")

            val predictedLabel = if (predictedIndex in labels.indices) labels[predictedIndex] else "Tidak dikenal"

            showResultPopup(predictedLabel)

            model.close()
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(this, "Gagal memproses prediksi", Toast.LENGTH_SHORT).show()
        }
    }

    private fun convertBitmapToByteBuffer(bitmap: Bitmap): ByteBuffer {
        val inputSize = 224
        val byteBuffer = ByteBuffer.allocateDirect(4 * inputSize * inputSize * 1)
        byteBuffer.order(java.nio.ByteOrder.nativeOrder())

        val resizedBitmap = Bitmap.createScaledBitmap(bitmap, inputSize, inputSize, true)
        val pixels = IntArray(inputSize * inputSize)
        resizedBitmap.getPixels(pixels, 0, inputSize, 0, 0, inputSize, inputSize)

        for (pixel in pixels) {
            val r = (pixel shr 16 and 0xFF)
            val g = (pixel shr 8 and 0xFF)
            val b = (pixel and 0xFF)
            val gray = (r + g + b) / 3f / 255f
            byteBuffer.putFloat(gray)
        }

        return byteBuffer
    }

    private fun cropToScannerArea(bitmap: Bitmap): Bitmap {
        val overlayWidth = previewView.width * 0.5
        val overlayHeight = previewView.height * 0.15
        val scaleX = bitmap.width.toFloat() / previewView.width
        val scaleY = bitmap.height.toFloat() / previewView.height

        val cropX = ((previewView.width - overlayWidth) / 2 * scaleX).toInt()
        val cropY = ((previewView.height - overlayHeight) / 2 * scaleY).toInt()
        val cropWidth = (overlayWidth * scaleX).toInt()
        val cropHeight = (overlayHeight * scaleY).toInt()

        return Bitmap.createBitmap(
            bitmap,
            cropX.coerceAtLeast(0),
            cropY.coerceAtLeast(0),
            cropWidth.coerceAtMost(bitmap.width - cropX),
            cropHeight.coerceAtMost(bitmap.height - cropY)
        )
    }

    private fun imageProxyToBitmap(image: ImageProxy): Bitmap {
        val buffer: ByteBuffer = image.planes[0].buffer
        val bytes = ByteArray(buffer.remaining())
        buffer.get(bytes)
        val bitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
        val rotation = image.imageInfo.rotationDegrees
        val matrix = Matrix()
        matrix.postRotate(rotation.toFloat())
        return Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
    }

    private fun showResultPopup(text: String) {
        showResultBottomSheet(text)
    }

    private fun showResultBottomSheet(result: String) {
        val bottomSheetView = layoutInflater.inflate(R.layout.bottom_sheet_result, null)

        val textViewResult = bottomSheetView.findViewById<TextView>(R.id.tvResult)
        val btnCopy = bottomSheetView.findViewById<ImageView>(R.id.btnCopy)
        textViewResult.text = result

        btnCopy.setOnClickListener {
            val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            val clip = ClipData.newPlainText("Hasil OCR", result)
            clipboard.setPrimaryClip(clip)
            Toast.makeText(this, "Teks berhasil disalin!", Toast.LENGTH_SHORT).show()
        }

        BottomSheetDialog(this).apply {
            setContentView(bottomSheetView)
            show()
        }
    }

    private fun saveImageToGallery(bitmap: Bitmap) {
        val contentValues = ContentValues().apply {
            put(MediaStore.Images.Media.DISPLAY_NAME, "cropped_image_${System.currentTimeMillis()}.jpg")
            put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
            put(MediaStore.Images.Media.RELATIVE_PATH, "Pictures/OCR_AksaraJawa")
        }

        val uri = contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, contentValues)
        uri?.let {
            contentResolver.openOutputStream(it)?.use { outputStream ->
                bitmap.compress(Bitmap.CompressFormat.JPEG, 100, outputStream)
                Toast.makeText(this, "Gambar berhasil disimpan", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun openGallery() {
        val intent = Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI)
        startActivityForResult(intent, REQUEST_CODE_GALLERY)
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == REQUEST_CODE_GALLERY && resultCode == RESULT_OK) {
            data?.data?.let { uri ->
                val bitmap = uriToBitmap(uri)
                bitmap?.let {
                    predictWithTFLite(it)
                }
            }
        }
    }

    private fun uriToBitmap(uri: Uri): Bitmap? {
        return try {
            val inputStream = contentResolver.openInputStream(uri)
            BitmapFactory.decodeStream(inputStream)
        } catch (e: IOException) {
            e.printStackTrace()
            null
        }
    }

    private fun allPermissionsGranted(): Boolean {
        return REQUIRED_PERMISSIONS.all {
            ContextCompat.checkSelfPermission(baseContext, it) == PackageManager.PERMISSION_GRANTED
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        cameraExecutor.shutdown()
    }

    companion object {
        private const val REQUEST_CODE_PERMISSIONS = 10
        private const val REQUEST_CODE_GALLERY = 20
        private val REQUIRED_PERMISSIONS = arrayOf(Manifest.permission.CAMERA)
    }
}