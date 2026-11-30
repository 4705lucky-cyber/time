# TIME Native Home Screen Widgets

This branch adds native widget source for Android (AppWidget/RemoteViews) and iOS (WidgetKit). The current production app is still a static web app; these native files are an integration starter, not an installable mobile app yet.

## Widget data contract

The native host app must serialize schedule entries as JSON with these fields:

```json
[{"title":"수학 학원","date":"2026-11-30","start":"17:00","end":"18:30"}]
```

Only today's entries are displayed, sorted by start time, with up to four rows.

## Android integration
1. Copy `TimeTableWidgetProvider.kt` into the Android app package and add the AppWidget receiver to AndroidManifest.xml with `android.appwidget.action.APPWIDGET_UPDATE`.
2. Copy `res/layout`, `res/drawable`, and `res/xml` resources into the Android app's resources. Add the widget description string.
3. The app writes JSON to SharedPreferences file `time_widget`, key `schedule_json`, then asks AppWidgetManager to update all widget IDs. Add a refresh broadcast/worker to refresh after schedule edits.

## iOS integration
1. Add a Widget Extension target in Xcode and include `TIMEWidget.swift`.
2. Enable the App Groups capability for both app and widget extension with `group.kr.timeplanner.shared`.
3. The containing app writes encoded schedule JSON to that group's UserDefaults key `schedule_json`, then calls WidgetCenter.shared.reloadAllTimelines().
4. Set the widget extension deployment target to iOS 17 or later (the view uses containerBackground).

## Important platform limits
- A website/PWA cannot directly install a true Android launcher widget or iOS WidgetKit widget. A native Android/iOS app (or native wrapper with the appropriate extension targets) is required.
- iOS controls widget refresh timing; updates are not guaranteed to appear instantly. Android periodic refresh is also system-managed.
- The current web app stores schedules in browser localStorage. A native app bridge and shared data layer must be implemented before widget data can mirror web-app edits.
