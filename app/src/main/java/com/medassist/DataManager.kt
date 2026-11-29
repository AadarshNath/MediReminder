package com.medassist

import android.content.Context
import android.content.SharedPreferences
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.medassist.ui.theme.PillBlue
import com.medassist.ui.theme.PillBluePale
import com.medassist.ui.theme.PillOrange
import com.medassist.ui.theme.PillOrangePale
import com.medassist.ui.theme.PillPurple
import com.medassist.ui.theme.PillPurplePale
import com.medassist.ui.theme.PillTeal
import com.medassist.ui.theme.PillTealPale

data class MedicineDto(
    val id: Int = 0,
    val name: String = "",
    val formLabel: String = "",
    val reason: String = "",
    val frequencyType: String = "",
    val daysOfWeek: List<String> = emptyList(),
    val interval: Int = 1,
    val unitLabel: String = "",
    val startDate: String = "",
    val time24: String = "",
    val quantity: Int = 1,
    val stock: Int = 0,
    val refillAt: Int = 0,
    val colorArgb: Int = 0,
    val paleArgb: Int = 0,
    val strength: String = "500 mg",
    val mealInstruction: String = "With food",
    val takenDates: List<String> = emptyList(),
    val skippedDates: List<String> = emptyList(),
    val dosesPerDay: Int = 1,
    val doseTimes: List<String> = emptyList(),
)

fun Medicine.toDto(): MedicineDto = MedicineDto(
    id = id,
    name = name,
    formLabel = form.name,
    reason = reason,
    frequencyType = frequency.type.name,
    daysOfWeek = frequency.daysOfWeek,
    interval = frequency.interval,
    unitLabel = frequency.unit.name,
    startDate = startDate,
    time24 = time24,
    quantity = quantity,
    stock = stock,
    refillAt = refillAt,
    colorArgb = color.toArgb(),
    paleArgb = pale.toArgb(),
    strength = strength,
    mealInstruction = mealInstruction,
    takenDates = takenDates.toList(),
    skippedDates = skippedDates.toList(),
    dosesPerDay = dosesPerDay,
    doseTimes = doseTimes,
)

fun MedicineDto.toDomain(): Medicine {
    val formEnum = MedForm.entries.firstOrNull { it.name == formLabel } ?: MedForm.Pill
    val freqTypeEnum = FrequencyType.entries.firstOrNull { it.name == frequencyType } ?: FrequencyType.Everyday
    val unitEnum = IntervalUnit.entries.firstOrNull { it.name == unitLabel } ?: IntervalUnit.Days

    val datesSet = takenDates.toMutableSet()

    return Medicine(
        id = id,
        name = name,
        form = formEnum,
        reason = reason,
        frequency = Frequency(
            type = freqTypeEnum,
            daysOfWeek = daysOfWeek,
            interval = interval,
            unit = unitEnum,
        ),
        startDate = startDate,
        time24 = time24,
        quantity = quantity,
        stock = stock,
        refillAt = refillAt,
        color = Color(colorArgb),
        pale = Color(paleArgb),
        strength = strength.ifBlank { "500 mg" },
        mealInstruction = mealInstruction.ifBlank { "With food" },
        takenDates = datesSet,
        skippedDates = skippedDates.toMutableSet(),
        dosesPerDay = dosesPerDay.coerceAtLeast(1),
        doseTimes = if (doseTimes.isNotEmpty()) doseTimes else listOf(time24),
    )
}

data class LinkedPatient(
    val patientUid: String,
    val name: String,
    val age: Int = 65,
    val gender: String = "Male",
    val shareCode: String = "MED-347087",
    val medicalNotes: String = "Hypertension & Diabetes"
)

