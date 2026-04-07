package com.etlab.autosms.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.telephony.SmsManager
import android.telephony.TelephonyManager
import android.util.Log
import com.etlab.autosms.AutoSmsPreferences

class PhoneCallReceiver : BroadcastReceiver() {

    companion object {
        private const val TAG = "PhoneCallReceiver"
        private var lastState = TelephonyManager.CALL_STATE_IDLE
        private var lastIncomingNumber: String? = null
    }

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != TelephonyManager.ACTION_PHONE_STATE_CHANGED) return

        val prefs = AutoSmsPreferences(context)
        if (!prefs.isEnabled()) return

        val stateStr = intent.getStringExtra(TelephonyManager.EXTRA_STATE) ?: return
        val number = intent.getStringExtra(TelephonyManager.EXTRA_INCOMING_NUMBER)

        val state = when (stateStr) {
            TelephonyManager.EXTRA_STATE_RINGING -> TelephonyManager.CALL_STATE_RINGING
            TelephonyManager.EXTRA_STATE_OFFHOOK -> TelephonyManager.CALL_STATE_OFFHOOK
            TelephonyManager.EXTRA_STATE_IDLE -> TelephonyManager.CALL_STATE_IDLE
            else -> return
        }

        onCallStateChanged(context, prefs, state, number)
    }

    private fun onCallStateChanged(
        context: Context,
        prefs: AutoSmsPreferences,
        state: Int,
        number: String?
    ) {
        // RINGING -> 수신 번호 저장
        if (state == TelephonyManager.CALL_STATE_RINGING) {
            if (!number.isNullOrBlank()) {
                lastIncomingNumber = number
            }
        }

        // RINGING -> IDLE = 부재중 (받지 않음)
        // RINGING -> OFFHOOK -> IDLE = 받았다 끊음
        // 두 경우 모두 문자 발송 (수신 감지 즉시 발송하려면 RINGING에서 처리)
        if (state == TelephonyManager.CALL_STATE_RINGING && lastState == TelephonyManager.CALL_STATE_IDLE) {
            val incomingNumber = number ?: lastIncomingNumber
            if (!incomingNumber.isNullOrBlank()) {
                sendAutoSms(context, prefs, incomingNumber)
            }
        }

        lastState = state
    }

    private fun sendAutoSms(context: Context, prefs: AutoSmsPreferences, phoneNumber: String) {
        // 화이트리스트 체크
        if (prefs.isWhitelisted(phoneNumber)) {
            Log.d(TAG, "Whitelisted number, skipping: $phoneNumber")
            return
        }

        val message = prefs.getMessage()
        if (message.isBlank()) {
            Log.d(TAG, "Empty message, skipping")
            return
        }

        try {
            val smsManager = SmsManager.getDefault()
            val parts = smsManager.divideMessage(message)
            if (parts.size == 1) {
                smsManager.sendTextMessage(phoneNumber, null, message, null, null)
            } else {
                smsManager.sendMultipartTextMessage(phoneNumber, null, parts, null, null)
            }
            Log.i(TAG, "Auto SMS sent to $phoneNumber")
        } catch (e: Exception) {
            Log.e(TAG, "Failed to send SMS to $phoneNumber", e)
        }
    }
}
