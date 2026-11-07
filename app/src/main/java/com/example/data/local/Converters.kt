package com.example.data.local

import androidx.room.TypeConverter
import com.example.data.model.ChannelType
import com.example.data.model.DefectSeverity
import com.example.data.model.DefectStatus
import com.example.data.model.ExecutionStatus
import com.example.data.model.PlatformType
import com.example.data.model.Priority
import com.example.data.model.TestStep
import com.example.data.model.TestType
import com.example.data.model.UserRole
import org.json.JSONArray
import org.json.JSONObject

class Converters {
    @TypeConverter
    fun fromPlatform(value: PlatformType?): String = value?.name ?: PlatformType.CONSUMER.name

    @TypeConverter
    fun toPlatform(value: String?): PlatformType =
        value?.let { runCatching { PlatformType.valueOf(it) }.getOrNull() } ?: PlatformType.CONSUMER

    @TypeConverter
    fun fromChannel(value: ChannelType?): String = value?.name ?: ChannelType.CONSUMER_USSD.name

    @TypeConverter
    fun toChannel(value: String?): ChannelType =
        value?.let { runCatching { ChannelType.valueOf(it) }.getOrNull() } ?: ChannelType.CONSUMER_USSD

    @TypeConverter
    fun fromPriority(value: Priority?): String = value?.name ?: Priority.MEDIUM.name

    @TypeConverter
    fun toPriority(value: String?): Priority =
        value?.let { runCatching { Priority.valueOf(it) }.getOrNull() } ?: Priority.MEDIUM

    @TypeConverter
    fun fromTestType(value: TestType?): String = value?.name ?: TestType.FUNCTIONAL.name

    @TypeConverter
    fun toTestType(value: String?): TestType =
        value?.let { runCatching { TestType.valueOf(it) }.getOrNull() } ?: TestType.FUNCTIONAL

    @TypeConverter
    fun fromExecutionStatus(value: ExecutionStatus?): String = value?.name ?: ExecutionStatus.UNTESTED.name

    @TypeConverter
    fun toExecutionStatus(value: String?): ExecutionStatus =
        value?.let { runCatching { ExecutionStatus.valueOf(it) }.getOrNull() } ?: ExecutionStatus.UNTESTED

    @TypeConverter
    fun fromDefectSeverity(value: DefectSeverity?): String = value?.name ?: DefectSeverity.MAJOR.name

    @TypeConverter
    fun toDefectSeverity(value: String?): DefectSeverity =
        value?.let { runCatching { DefectSeverity.valueOf(it) }.getOrNull() } ?: DefectSeverity.MAJOR

    @TypeConverter
    fun fromDefectStatus(value: DefectStatus?): String = value?.name ?: DefectStatus.NEW.name

    @TypeConverter
    fun toDefectStatus(value: String?): DefectStatus =
        value?.let { runCatching { DefectStatus.valueOf(it) }.getOrNull() } ?: DefectStatus.NEW

    @TypeConverter
    fun fromUserRole(value: UserRole?): String = value?.name ?: UserRole.QA_ENGINEER.name

    @TypeConverter
    fun toUserRole(value: String?): UserRole =
        value?.let { runCatching { UserRole.valueOf(it) }.getOrNull() } ?: UserRole.QA_ENGINEER

    @TypeConverter
    fun fromStepsList(steps: List<TestStep>?): String {
        if (steps.isNullOrEmpty()) return "[]"
        val array = JSONArray()
        for (step in steps) {
            val obj = JSONObject()
            obj.put("stepNumber", step.stepNumber)
            obj.put("description", step.description)
            obj.put("expectedResult", step.expectedResult)
            array.put(obj)
        }
        return array.toString()
    }

    @TypeConverter
    fun toStepsList(jsonString: String?): List<TestStep> {
        if (jsonString.isNullOrBlank()) return emptyList()
        val list = mutableListOf<TestStep>()
        try {
            val array = JSONArray(jsonString)
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                list.add(
                    TestStep(
                        stepNumber = obj.optInt("stepNumber", i + 1),
                        description = obj.optString("description", ""),
                        expectedResult = obj.optString("expectedResult", "")
                    )
                )
            }
        } catch (_: Exception) {
            // fallback
        }
        return list
    }
}