class DataManager(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("medassist_prefs", Context.MODE_PRIVATE)
    private val gson = Gson()

    fun getCurrentUid(): String {
        return AuthManager.getCurrentUser()?.uid ?: "default_user"
    }

    fun getCaregiverLinkedPatients(caregiverUid: String = getCurrentUid()): List<LinkedPatient> {
        val targetUid = caregiverUid.ifBlank { getCurrentUid() }
        val json = prefs.getString("caregiver_patients_$targetUid", null)
        if (json == null) {
            val initialList = listOf(
                LinkedPatient("patient_satyam_101", "Satyam Nath", 33, "Male", "MED-347087", "Vitamin Deficiency"),
                LinkedPatient("patient_maya_102", "Maya Baker", 68, "Female", "MED-849201", "Hypertension & Joint Pain"),
                LinkedPatient("patient_ramesh_103", "Ramesh Kumar", 72, "Male", "MED-512938", "Type 2 Diabetes")
            )
            // Seed initial sample medicines for Satyam, Maya and Ramesh if empty
            if (loadMedicines("patient_satyam_101").isEmpty()) {
                val seedSatyam = listOf(
                    Medicine(
                        id = 201, name = "Sinarest 2", form = MedForm.Pill, reason = "1 pill · Daily: 1-0-1 Days; After Meal",
                        frequency = Frequency(type = FrequencyType.Everyday), startDate = getTodayIsoDate(), time24 = "16:51",
                        quantity = 1, stock = 28, refillAt = 5, color = PillBlue, pale = PillBluePale, strength = "100 mg", mealInstruction = "After food"
                    )
                )
                saveMedicines(seedSatyam, "patient_satyam_101")
                saveUserProfile(UserProfile(firstName = "Satyam", lastName = "Nath", age = 33, gender = "Male", medicalConditions = "Vitamin Deficiency", role = UserRole.PATIENT, linkingCode = "MED-347087"), "patient_satyam_101")
            }
            if (loadMedicines("patient_maya_102").isEmpty()) {
                val seedMaya = listOf(
                    Medicine(
                        id = 301, name = "Metformin 500mg", form = MedForm.Pill, reason = "1 tablet after breakfast",
                        frequency = Frequency(type = FrequencyType.Everyday), startDate = getTodayIsoDate(), time24 = "08:00",
                        quantity = 1, stock = 20, refillAt = 5, color = PillOrange, pale = PillOrangePale, strength = "500 mg", mealInstruction = "After food"
                    ),
                    Medicine(
                        id = 302, name = "Amlodipine 5mg", form = MedForm.Pill, reason = "1 tablet at bedtime",
                        frequency = Frequency(type = FrequencyType.Everyday), startDate = getTodayIsoDate(), time24 = "21:00",
                        quantity = 1, stock = 15, refillAt = 3, color = PillPurple, pale = PillPurplePale, strength = "5 mg", mealInstruction = "After food"
                    )
                )
                saveMedicines(seedMaya, "patient_maya_102")
                saveUserProfile(UserProfile(firstName = "Maya", lastName = "Baker", age = 68, gender = "Female", medicalConditions = "Hypertension", role = UserRole.PATIENT, linkingCode = "MED-849201"), "patient_maya_102")
            }
            if (loadMedicines("patient_ramesh_103").isEmpty()) {
                val seedRamesh = listOf(
                    Medicine(
                        id = 401, name = "Dolo 650mg", form = MedForm.Pill, reason = "1 tablet twice daily",
                        frequency = Frequency(type = FrequencyType.Everyday), startDate = getTodayIsoDate(), time24 = "12:00",
                        quantity = 1, stock = 10, refillAt = 4, color = PillTeal, pale = PillTealPale, strength = "650 mg", mealInstruction = "After food"
                    )
                )
                saveMedicines(seedRamesh, "patient_ramesh_103")
                saveUserProfile(UserProfile(firstName = "Ramesh", lastName = "Kumar", age = 72, gender = "Male", medicalConditions = "Diabetes", role = UserRole.PATIENT, linkingCode = "MED-512938"), "patient_ramesh_103")
            }

            saveCaregiverLinkedPatients(initialList, targetUid)
            return initialList
        }
        return try {
            val type = object : TypeToken<List<LinkedPatient>>() {}.type
            gson.fromJson(json, type) ?: emptyList()
        } catch (e: Exception) {
            emptyList()
        }
    }

    fun saveCaregiverLinkedPatients(list: List<LinkedPatient>, caregiverUid: String = getCurrentUid()) {
        val targetUid = caregiverUid.ifBlank { getCurrentUid() }
        val json = gson.toJson(list)
        prefs.edit().putString("caregiver_patients_$targetUid", json).apply()
    }

    fun addLinkedPatientByCode(code: String, caregiverUid: String = getCurrentUid()): LinkedPatient {
        val cleanCode = code.trim().uppercase()
        val patients = getCaregiverLinkedPatients(caregiverUid).toMutableList()

        val existing = patients.firstOrNull { it.shareCode.equals(cleanCode, ignoreCase = true) }
        if (existing != null) return existing

        val newUid = "patient_linked_" + (1000..9999).random()
        val newPatient = LinkedPatient(
            patientUid = newUid,
            name = "Patient ($cleanCode)",
            age = 60,
            gender = "Other",
            shareCode = cleanCode,
            medicalNotes = "Linked via code $cleanCode"
        )
        patients.add(newPatient)
        saveCaregiverLinkedPatients(patients, caregiverUid)

        val sampleMed = listOf(
            Medicine(
                id = (500..999).random(),
                name = "Prescription Med ($cleanCode)",
                form = MedForm.Pill,
                reason = "1 tablet daily",
                frequency = Frequency(type = FrequencyType.Everyday),
                startDate = getTodayIsoDate(),
                time24 = "09:00",
                quantity = 1,
                stock = 30,
                refillAt = 5,
                color = PillBlue,
                pale = PillBluePale,
                strength = "500 mg",
                mealInstruction = "After food"
            )
        )
        saveMedicines(sampleMed, newUid)
        saveUserProfile(UserProfile(firstName = "Patient", lastName = "($cleanCode)", role = UserRole.PATIENT, linkingCode = cleanCode), newUid)

        return newPatient
    }

    fun loadUserProfile(uid: String = getCurrentUid()): UserProfile {
        val targetUid = uid.ifBlank { getCurrentUid() }
        val json = prefs.getString("user_profile_$targetUid", null) ?: return UserProfile()
        return try {
            gson.fromJson(json, UserProfile::class.java) ?: UserProfile()
        } catch (e: Exception) {
            UserProfile()
        }
    }

    fun saveUserProfile(profile: UserProfile, uid: String = getCurrentUid(), syncToCloud: Boolean = true) {
        val targetUid = uid.ifBlank { getCurrentUid() }
        val json = gson.toJson(profile)
        prefs.edit().putString("user_profile_$targetUid", json).apply()
        if (syncToCloud) {
            FirestoreSyncManager.syncProfile(targetUid, profile)
        }
    }

    fun loadMedicines(uid: String = getCurrentUid()): List<Medicine> {
        val targetUid = uid.ifBlank { getCurrentUid() }
        val json = prefs.getString("medicines_list_$targetUid", null) ?: return emptyList()
        return try {
            val type = object : TypeToken<List<MedicineDto>>() {}.type
            val dtos: List<MedicineDto> = gson.fromJson(json, type) ?: emptyList()
            dtos.map { it.toDomain() }
        } catch (e: Exception) {
            emptyList()
        }
    }

    fun saveMedicines(medicines: List<Medicine>, uid: String = getCurrentUid(), syncToCloud: Boolean = true) {
        val targetUid = uid.ifBlank { getCurrentUid() }
        val dtos = medicines.map { it.toDto() }
        val json = gson.toJson(dtos)
        prefs.edit().putString("medicines_list_$targetUid", json).apply()
        if (syncToCloud) {
            FirestoreSyncManager.syncMedicines(targetUid, medicines)
        }
    }

    fun deleteMedicine(id: Int, uid: String = getCurrentUid()) {
        val targetUid = uid.ifBlank { getCurrentUid() }
        FirestoreSyncManager.deleteMedicine(targetUid, id)
    }

    fun loadNextId(uid: String = getCurrentUid()): Int {
        val targetUid = uid.ifBlank { getCurrentUid() }
        return prefs.getInt("next_id_$targetUid", prefs.getInt("next_id", 100))
    }

    fun saveNextId(id: Int, uid: String = getCurrentUid()) {
        val targetUid = uid.ifBlank { getCurrentUid() }
        prefs.edit().putInt("next_id_$targetUid", id).apply()
        prefs.edit().putInt("next_id", id).apply()
    }

    fun isVoiceRemindersEnabled(): Boolean = prefs.getBoolean("voice_reminders_enabled", true)
    fun setVoiceRemindersEnabled(enabled: Boolean) = prefs.edit().putBoolean("voice_reminders_enabled", enabled).apply()

    fun isSoundEnabled(): Boolean = prefs.getBoolean("sound_enabled", true)
    fun setSoundEnabled(enabled: Boolean) = prefs.edit().putBoolean("sound_enabled", enabled).apply()

    fun getLanguageCode(): String = prefs.getString("language_code", "system") ?: "system"
    fun setLanguageCode(code: String) = prefs.edit().putString("language_code", code).apply()

    fun getThemeMode(): String = prefs.getString("theme_mode", "system") ?: "system"
    fun setThemeMode(mode: String) = prefs.edit().putString("theme_mode", mode).apply()

    fun isProfileSetup(uid: String): Boolean = prefs.getBoolean("profile_setup_$uid", false)
    fun markProfileSetup(uid: String) = prefs.edit().putBoolean("profile_setup_$uid", true).apply()
}
