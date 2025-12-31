package com.smartcharge.alert.ui

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import android.os.Build
import android.os.Bundle
import android.os.PowerManager
import android.provider.Settings
import android.net.Uri
import android.media.RingtoneManager
import android.util.Log
import android.widget.SeekBar
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.smartcharge.alert.R
import com.smartcharge.alert.databinding.ActivityMainBinding
import com.smartcharge.alert.service.BatteryMonitorService
import com.smartcharge.alert.repository.BatteryRepository
import com.smartcharge.alert.model.ChargingLog
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var repository: BatteryRepository
    private var targetPercentage = 80
    private var currentBatteryPct = 0

    private val ringtonePickerLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK) {
            val uri = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                result.data?.getParcelableExtra(RingtoneManager.EXTRA_RINGTONE_PICKED_URI, Uri::class.java)
            } else {
                @Suppress("DEPRECATION")
                result.data?.getParcelableExtra<Uri>(RingtoneManager.EXTRA_RINGTONE_PICKED_URI)
            }
            if (uri != null) {
                repository.setRingtoneUri(uri.toString())
                Toast.makeText(this, "Alarm sound updated!", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private val batteryReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            val level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
            val scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, -1)
            val batteryPct = (level * 100 / scale.toFloat()).toInt()
            
            val status = intent.getIntExtra(BatteryManager.EXTRA_STATUS, -1)
            val isCharging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
                            status == BatteryManager.BATTERY_STATUS_FULL

            if (::binding.isInitialized) {
                currentBatteryPct = batteryPct
                binding.batteryProgress.progress = batteryPct
                binding.textBatteryPercentage.text = "$batteryPct%"
                binding.textStatus.text = if (isCharging) "Charging" else "Not Charging"
                
                // Real-time update logic for SeekBar
                updateSeekBarConstraints()
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        setTheme(R.style.Theme_SmartChargeAlert)
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        repository = BatteryRepository(this)
        targetPercentage = repository.getTargetPercentage()
        binding.seekBarTarget.progress = targetPercentage
        binding.textTargetValue.text = "Target: $targetPercentage%"

        setupListeners()
        registerReceiver(batteryReceiver, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        
        requestIgnoreBatteryOptimizations()
        updateUIState()
    }

    override fun onResume() {
        super.onResume()
        updateUIState()
    }

    private fun setupListeners() {
        binding.seekBarTarget.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                val minAllowed = currentBatteryPct + 1
                if (progress < minAllowed && fromUser) {
                    binding.seekBarTarget.progress = minAllowed
                    targetPercentage = minAllowed
                } else {
                    targetPercentage = progress
                }
                binding.textTargetValue.text = "Target: $targetPercentage%"
                repository.setTargetPercentage(targetPercentage)
            }
            override fun onStartTrackingTouch(seekBar: SeekBar?) {}
            override fun onStopTrackingTouch(seekBar: SeekBar?) {}
        })

        setupPresetButtons()

        binding.btnSelectRingtone.setOnClickListener {
            val intent = Intent(RingtoneManager.ACTION_RINGTONE_PICKER).apply {
                putExtra(RingtoneManager.EXTRA_RINGTONE_TYPE, RingtoneManager.TYPE_ALARM)
                putExtra(RingtoneManager.EXTRA_RINGTONE_TITLE, "Select Alarm Sound")
                putExtra(RingtoneManager.EXTRA_RINGTONE_EXISTING_URI, repository.getRingtoneUri()?.let { Uri.parse(it) })
            }
            ringtonePickerLauncher.launch(intent)
        }

        binding.btnToggleService.setOnClickListener {
            if (BatteryMonitorService.isRunning) {
                stopMonitoring()
            } else {
                startMonitoring()
            }
        }
    }

    private fun setupPresetButtons() {
        val buttons = mapOf(
            binding.btn60 to 60,
            binding.btn80 to 80,
            binding.btn85 to 85,
            binding.btn90 to 90,
            binding.btn95 to 95
        )

        buttons.forEach { (button, value) ->
            // Initial state
            button.isEnabled = value > currentBatteryPct
            
            button.setOnClickListener {
                if (value > currentBatteryPct) {
                    targetPercentage = value
                    binding.seekBarTarget.progress = targetPercentage
                    binding.textTargetValue.text = "Target: $targetPercentage%"
                    repository.setTargetPercentage(targetPercentage)
                } else {
                    Toast.makeText(this, "Target must be higher than current battery ($currentBatteryPct%)", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun updateSeekBarConstraints() {
        if (!::binding.isInitialized) return
        
        // Ensure current target isn't left behind by rising battery
        if (targetPercentage <= currentBatteryPct) {
            targetPercentage = currentBatteryPct + 1
            if (targetPercentage > 100) targetPercentage = 100
            binding.seekBarTarget.progress = targetPercentage
            binding.textTargetValue.text = "Target: $targetPercentage%"
            repository.setTargetPercentage(targetPercentage)
        }
        
        // Update preset buttons based on current level
        val buttons = mapOf(
            binding.btn60 to 60,
            binding.btn80 to 80,
            binding.btn85 to 85,
            binding.btn90 to 90,
            binding.btn95 to 95
        )
        buttons.forEach { (button, value) ->
            button.isEnabled = value > currentBatteryPct
            button.alpha = if (button.isEnabled) 1.0f else 0.5f
        }
    }

    private fun startMonitoring() {
        val intent = Intent(this, BatteryMonitorService::class.java)
        intent.putExtra("TARGET_PERCENTAGE", targetPercentage)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            startForegroundService(intent)
        } else {
            startService(intent)
        }
        
        // Immediate UI feedback
        binding.btnToggleService.text = "STOP MONITORING"
        binding.btnToggleService.setBackgroundColor(android.graphics.Color.parseColor("#757575"))
        
        lifecycleScope.launch {
            repository.insertLog(ChargingLog(timestamp = System.currentTimeMillis(), level = binding.batteryProgress.progress, action = "STARTED"))
        }
    }

    private fun stopMonitoring() {
        val intent = Intent(this, BatteryMonitorService::class.java)
        stopService(intent)
        
        // Immediate UI feedback
        binding.btnToggleService.text = "START MONITORING"
        binding.btnToggleService.setBackgroundColor(android.graphics.Color.parseColor("#4CAF50"))
    }

    private fun updateUIState() {
        if (BatteryMonitorService.isAlerting) {
            binding.btnToggleService.text = "STOP ALARM"
            binding.btnToggleService.setBackgroundColor(android.graphics.Color.RED)
        } else if (BatteryMonitorService.isRunning) {
            binding.btnToggleService.text = "STOP MONITORING"
            binding.btnToggleService.setBackgroundColor(android.graphics.Color.parseColor("#757575")) // Gray
        } else {
            binding.btnToggleService.text = "START MONITORING"
            binding.btnToggleService.setBackgroundColor(android.graphics.Color.parseColor("#4CAF50"))
        }
    }

    private fun requestIgnoreBatteryOptimizations() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            val intent = Intent()
            val packageName = packageName
            val pm = getSystemService(Context.POWER_SERVICE) as PowerManager
            if (!pm.isIgnoringBatteryOptimizations(packageName)) {
                intent.action = Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS
                intent.data = Uri.parse("package:$packageName")
                startActivity(intent)
            }
        }
    }

    override fun onDestroy() {
        unregisterReceiver(batteryReceiver)
        super.onDestroy()
    }
}
