package calendar.view;

import calendar.model.Event;
import java.util.TimeZone;

/**
 * This interface represents the behaviors offered by an MVC
 * view that displays relevant TimeZone calendar information.
 */
public interface TimeZoneCalendarView extends CalendarView {
  /**
   * Formats and displays the details of the given event to the user. The details shown include
   * the subject of the event, its starting time, its ending time,
   * their respective timezones, and its location (if any).
   *
   * @param event the event to display
   * @param timeZone the timezone of the event to display
   */
  void displayEventOnDayTimeZone(Event event, TimeZone timeZone);

  /**
   * Formats and displays the details of the given event to the user. The details shown include
   * the subject of the event, its starting date and time, its ending date and time,
   * their respective timezones, and its location (if any).
   *
   * @param event the event to display
   * @param timeZone the timezone of the event to display
   */
  void displayEventInIntervalTimeZone(Event event, TimeZone timeZone);
}
