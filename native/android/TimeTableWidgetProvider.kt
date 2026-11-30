package com.timeplanner.widget

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.widget.RemoteViews
import org.json.JSONArray

/**
 * TIME Android home-screen widget.
 * The native app writes the latest schedule JSON to SharedPreferences key "schedule_json".
 */
class TimeTableWidgetProvider : AppWidgetProvider() {
  override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) {
    ids.forEach { id -> updateWidget(context, manager, id) }
  }

  companion object {
    fun updateWidget(context: Context, manager: AppWidgetManager, id: Int) {
      val views = RemoteViews(context.packageName, R.layout.time_table_widget)
      val prefs = context.getSharedPreferences("time_widget", Context.MODE_PRIVATE)
      val json = prefs.getString("schedule_json", "[]") ?: "[]"
      val today = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US).format(java.util.Date())
      val rows = mutableListOf<String>()
      try {
        val data = JSONArray(json)
        for (i in 0 until data.length()) {
          val item = data.getJSONObject(i)
          if (item.optString("date") == today && rows.size < 4) {
            rows.add(item.optString("start") + "  " + item.optString("title"))
          }
        }
      } catch (_: Exception) { }
      views.setTextViewText(R.id.widget_date, java.text.SimpleDateFormat("M월 d일 E요일", java.util.Locale.KOREAN).format(java.util.Date()))
      views.setTextViewText(R.id.widget_schedule, if (rows.isEmpty()) "오늘 등록된 일정이 없어요" else rows.joinToString("\n"))
      manager.updateAppWidget(id, views)
    }
  }
}
