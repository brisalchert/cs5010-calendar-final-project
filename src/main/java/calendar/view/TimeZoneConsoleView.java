package calendar.view;

import calendar.model.Event;
import java.util.TimeZone;

/**
 * This class implements the {@link CalendarView} interface and represents a console-based display
 * for a calendar application using calendars with time zones. Output is displayed to
 * {@code System.out}.
 */
public class TimeZoneConsoleView extends ConsoleView implements TimeZoneCalendarView {

  @Override
    public void displayEventOnDayTimeZone(Event event, TimeZone timeZone) {
    String result = "- \"" + event.getSubject()
        + "\" starting at " + event.getStartDateTime().toLocalTime() + " "
        + timeZone.getID()
        + ", ending at " + event.getEndDateTime().toLocalTime() + " "
        + timeZone.getID();

    if (!event.getLocation().isEmpty()) {
      result += " at location: \"" + event.getLocation() + "\"";
    }

    System.out.println(result);

  }

  @Override
  public void displayEventInIntervalTimeZone(Event event, TimeZone timeZone) {
    String result = "- \"" + event.getSubject()
        + "\" starting on " + event.getStartDateTime().toLocalDate()
        + " at " + event.getStartDateTime().toLocalTime() + " "
        + timeZone.getID()
        + ", ending on " + event.getEndDateTime().toLocalDate()
        + " at " + event.getEndDateTime().toLocalTime() + " "
        + timeZone.getID();

    if (!event.getLocation().isEmpty()) {
      result += " at location: \"" + event.getLocation() + "\"";
    }

    System.out.println(result);
  }
}
