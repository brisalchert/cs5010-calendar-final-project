package calendar.model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.TimeZone;

/**
 * This interface represents an MVC model for a calendar application supporting multiple calendars.
 * The calendars themselves are instances of the {@link Calendar} interface, which defines the
 * specifications for calendar objects and their allowed behaviors.
 *
 * <p>All model operations for manipulating calendars use the current active calendar as the
 * subject for editions. The active calendar can be set using the
 * {@link CalendarModel#setActive(String)} method.</p>
 *
 * <p>Calendars are uniquely identified by their name. Thus, two calendars in this model cannot
 * have the same name.</p>
 */
public interface CalendarModel {
  /**
   * Sets the active calendar for this calendar model to the calendar with the given name.
   *
   * @param calendarName the name of the calendar to make the active calendar
   * @throws IllegalArgumentException if there is no calendar with the given name
   */
  void setActive(String calendarName) throws IllegalArgumentException;

  /**
   * Returns the current active calendar of this model.
   *
   * @return the active calendar
   */
  TimeZoneCalendar getActiveCalendar();

  /**
   * Creates a new calendar with the given name and time zone and adds it to this model.
   *
   * @param calendarName the name of the new calendar
   * @param timeZone     the time zone of the new calendar
   * @throws IllegalArgumentException if there is already a calendar with the given name
   */
  void addCalendar(String calendarName, TimeZone timeZone) throws IllegalArgumentException;

  /**
   * Renames the calendar with name {@code oldName} to {@code newName}.
   *
   * @param oldName the name of the calendar before renaming
   * @param newName the name of the calendar after renaming
   * @throws IllegalArgumentException if there is no calendar with the old name, or there is
   *                                  already a calendar with the new name
   */
  void renameCalendar(String oldName, String newName) throws IllegalArgumentException;

  /**
   * Changes the time zone of the calendar with name {@code calendarName} to the new time zone
   * {@code timeZone}.
   *
   * @param calendarName the name of the calendar to change the time zone of
   * @param timeZone     the new time zone for the calendar
   * @throws IllegalArgumentException if there is no calendar with the given name
   */
  void changeTimeZone(String calendarName, TimeZone timeZone) throws IllegalArgumentException;

  /**
   * Copies the event with the given subject and start date/time {@code from} in the active
   * calendar to the destination calendar with name {@code destName} with a new start date/time
   * {@code to}.
   *
   * @param subject  the subject of the event in the active calendar
   * @param from     the start date/time of the event in the active calendar
   * @param destName the name of the destination calendar to copy the event to
   * @param to       the start date/time of the copied event in the destination calendar
   * @throws IllegalArgumentException if the event does not exist in the active calendar, or the
   *                                  destination calendar does not exist, or the copied event is a
   *                                  duplicate in the destination calendar.
   */
  void copyEvent(String subject, LocalDateTime from, String destName, LocalDateTime to)
      throws IllegalArgumentException;

  /**
   * Copies all events on the given date {@code fromDate} in the active calendar to the destination
   * calendar with name {@code destName} on a new date {@code to}.
   *
   * @param from     the date to copy events from in the active calendar
   * @param destName the name of the destination calendar to copy the events to
   * @param to       the date to insert the copied events to in the destination calendar
   * @return the number of events copied from the active calendar to the destination calendar
   * @throws IllegalArgumentException if the destination calendar does not exist, or any of the
   *                                  copied events are duplicates in the destination calendar.
   */
  int copyEventsOn(LocalDate from, String destName, LocalDate to)
      throws IllegalArgumentException;

  /**
   * Copies all events in the inclusive interval from the {@code start} date to the {@code end}
   * date in the active calendar to the destination calendar with name {@code destName}, with the
   * interval in the destination calendar beginning on the date {@code to}.
   *
   * @param start    the start date of the interval to copy from in the active calendar (inclusive)
   * @param end      the end date of the interval to copy from in the active calendar (inclusive)
   * @param destName the name of the destination calendar to copy the events to
   * @param to       the start date of the interval for the copied events in the destination
   *                 calendar
   * @return the number of events copied from the active calendar to the destination calendar
   * @throws IllegalArgumentException if the destination calendar does not exist, or any of the
   *                                  copied events are duplicates in the destination calendar.
   */
  int copyEventsBetween(LocalDate start, LocalDate end, String destName, LocalDate to)
      throws IllegalArgumentException;
}
