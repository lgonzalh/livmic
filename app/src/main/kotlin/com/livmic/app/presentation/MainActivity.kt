package com.livmic.app.presentation

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.widget.CompoundButton
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModelProvider
import com.livmic.app.R
import com.livmic.app.databinding.ActivityMainBinding
import com.livmic.app.di.AppModule

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private lateinit var viewModel: MainViewModel
    private lateinit var appModule: AppModule

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(false)
        supportActionBar?.setDisplayShowHomeEnabled(false)

        appModule = AppModule(application)
        viewModel = ViewModelProvider(this, MainViewModelFactory(
            application,
            appModule.audioUseCase,
            appModule.bluetoothUseCase,
            appModule.permissionUseCase(this)
        ))[MainViewModel::class.java]

        binding.toolbar.setOnMenuItemClickListener { item ->
            if (item.itemId == R.id.action_about) {
                openAbout()
                true
            } else false
        }

        binding.switchPower.setOnCheckedChangeListener { _, isChecked ->
            viewModel.toggleStreaming()
        }

        binding.btnOpenBt.setOnClickListener { viewModel.openBtSettings() }

        viewModel.isStreaming.observe(this) { streaming ->
            binding.switchPower.setOnCheckedChangeListener(null)
            binding.switchPower.isChecked = streaming
            binding.switchPower.setOnCheckedChangeListener { _, isChecked ->
                if (isChecked != streaming) viewModel.toggleStreaming()
            }
            val label = if (streaming) getString(R.string.status_streaming) else getString(R.string.status_idle)
            binding.toolbar.subtitle = label
            binding.tvPowerState.text = label
        }

        viewModel.btConnected.observe(this) { connected ->
            val subtitle = binding.cardBluetooth.findViewById<android.widget.TextView>(R.id.tv_bt_subtitle)
            subtitle.text = if (connected) getString(R.string.bt_connected, viewModel.btDeviceName.value)
            else getString(R.string.bt_disconnected)
            binding.btnOpenBt.visibility = if (connected) android.view.View.GONE else android.view.View.VISIBLE
            binding.ivBtIcon.setImageResource(if (connected) R.drawable.bluetooth_on else R.drawable.bluetooth_off)
            val title = binding.cardBluetooth.findViewById<android.widget.TextView>(R.id.tv_bt_title)
            title.text = if (connected) getString(R.string.bt_connected, viewModel.btDeviceName.value)
            else getString(R.string.bt_disconnected)
        }

        viewModel.btDeviceName.observe(this) { name ->
            if (viewModel.btConnected.value == true) {
                binding.cardBluetooth.findViewById<android.widget.TextView>(R.id.tv_bt_title)
                    .text = getString(R.string.bt_connected, name)
            }
        }

        viewModel.micLevel.observe(this) { level ->
            val container = binding.levelMeterContainer
            val fill = binding.levelFill
            val h = container.height.coerceAtLeast(resources.getDimensionPixelSize(R.dimen.level_meter_height))
            val newHeight = (h * level.coerceIn(0f, 1f)).toInt().coerceAtLeast(1)
            fill.layoutParams.height = newHeight
            fill.requestLayout()
        }

        binding.sliderGain.valueFrom = 0.1f
        binding.sliderGain.valueTo = 3.0f
        binding.sliderGain.value = 1.0f

        binding.sliderVolume.valueFrom = 0f
        binding.sliderVolume.valueTo = 1f
        binding.sliderVolume.value = 1.0f

        viewModel.gain.observe(this) { value ->
            binding.sliderGain.value = value
        }

        viewModel.volume.observe(this) { value ->
            binding.sliderVolume.value = value
        }

        binding.sliderGain.addOnSliderTouchListener(
            object : com.google.android.material.slider.Slider.OnSliderTouchListener {
                override fun onStartTrackingTouch(slider: com.google.android.material.slider.Slider) {}
                override fun onStopTrackingTouch(slider: com.google.android.material.slider.Slider) {
                    viewModel.setGain(slider.value.toFloat())
                }
            }
        )

        binding.sliderVolume.addOnSliderTouchListener(
            object : com.google.android.material.slider.Slider.OnSliderTouchListener {
                override fun onStartTrackingTouch(slider: com.google.android.material.slider.Slider) {}
                override fun onStopTrackingTouch(slider: com.google.android.material.slider.Slider) {
                    viewModel.setVolume(slider.value.toFloat())
                }
            }
        )

        binding.switchMixBluetooth.setChecked(viewModel.mixWithBluetooth.value ?: false)
        updateMixDesc(viewModel.mixWithBluetooth.value ?: false)
        binding.switchMixBluetooth.setOnCheckedChangeListener { _, isChecked ->
            viewModel.setMixWithBluetooth(isChecked)
        }

        viewModel.mixWithBluetooth.observe(this) { enabled ->
            if (binding.switchMixBluetooth.isChecked != enabled) {
                binding.switchMixBluetooth.setOnCheckedChangeListener(null)
                binding.switchMixBluetooth.isChecked = enabled
                binding.switchMixBluetooth.setOnCheckedChangeListener { _, checked ->
                    viewModel.setMixWithBluetooth(checked)
                }
            }
            updateMixDesc(enabled)
        }

        viewModel.permissionsGranted.observe(this) { granted ->
            if (!granted) requestPermissions()
        }

        checkPermissions()
    }

    private fun checkPermissions() {
        val perms = arrayOf(
            Manifest.permission.RECORD_AUDIO,
            Manifest.permission.BLUETOOTH_CONNECT,
            Manifest.permission.BLUETOOTH_SCAN,
            Manifest.permission.MODIFY_AUDIO_SETTINGS,
            Manifest.permission.POST_NOTIFICATIONS
        )
        val allGranted = perms.all { ContextCompat.checkSelfPermission(this, it) == PackageManager.PERMISSION_GRANTED }
        viewModel.permissionsGranted.value = allGranted
    }

    private fun requestPermissions() {
        ActivityCompat.requestPermissions(
            this,
            arrayOf(
                Manifest.permission.RECORD_AUDIO,
                Manifest.permission.BLUETOOTH_CONNECT,
                Manifest.permission.BLUETOOTH_SCAN,
                Manifest.permission.MODIFY_AUDIO_SETTINGS,
                Manifest.permission.POST_NOTIFICATIONS
            ),
            1001
        )
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == 1001) {
            val allGranted = grantResults.all { it == PackageManager.PERMISSION_GRANTED }
            viewModel.permissionsGranted.value = allGranted
            if (allGranted && binding.switchPower.isChecked) {
                viewModel.toggleStreaming()
            }
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.updateBtState()
        viewModel.checkPermissions()
    }

    private fun updateMixDesc(enabled: Boolean) {
        binding.tvMixDesc.text = if (enabled) getString(R.string.mix_desc_on) else getString(R.string.mix_desc_off)
    }

    override fun onDestroy() {
        super.onDestroy()
        appModule.release()
    }

    private fun openAbout() {
        val intent = android.content.Intent(this, AboutActivity::class.java)
        startActivity(intent)
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.main_menu, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == R.id.action_about) {
            openAbout()
            return true
        }
        return super.onOptionsItemSelected(item)
    }
}
