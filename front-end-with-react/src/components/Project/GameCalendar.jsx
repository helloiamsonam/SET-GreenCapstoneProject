import FullCalendar from "@fullcalendar/react";
import dayGridPlugin from "@fullcalendar/daygrid";
import timeGridPlugin from "@fullcalendar/timegrid";
import "../../stylesheets/cal.css";

const VIEWS = { Month: "dayGridMonth", Week: "timeGridWeek", Day: "timeGridDay" };

/**
 * Read-only month/week/day calendar of games (replaces the Syncfusion scheduler).
 *
 * @param events      games as built by the calendar pages: {Id, Subject, StartTime, EndTime, Location, ...}
 * @param renderEvent optional (event) => JSX to draw one game; gets the same object as `events`
 * @param currentView "Month", "Week" or "Day"
 */
export default function GameCalendar({ events = [], renderEvent, currentView = "Month" }) {
  const calendarEvents = events.map((event) => ({
    id: String(event.Id),
    title: event.Subject,
    start: event.StartTime,
    end: event.EndTime,
    extendedProps: { raw: event },
  }));

  return (
    <div className="game-calendar">
      <FullCalendar
        plugins={[dayGridPlugin, timeGridPlugin]}
        initialView={VIEWS[currentView] || VIEWS.Month}
        headerToolbar={{
          left: "prev,next today",
          center: "title",
          right: "dayGridMonth,timeGridWeek,timeGridDay",
        }}
        events={calendarEvents}
        editable={false}
        height="auto"
        eventContent={(arg) => {
          const raw = arg.event.extendedProps.raw;
          const content = renderEvent ? renderEvent(raw) : null;
          return (
            content ?? (
              <div className="template-wrap" title={raw.Location}>
                {arg.timeText} {raw.Subject}
              </div>
            )
          );
        }}
      />
    </div>
  );
}
