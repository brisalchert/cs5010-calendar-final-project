package mock;

import calendar.controller.CalendarController;
import calendar.model.Event;
import calendar.view.TimeZoneCalendarView;
import java.util.TimeZone;

/**
 * This class represents a mock MVC view for use in performing integration tests on the
 * {@link CalendarController} in isolation when using a {@link TimeZoneCalendarView}.
 */
public class MockTimeZoneView extends MockView implements TimeZoneCalendarView {
  /**
   * Constructs a new MockTimeZoneView with the given log.
   *
   * @param log the log for verifying input passed from the controller
   */
  public MockTimeZoneView(StringBuilder log) {
    super(log);
  }

  @Override
  public void displayEventOnDayTimeZone(Event event, TimeZone timeZone) {
    log.append("Input: displayEventOnDay() ")
        .append(event)
        .append(", ")
        .append(timeZone.getID())
        .append("\n");
  }

  @Override
  public void displayEventInIntervalTimeZone(Event event, TimeZone timeZone) {
    log.append("Input: displayEventInInterval() ")
        .append(event)
        .append(", ")
        .append(timeZone.getID())
        .append("\n");
  }
}
