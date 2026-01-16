package calendar.view;

import calendar.controller.Features;
import calendar.model.Event;
import java.util.List;
import java.util.TimeZone;

/**\
 * This interface represents the behaviors supported by a calendar view with a GUI. The GUI must
 * support methods of presenting events in a compact state (such as in a month view) and presenting
 * events in a timeline (such as in a day view), as well as be capable of refreshing the display
 * when updates occur.
 */
public interface CalendarGraphicsView {
  /**
   * Displays all events in the given list as compact items with minimal detail, such as would be
   * found on a month view of the calendar.
   *
   * @param events the list of events to display
   */
  void displayEventsCompact(List<Event> events);

  /**
   * Displays all events in the given list as timeline items with some amount of detail, such as
   * would be found on a day view of the calendar.
   *
   * @param events the list of events to display
   */
  void displayEventsTimeline(List<Event> events);

  /**
   * Adds the given Features object to this view for communicating with the controller and model.
   *
   * @param features the features implementation
   */
  void addFeatures(Features features);

  /**
   * Adds the given calendar with the given timezone to the view's list of available calendars.
   *
   * @param calendarName the name of the new calendar
   * @param timeZone the time zone of the new calendar
   */
  void addCalendar(String calendarName, TimeZone timeZone);

  /**
   * Renames the calendar with name {@code oldName} to {@code newName}.
   *
   * @param oldName the old name of the calendar
   * @param newName the updated name of the calendar
   */
  void renameCalendar(String oldName, String newName);

  /**
   * Changes the time zone of the calendar with name {@code calendarName} to the given time zone.
   *
   * @param calendarName the calendar to update the time zone for
   * @param timeZone the new time zone
   */
  void changeTimeZone(String calendarName, TimeZone timeZone);

  /**
   * Displays the given error message to the user.
   *
   * @param message the error message
   */
  void displayErrorMessage(String message);
}
