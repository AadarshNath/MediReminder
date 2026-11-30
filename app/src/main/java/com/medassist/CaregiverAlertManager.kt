package com.medassist

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.telephony.SmsManager
import android.util.Log
import androidx.core.content.ContextCompat
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore

object CaregiverAlertManager {

    fun triggerDoseSkippedAlert(context: Context, patientProfile: UserProfile, medicine: Medicine) {
        val caregiverPhone = patientProfile.caregiverPhone.trim()
        val patientName = patientProfile.firstName.ifEmpty { "Patient" }
        val alertText = "MedAssist Alert: $patientName skipped scheduled dose of ${medicine.name} (${medicine.strength}) scheduled for ${medicine.time24}."

        // 1. Direct Automated SMS Alert
        if (caregiverPhone.isNotBlank()) {
            if (ContextCompat.checkSelfPermission(context, Manifest.permission.SEND_SMS) == PackageManager.PERMISSION_GRANTED) {
                try {
                    val smsManager = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                        context.getSystemService(SmsManager::class.java)
                    } else {
                        @Suppress("DEPRECATION")
                        SmsManager.getDefault()
                    }
                    smsManager.sendTextMessage(caregiverPhone, null, alertText, null, null)
                    Log.d("CaregiverAlertManager", "SMS alert sent to caregiver $caregiverPhone")
                } catch (e: Exception) {
                    Log.w("CaregiverAlertManager", "Failed sending SMS alert: ${e.localizedMessage}")
                }
            } else {
                Log.w("CaregiverAlertManager", "SEND_SMS permission not granted")
            }
        }

        // 2. Cloud Firestore Alert Entry
        try {
            val db = FirebaseFirestore.getInstance()
            val patientUid = AuthManager.getCurrentUser()?.uid ?: "patient_uid"
            val alertData = hashMapOf(
                "patientUid" to patientUid,
                "patientName" to patientName,
                "medicineName" to medicine.name,
                "strength" to medicine.strength,
                "skippedTime" to medicine.time24,
                "caregiverPhone" to caregiverPhone,
                "timestamp" to FieldValue.serverTimestamp()
            )

            db.collection("caregiver_alerts").add(alertData)
            db.collection("users").document(patientUid).collection("missed_alerts").add(alertData)
        } catch (e: Exception) {
            Log.w("CaregiverAlertManager", "Exception logging cloud alert: ${e.localizedMessage}")
        }
    }
}
