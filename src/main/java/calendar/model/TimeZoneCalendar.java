package calendar.model;

import java.util.TimeZone;

/**
 * This interface extends {@link Calendar} and represents a calendar that keeps track of the
 * time zone of the starting and ending dates/times of its events. The calendar allows updating
 * and retrieving its associated time zone.
 *
 * <p>The time zone of the calendar is stored separately from the calendar's events. This means
 * that the dates and times of the calendar do not change when the time zone is updated. Rather,
 * the dates and times of events are assumed to be in the current time zone of the calendar.</p>
 *
 * <p>Time zones must adhere to the IANA Time Zone Database specified format.</p>
 */
public interface TimeZoneCalendar extends Calendar {
  /**
   * Sets the time zone of this calendar to the given time zone. This operation does not modify the
   * dates or times of events in the calendar. Rather, the dates and times are assumed to be in
   * the new time zone.
   *
   * @param timeZone the new time zone for the calendar's events
   */
  void setTimeZone(TimeZone timeZone);

  /**
   * Returns the current time zone of this calendar. The dates and times of all events in this
   * calendar correspond to this time zone.
   *
   * @return the current time zone of this calendar
   */
  TimeZone getTimeZone();
}
