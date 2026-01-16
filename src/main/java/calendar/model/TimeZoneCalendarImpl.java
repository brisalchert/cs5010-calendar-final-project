package calendar.model;

import java.util.List;
import java.util.TimeZone;

/**
 * This class implements the {@link TimeZoneCalendar} interface and represents a calendar whose
 * events have dates and times corresponding to its time zone. All dates and times in the calendar
 * are assumed to be in the calendar's time zone. Updating the time zone does not change the date
 * and time values of the events themselves -- rather, the events are assumed to now be in the new
 * time zone.
 */
public class TimeZoneCalendarImpl extends SimpleCalendar implements TimeZoneCalendar {
  private TimeZone timeZone;

  /**
   * Constructs a new TimezoneCalendarImpl with the given name and time zone.
   *
   * @param name the name of the time zone calendar
   * @param timeZone the time zone of the calendar
   */
  public TimeZoneCalendarImpl(String name, TimeZone timeZone) {
    super(name);
    this.timeZone = timeZone;
  }

  @Override
  public void setTimeZone(TimeZone timeZone) {
    this.timeZone = timeZone;
  }

  @Override
  public TimeZone getTimeZone() {
    return TimeZone.getTimeZone(this.timeZone.getID());
  }

  @Override
  public List<Event> export(String fileName) throws IllegalArgumentException {
    if (!fileName.endsWith(".csv") && !fileName.endsWith(".ical")) {
      throw new IllegalArgumentException("Invalid file extension");
    }

    return getAllEvents();
  }
}
