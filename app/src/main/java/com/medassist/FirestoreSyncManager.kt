package com.medassist

import android.util.Log
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions

object FirestoreSyncManager {

    private val db: FirebaseFirestore?
        get() = try {
            FirebaseFirestore.getInstance()
        } catch (e: Exception) {
            Log.w("FirestoreSyncManager", "FirebaseFirestore not initialized: ${e.localizedMessage}")
            null
        }

    // 1. Backup User Profile to Cloud Firestore
    fun syncProfile(uid: String, profile: UserProfile) {
        if (uid.isBlank() || uid.startsWith("default")) return
        val firestore = db ?: return

        try {
            val userRef = firestore.collection("users").document(uid)
            val profileData = hashMapOf(
                "firstName" to profile.firstName,
                "lastName" to profile.lastName,
                "age" to profile.age,
                "gender" to profile.gender,
                "bloodGroup" to profile.bloodGroup,
                "medicalConditions" to profile.medicalConditions,
                "emergencyContact" to profile.emergencyContact,
                "role" to profile.role.name,
                "caregiverPhone" to profile.caregiverPhone,
                "caregiverEmail" to profile.caregiverEmail,
                "linkingCode" to profile.linkingCode,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            userRef.set(profileData, SetOptions.merge())
                .addOnSuccessListener {
                    Log.d("FirestoreSyncManager", "Profile synced successfully for UID: $uid")
                }
                .addOnFailureListener { e ->
                    Log.w("FirestoreSyncManager", "Profile sync failed: ${e.localizedMessage}")
                }
        } catch (e: Exception) {
            Log.w("FirestoreSyncManager", "Exception during profile sync: ${e.localizedMessage}")
        }
    }

    // 2. Backup Medicines List to Cloud Firestore
    fun syncMedicines(uid: String, medicines: List<Medicine>) {
        if (uid.isBlank() || uid.startsWith("default")) return
        val firestore = db ?: return

        try {
            val medicinesRef = firestore.collection("users").document(uid).collection("medicines")
            val dtos = medicines.map { it.toDto() }

            dtos.forEach { dto ->
                medicinesRef.document(dto.id.toString())
                    .set(dto, SetOptions.merge())
                    .addOnFailureListener { e ->
                        Log.w("FirestoreSyncManager", "Medicine ${dto.id} sync skipped/failed: ${e.localizedMessage}")
                    }
            }
        } catch (e: Exception) {
            Log.w("FirestoreSyncManager", "Exception during medicines sync: ${e.localizedMessage}")
        }
    }

    // 3. Delete Medicine in Cloud
    fun deleteMedicine(uid: String, medicineId: Int) {
        if (uid.isBlank() || uid.startsWith("default")) return
        val firestore = db ?: return

        try {
            firestore.collection("users").document(uid)
                .collection("medicines").document(medicineId.toString()).delete()
                .addOnFailureListener { e ->
                    Log.w("FirestoreSyncManager", "Medicine $medicineId delete skipped/failed: ${e.localizedMessage}")
                }
        } catch (e: Exception) {
            Log.w("FirestoreSyncManager", "Exception during medicine delete: ${e.localizedMessage}")
        }
    }

    // 4. Real-time Listener for Remote Patient Data
    fun listenToPatientMedicines(patientUid: String, onUpdate: (List<Medicine>) -> Unit) {
        if (patientUid.isBlank() || patientUid.startsWith("default")) return
        val firestore = db ?: return

        try {
            firestore.collection("users").document(patientUid).collection("medicines")
                .addSnapshotListener { snapshot, error ->
                    if (error != null || snapshot == null) {
                        Log.w("FirestoreSyncManager", "Realtime listener notice for $patientUid: ${error?.localizedMessage}")
                        return@addSnapshotListener
                    }
                    val medicines = snapshot.documents.mapNotNull { doc ->
                        doc.toObject(MedicineDto::class.java)?.toDomain()
                    }
                    if (medicines.isNotEmpty()) {
                        onUpdate(medicines)
                    }
                }
        } catch (e: Exception) {
            Log.w("FirestoreSyncManager", "Exception listening to patient medicines: ${e.localizedMessage}")
        }
    }
}
