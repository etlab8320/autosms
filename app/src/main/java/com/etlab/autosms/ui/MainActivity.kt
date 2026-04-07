package com.etlab.autosms.ui

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.etlab.autosms.AutoSmsPreferences
import com.etlab.autosms.databinding.ActivityMainBinding
import com.etlab.autosms.service.AutoSmsService

class MainActivity : AppCompatActivity() {

    companion object {
        private const val REQUEST_PERMISSIONS = 100
    }

    private lateinit var binding: ActivityMainBinding
    private lateinit var prefs: AutoSmsPreferences

    private val requiredPermissions = mutableListOf(
        Manifest.permission.READ_PHONE_STATE,
        Manifest.permission.SEND_SMS,
        Manifest.permission.READ_CALL_LOG
    ).apply {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            add(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        prefs = AutoSmsPreferences(this)
        setupUI()
        checkPermissions()
    }

    override fun onResume() {
        super.onResume()
        // 화이트리스트에서 돌아왔을 때 카운트 업데이트
        updateWhitelistCount()
    }

    private fun setupUI() {
        // 토글 스위치
        binding.switchEnabled.isChecked = prefs.isEnabled()
        binding.switchEnabled.setOnCheckedChangeListener { _, isChecked ->
            prefs.setEnabled(isChecked)
            if (isChecked) {
                AutoSmsService.start(this)
                updateStatus(true)
            } else {
                AutoSmsService.stop(this)
                updateStatus(false)
            }
        }

        // 메시지 입력
        binding.editMessage.setText(prefs.getMessage())

        // 메시지 저장 버튼
        binding.btnSaveMessage.setOnClickListener {
            val message = binding.editMessage.text.toString().trim()
            if (message.isEmpty()) {
                Toast.makeText(this, "메시지를 입력해주세요", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            prefs.setMessage(message)
            Toast.makeText(this, "메시지가 저장되었습니다", Toast.LENGTH_SHORT).show()
        }

        // 화이트리스트 관리 버튼
        binding.btnWhitelist.setOnClickListener {
            startActivity(Intent(this, WhitelistActivity::class.java))
        }

        updateStatus(prefs.isEnabled())
        updateWhitelistCount()
    }

    private fun updateStatus(enabled: Boolean) {
        binding.textStatus.text = if (enabled) "상태: 활성화됨" else "상태: 비활성화됨"
        binding.textStatus.setTextColor(
            ContextCompat.getColor(
                this,
                if (enabled) android.R.color.holo_green_dark else android.R.color.darker_gray
            )
        )
    }

    private fun updateWhitelistCount() {
        val count = prefs.getWhitelist().size
        binding.btnWhitelist.text = "제외 번호 관리 ($count)"
    }

    private fun checkPermissions() {
        val notGranted = requiredPermissions.filter {
            ContextCompat.checkSelfPermission(this, it) != PackageManager.PERMISSION_GRANTED
        }
        if (notGranted.isNotEmpty()) {
            ActivityCompat.requestPermissions(this, notGranted.toTypedArray(), REQUEST_PERMISSIONS)
        } else if (prefs.isEnabled()) {
            AutoSmsService.start(this)
        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == REQUEST_PERMISSIONS) {
            val allGranted = grantResults.all { it == PackageManager.PERMISSION_GRANTED }
            if (!allGranted) {
                Toast.makeText(this, "권한이 필요합니다. 설정에서 허용해주세요.", Toast.LENGTH_LONG).show()
                binding.switchEnabled.isChecked = false
            } else if (prefs.isEnabled()) {
                AutoSmsService.start(this)
            }
        }
    }
}
