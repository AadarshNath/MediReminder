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

    // 2. Fetch User Profile from Cloud Firestore
    fun fetchProfile(uid: String, onResult: (UserProfile?) -> Unit) {
        if (uid.isBlank() || uid.startsWith("default")) {
            onResult(null)
            return
        }
        val firestore = db
        if (firestore == null) {
            onResult(null)
            return
        }

        try {
            firestore.collection("users").document(uid).get()
                .addOnSuccessListener { doc ->
                    if (doc != null && doc.exists()) {
                        val firstName = doc.getString("firstName") ?: ""
                        val lastName = doc.getString("lastName") ?: ""
                        if (firstName.isNotBlank() || lastName.isNotBlank()) {
                            val age = (doc.get("age") as? Number)?.toInt() ?: 25
                            val gender = doc.getString("gender") ?: "Other"
                            val bloodGroup = doc.getString("bloodGroup") ?: "Select..."
                            val medicalConditions = doc.getString("medicalConditions") ?: ""
                            val emergencyContact = doc.getString("emergencyContact") ?: ""
                            val roleStr = doc.getString("role") ?: UserRole.PATIENT.name
                            val role = try { UserRole.valueOf(roleStr) } catch (_: Exception) { UserRole.PATIENT }
                            val caregiverPhone = doc.getString("caregiverPhone") ?: ""
                            val caregiverEmail = doc.getString("caregiverEmail") ?: ""
                            val linkingCode = doc.getString("linkingCode") ?: ""

                            val profile = UserProfile(
                                firstName = firstName,
                                lastName = lastName,
                                age = age,
                                gender = gender,
                                bloodGroup = bloodGroup,
                                medicalConditions = medicalConditions,
                                emergencyContact = emergencyContact,
                                role = role,
                                caregiverPhone = caregiverPhone,
                                caregiverEmail = caregiverEmail,
                                linkingCode = linkingCode
                            )
                            onResult(profile)
                            return@addOnSuccessListener
                        }
                    }
                    onResult(null)
                }
                .addOnFailureListener { e ->
                    Log.w("FirestoreSyncManager", "Failed to fetch profile: ${e.localizedMessage}")
                    onResult(null)
                }
        } catch (e: Exception) {
            Log.w("FirestoreSyncManager", "Exception fetching profile: ${e.localizedMessage}")
            onResult(null)
        }
    }

    // 3. Backup Medicines List to Cloud Firestore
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

    // 4. Fetch Medicines List from Cloud Firestore
    fun fetchMedicines(uid: String, onResult: (List<Medicine>) -> Unit) {
        if (uid.isBlank() || uid.startsWith("default")) {
            onResult(emptyList())
            return
        }
        val firestore = db
        if (firestore == null) {
            onResult(emptyList())
            return
        }

        try {
            firestore.collection("users").document(uid).collection("medicines").get()
                .addOnSuccessListener { snapshot ->
                    if (snapshot != null && !snapshot.isEmpty) {
                        val medicines = snapshot.documents.mapNotNull { doc ->
                            try {
                                doc.toObject(MedicineDto::class.java)?.toDomain()
                            } catch (e: Exception) {
                                Log.w("FirestoreSyncManager", "Error parsing medicine doc ${doc.id}: ${e.localizedMessage}")
                                null
                            }
                        }
                        onResult(medicines)
                    } else {
                        onResult(emptyList())
                    }
                }
                .addOnFailureListener { e ->
                    Log.w("FirestoreSyncManager", "Failed to fetch medicines: ${e.localizedMessage}")
                    onResult(emptyList())
                }
        } catch (e: Exception) {
            Log.w("FirestoreSyncManager", "Exception fetching medicines: ${e.localizedMessage}")
            onResult(emptyList())
        }
    }

    // 5. Delete Medicine in Cloud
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

    // 6. Real-time Listener for Remote Patient Data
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
