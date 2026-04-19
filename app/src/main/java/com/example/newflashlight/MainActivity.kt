package com.example.newflashlight

import android.Manifest
import android.content.Context
import android.content.SharedPreferences
import android.content.pm.PackageManager
import android.hardware.camera2.CameraAccessException
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.os.Build
import android.os.Bundle
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.widget.ImageButton
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat

/**
 * Main screen of the flashlight app.
 * Provides a large button to toggle the flashlight and keeps the UI in sync with the widget.
 */
class MainActivity : AppCompatActivity() {

    private lateinit var cameraManager: CameraManager
    private var cameraId: String? = null
    private var isFlashOn = false

    private lateinit var btnToggle: ImageButton
    private lateinit var tvStatus: TextView
    private lateinit var prefs: SharedPreferences

    // Listener that observes changes in SharedPreferences.
    // This ensures the UI updates immediately if the flashlight is toggled via the widget.
    private val prefsListener =
        SharedPreferences.OnSharedPreferenceChangeListener { sharedPrefs, key ->
            if (key == KEY_FLASH_STATE) {
                val newState = sharedPrefs.getBoolean(KEY_FLASH_STATE, false)
                if (newState != isFlashOn) {
                    isFlashOn = newState
                    runOnUiThread { updateUI() }
                }
            }
        }

    companion object {
        private const val CAMERA_PERMISSION_CODE = 100
        const val PREFS_NAME = "flashlight_prefs"
        const val KEY_FLASH_STATE = "flash_state"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        btnToggle = findViewById(R.id.btn_toggle)
        tvStatus = findViewById(R.id.tv_status)
        prefs = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

        initCamera()

        // Request camera permission if it hasn't been granted yet
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
            != PackageManager.PERMISSION_GRANTED
        ) {
            ActivityCompat.requestPermissions(
                this,
                arrayOf(Manifest.permission.CAMERA),
                CAMERA_PERMISSION_CODE
            )
        }

        btnToggle.setOnClickListener {
            toggleFlashlight()
            vibrateClick()
        }
    }

    override fun onResume() {
        super.onResume()
        // Read the actual state (it might have been changed via the widget while the app was paused)
        isFlashOn = prefs.getBoolean(KEY_FLASH_STATE, false)
        updateUI()
        prefs.registerOnSharedPreferenceChangeListener(prefsListener)
    }

    override fun onPause() {
        super.onPause()
        // Unregister the listener to avoid unnecessary updates while in the background
        prefs.unregisterOnSharedPreferenceChangeListener(prefsListener)
    }

    /**
     * Initializes the camera manager and finds the ID of a camera with an available flash.
     */
    private fun initCamera() {
        cameraManager = getSystemService(Context.CAMERA_SERVICE) as CameraManager
        try {
            cameraId = cameraManager.cameraIdList.firstOrNull { id ->
                cameraManager.getCameraCharacteristics(id)
                    .get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true
            }
        } catch (e: CameraAccessException) {
            e.printStackTrace()
            Toast.makeText(this, "Камера недоступна", Toast.LENGTH_SHORT).show()
        }
    }

    /**
     * Toggles the flashlight on or off.
     * Updates the UI, saves the state, and notifies the widget.
     */
    private fun toggleFlashlight() {
        if (cameraId == null) {
            Toast.makeText(this, "Вспышка не найдена", Toast.LENGTH_SHORT).show()
            return
        }

        // Double-check camera permission before attempting to use the flash
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
            != PackageManager.PERMISSION_GRANTED
        ) {
            ActivityCompat.requestPermissions(
                this,
                arrayOf(Manifest.permission.CAMERA),
                CAMERA_PERMISSION_CODE
            )
            return
        }

        try {
            isFlashOn = !isFlashOn
            cameraManager.setTorchMode(cameraId!!, isFlashOn)
            prefs.edit().putBoolean(KEY_FLASH_STATE, isFlashOn).apply()
            updateUI()

            // Notify the widget to update its visual state
            FlashlightWidget.updateAllWidgets(this)

        } catch (e: CameraAccessException) {
            e.printStackTrace()
            Toast.makeText(this, "Ошибка управления вспышкой", Toast.LENGTH_SHORT).show()
        }
    }

    /**
     * Updates the visual elements (button image, background, and status text)
     * to reflect the current flashlight state.
     */
    private fun updateUI() {
        if (isFlashOn) {
            btnToggle.setBackgroundResource(R.drawable.btn_bg_on)
            btnToggle.setImageResource(R.drawable.btn_on)
            tvStatus.text = "ВКЛ"
            tvStatus.setTextColor(ContextCompat.getColor(this, R.color.green))
        } else {
            btnToggle.setBackgroundResource(R.drawable.btn_bg_off)
            btnToggle.setImageResource(R.drawable.btn_off)
            tvStatus.text = "ВЫКЛ"
            tvStatus.setTextColor(ContextCompat.getColor(this, R.color.red))
        }
    }

    /**
     * Provides haptic feedback when the toggle button is pressed.
     * Handles different vibration methods depending on the Android version.
     */
    private fun vibrateClick() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            // Modern vibration API for Android 12+
            val vibratorManager =
                getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
            val vibrator = vibratorManager.defaultVibrator
            vibrator.vibrate(VibrationEffect.createOneShot(50, VibrationEffect.DEFAULT_AMPLITUDE))
        } else {
            // Legacy vibration API for older Android versions
            @Suppress("DEPRECATION")
            val vibrator = getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator.vibrate(
                    VibrationEffect.createOneShot(50, VibrationEffect.DEFAULT_AMPLITUDE)
                )
            } else {
                @Suppress("DEPRECATION")
                vibrator.vibrate(50)
            }
        }
    }

    /**
     * Handles the result of the camera permission request.
     */
    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == CAMERA_PERMISSION_CODE) {
            if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                Toast.makeText(this, "Разрешение получено", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(this, "Нужно разрешение камеры", Toast.LENGTH_LONG).show()
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        // Intentionally NOT turning off the flashlight here.
        // The user might be controlling it via the widget while the app is closed.
    }
}