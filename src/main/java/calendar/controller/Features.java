package calendar.controller;

import calendar.model.Event;
import calendar.view.CalendarView;
import java.time.YearMonth;
import java.util.TimeZone;

/**
 * This interface represents the features available to a user of the calendar application who
 * performs interactions via a GUI. These features are to be loosely coupled with an instance of
 * {@link CalendarView}, which enables them to be used to communicate between the controller and
 * any view, regardless of the particular implementation of the UI.
 *
 * <p>Each feature may call the model to perform some processing of the request and then instruct
 * the view on what to do with the result. For example, a user may request to add an event to a
 * calendar. If the model successfully processes the request, the feature may update the view
 * according to the result. If the request fails, the feature may tell the view to display an
 * error message.</p>
 */
public interface Features {
  /**
   * Creates a new calendar with the given name and time zone in the model and tells the view
   * to display it.
   *
   * @param calendarName the name of the new calendar
   * @param timeZone the time zone of the new calendar
   */
  void createCalendar(String calendarName, TimeZone timeZone);

  /**
   * Changes the name of the calendar with name {@code oldName} to {@code newName} and updates the
   * view.
   *
   * @param oldName the old name of the calendar to update
   * @param newName the new name for the updated calendar
   */
  void renameCalendar(String oldName, String newName);

  /**
   * Changes the time zone of the calendar with name {@code calendarName} and updates the view.
   *
   * @param calendarName the name of the calendar to update
   * @param timeZone the new time zone for the updated calendar
   */
  void changeCalendarTimeZone(String calendarName, TimeZone timeZone);

  /**
   * Sets the active calendar within the model and instructs the view to set its display to this
   * calendar.
   *
   * @param calendarName the name of the selected calendar
   */
  void selectCalendar(String calendarName);

  /**
   * Creates an event (or series of events) in the currently selected calendar according to the
   * provided details and refreshes the view.
   *
   * @param eventDetails the details for the new event(s)
   */
  void createEvent(EventDetails eventDetails);

  /**
   * Edits the event corresponding to {@code originalEvent} in the selected calendar with the
   * changes encapsulated by {@code newEvent}. The string {@code editType} specifies whether the
   * edit should affect just this event, this event and all subsequent events in its series, or all
   * events in its series.
   *
   * @param originalEvent the details corresponding to the original (unedited) event
   * @param newEvent the new details containing all requested edits
   * @param editType the type of edit to perform (this event, this and subsequent, or all events)
   */
  void editEvent(Event originalEvent, Event newEvent, EditType editType);

  /**
   * Gets all events for the given month in the currently selected calendar and instructs the view
   * to display the month with all of its events.
   *
   * @param yearMonth the selected year and month to display events for
   */
  void displayMonth(YearMonth yearMonth);
}
