package mock;

import calendar.controller.CalendarController;
import calendar.model.Event;
import calendar.model.TimeZoneCalendar;
import java.util.List;
import java.util.TimeZone;

/**
 * This class represents a mock time zone calendar object for use in performing integration tests on
 * the {@link CalendarController} in isolation.
 */
public class MockTimeZoneCalendar extends MockCalendar implements TimeZoneCalendar {
  private final TimeZone uniqueTimeZone;

  /**
   * Constructs a new MockTimeZoneCalendar object with the given log, unique string, unique event
   * list, and unique time zone.
   *
   * @param log the log for verifying input passed from the controller
   * @param uniqueString the unique string for verifying string output from the model
   * @param uniqueEventList the unique list of events for verifying event outputs from the model
   * @param uniqueTimeZone the unique time zone for verifying time zone outputs from the model
   */
  public MockTimeZoneCalendar(
      StringBuilder log,
      String uniqueString,
      List<Event> uniqueEventList,
      TimeZone uniqueTimeZone
  ) {
    super(log, uniqueString, uniqueEventList);
    this.uniqueTimeZone = uniqueTimeZone;
  }

  @Override
  public void setTimeZone(TimeZone timeZone) {
    log.append("Input: setTimeZone()\n")
        .append(timeZone.getID())
        .append("\n");
  }

  @Override
  public TimeZone getTimeZone() {
    log.append("Input: getTimeZone()\n");

    return uniqueTimeZone;
  }
}
