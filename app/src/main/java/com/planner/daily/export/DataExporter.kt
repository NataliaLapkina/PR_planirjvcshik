package com.planner.daily.export

import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import com.planner.daily.data.PlannerRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class DataExporter(private val context: Context, private val repository: PlannerRepository) {
    suspend fun exportAndShare(): Intent = withContext(Dispatchers.IO) {
        val json = JSONObject().apply {
            put("app", "Планировщик")
            put("exportedAt", System.currentTimeMillis())
            put("categories", JSONArray(repository.observeCategories().first().map { c ->
                JSONObject().apply { put("name", c.name); put("colorArgb", c.colorArgb); put("iconName", c.iconName) }
            }))
            put("tasks", JSONArray(repository.observeTasks().first().map { t ->
                JSONObject().apply {
                    put("title", t.title); put("description", t.description)
                    put("dateEpochDay", t.dateEpochDay); put("timeMinutes", t.timeMinutes)
                    put("isCompleted", t.isCompleted); put("reminderEnabled", t.reminderEnabled)
                }
            }))
            put("notes", JSONArray(repository.observeNotes().first().map { n ->
                JSONObject().apply { put("title", n.title); put("content", n.content); put("dateEpochDay", n.dateEpochDay) }
            }))
            put("piggyBanks", JSONArray(repository.observePiggyBanks().first().map { b ->
                JSONObject().apply {
                    put("name", b.name); put("targetAmount", b.targetAmount)
                    put("currentAmount", b.currentAmount); put("description", b.description)
                }
            }))
        }.toString(2)

        val file = File(File(context.cacheDir, "exports").apply { mkdirs() }, "planner_export_${SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())}.json")
        file.writeText(json)
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        Intent(Intent.ACTION_SEND).apply {
            type = "application/json"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
    }
}
