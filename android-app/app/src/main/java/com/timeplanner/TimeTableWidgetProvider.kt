package com.timeplanner

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.widget.RemoteViews
import org.json.JSONArray
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class TimeTableWidgetProvider : AppWidgetProvider() {
    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) {
        ids.forEach { updateWidget(context, manager, it) }
    }

    companion object {
        fun updateWidget(context: Context, manager: AppWidgetManager, id: Int) {
            val views = RemoteViews(context.packageName, R.layout.time_table_widget)
            val prefs = context.getSharedPreferences("time_widget", Context.MODE_PRIVATE)
            val json = prefs.getString("schedule_json", "[]") ?: "[]"
            val today = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
            val rows = mutableListOf<Pair<String, String>>()
            try {
                val data = JSONArray(json)
                for (i in 0 until data.length()) {
                    val item = data.getJSONObject(i)
                    if (item.optString("date") == today) {
                        rows.add(item.optString("start") to item.optString("title"))
                    }
                }
            } catch (_: Exception) { }
            val sorted = rows.sortedBy { it.first }.take(4)
            views.setTextViewText(R.id.widget_date,
                SimpleDateFormat("M월 d일 E요일", Locale.KOREAN).format(Date()))
            views.setTextViewText(R.id.widget_schedule,
                if (sorted.isEmpty()) "오늘 등록된 일정이 없어요"
                else sorted.joinToString("\n") { "${it.first}  ${it.second}" })
            manager.updateAppWidget(id, views)
        }
    }
}
