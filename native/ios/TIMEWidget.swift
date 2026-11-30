import WidgetKit
import SwiftUI

private struct TimeEntry: Decodable {
    let title: String
    let start: String
    let date: String
}
private struct ScheduleEntry: TimelineEntry {
    let date: Date
    let items: [TimeEntry]
}
private struct ScheduleProvider: TimelineProvider {
    func placeholder(in context: Context) -> ScheduleEntry {
        ScheduleEntry(date: Date(), items: [TimeEntry(title: "수학 학원", start: "17:00", date: Self.today)])
    }
    func getSnapshot(in context: Context, completion: @escaping (ScheduleEntry) -> Void) {
        completion(load())
    }
    func getTimeline(in context: Context, completion: @escaping (Timeline<ScheduleEntry>) -> Void) {
        let entry = load()
        let next = Calendar.current.date(byAdding: .minute, value: 30, to: Date()) ?? Date().addingTimeInterval(1800)
        completion(Timeline(entries: [entry], policy: .after(next)))
    }
    private func load() -> ScheduleEntry {
        let defaults = UserDefaults(suiteName: "group.kr.timeplanner.shared")
        let data = defaults?.data(forKey: "schedule_json") ?? Data("[]".utf8)
        let all = (try? JSONDecoder().decode([TimeEntry].self, from: data)) ?? []
        return ScheduleEntry(date: Date(), items: all.filter { $0.date == Self.today }.sorted { $0.start < $1.start })
    }
    private static var today: String {
        let f = DateFormatter(); f.locale = Locale(identifier: "en_US_POSIX"); f.dateFormat = "yyyy-MM-dd"
        return f.string(from: Date())
    }
}
struct TIMEWidgetView: View {
    let entry: ScheduleEntry
    var body: some View {
        VStack(alignment: .leading, spacing: 7) {
            Text("✦ TIME").font(.caption.bold()).foregroundStyle(Color(red: 0.39, green: 0.36, blue: 0.81))
            Text(Date.now.formatted(.dateTime.month().day().weekday(.wide))).font(.caption2).foregroundStyle(.secondary)
            if entry.items.isEmpty {
                Text("오늘 등록된 일정이 없어요").font(.caption).foregroundStyle(.secondary)
            } else {
                ForEach(Array(entry.items.prefix(4).enumerated()), id: \.offset) { _, item in
                    HStack(spacing: 8) {
                        Text(item.start).font(.caption2.monospacedDigit()).foregroundStyle(.secondary)
                        Text(item.title).font(.caption).lineLimit(1)
                    }
                }
            }
            Spacer(minLength: 0)
        }.padding().containerBackground(.white, for: .widget)
    }
}
@main
struct TIMEWidget: Widget {
    let kind = "TIMEWidget"
    var body: some WidgetConfiguration {
        StaticConfiguration(kind: kind, provider: ScheduleProvider()) { entry in
            TIMEWidgetView(entry: entry)
        }
        .configurationDisplayName("TIME 시간표")
        .description("오늘의 수업과 학원 일정을 홈 화면에서 확인해요.")
        .supportedFamilies([.systemSmall, .systemMedium, .systemLarge])
    }
}
