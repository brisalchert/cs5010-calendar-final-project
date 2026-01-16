import static org.junit.Assert.assertEquals;

import calendar.model.Event;
import calendar.model.SimpleEvent;
import calendar.view.CalendarView;
import calendar.view.TimeZoneCalendarView;
import calendar.view.TimeZoneConsoleView;
import java.time.LocalDateTime;
import java.util.TimeZone;

/**
 * This class extends {@link ViewTest} and represents the tests for the {@link TimeZoneConsoleView}
 * class.
 */
public class TimeZoneConsoleViewTest extends ViewTest {
  private TimeZoneCalendarView timeZoneView;

  @Override
  protected CalendarView getView() {
    return new TimeZoneConsoleView();
  }

  @Override
  public void setUp() {
    super.setUp();
    this.timeZoneView = new TimeZoneConsoleView();
  }

  @Override
  public void testDisplayEventOnDay() {
    TimeZone timeZone = TimeZone.getTimeZone("America/New_York");

    Event event1 = SimpleEvent.getSimpleEventBuilder()
        .subject("subject")
        .start(LocalDateTime.parse("2026-03-15T12:00"))
        .end(LocalDateTime.parse("2026-03-15T15:00"))
        .build();

    Event event2 = SimpleEvent.getSimpleEventBuilder()
        .subject("subject with words")
        .start(LocalDateTime.parse("2026-03-15T18:30"))
        .end(LocalDateTime.parse("2026-03-15T19:00"))
        .description("description")
        .location("location")
        .status("status")
        .build();

    timeZoneView.displayEventOnDayTimeZone(event1, timeZone);
    timeZoneView.displayEventOnDayTimeZone(event2, timeZone);
    String expected = "- \"subject\" starting at 12:00 America/New_York, "
        + "ending at 15:00 America/New_York" + lineSeparator
        + "- \"subject with words\" starting at 18:30 America/New_York, ending at 19:00 "
        + "America/New_York at location: \"location\"" + lineSeparator;
    assertEquals(expected, out.toString());
  }

  @Override
  public void testDisplayEventInInterval() {
    TimeZone timeZone = TimeZone.getTimeZone("America/New_York");

    Event event1 = SimpleEvent.getSimpleEventBuilder()
        .subject("subject")
        .start(LocalDateTime.parse("2026-03-15T12:00"))
        .end(LocalDateTime.parse("2026-03-15T15:00"))
        .build();

    Event event2 = SimpleEvent.getSimpleEventBuilder()
        .subject("subject with words")
        .start(LocalDateTime.parse("2026-03-15T18:30"))
        .end(LocalDateTime.parse("2026-03-15T19:00"))
        .description("description")
        .location("location")
        .status("status")
        .build();

    timeZoneView.displayEventInIntervalTimeZone(event1, timeZone);
    timeZoneView.displayEventInIntervalTimeZone(event2, timeZone);
    String expected = "- \"subject\" starting on 2026-03-15 at 12:00 America/New_York, "
        + "ending on 2026-03-15 at 15:00 America/New_York" + lineSeparator
        + "- \"subject with words\" starting on 2026-03-15 at 18:30 America/New_York, "
        + "ending on 2026-03-15 at 19:00 America/New_York at location: \"location\""
        + lineSeparator;
    assertEquals(expected, out.toString());
  }
}
