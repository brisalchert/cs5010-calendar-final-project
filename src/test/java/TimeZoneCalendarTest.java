import static org.junit.Assert.assertEquals;

import calendar.model.Calendar;
import calendar.model.TimeZoneCalendar;
import calendar.model.TimeZoneCalendarImpl;
import java.util.TimeZone;
import org.junit.Test;

/**
 * This class extends {@link CalendarTest} and represents the tests for the
 * {@link TimeZoneCalendarImpl} class.
 */
public class TimeZoneCalendarTest extends CalendarTest {
  private TimeZone est;
  private TimeZoneCalendar timeZoneCalendar;

  @Override
  public void setUp() {
    super.setUp();
    est = TimeZone.getTimeZone("America/New_York");
    timeZoneCalendar = new TimeZoneCalendarImpl("TimeZoneCalendar", est);
  }

  @Override
  protected Calendar getCalendar(String name) {
    return new TimeZoneCalendarImpl(name, est);
  }

  @Test
  public void testDefaultTimeZoneEst() {
    String timeZone = timeZoneCalendar.getTimeZone().getID();
    assertEquals("America/New_York", timeZone);
  }

  @Test
  public void testSetTimezone() {
    timeZoneCalendar.setTimeZone(TimeZone.getTimeZone("America/Los_Angeles"));
    String timeZone = timeZoneCalendar.getTimeZone().getID();
    assertEquals("America/Los_Angeles", timeZone);
  }
}
