import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import calendar.model.Event;
import calendar.model.SimpleEvent;
import calendar.view.CalendarView;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.file.Path;
import java.time.LocalDateTime;
import org.junit.Before;
import org.junit.Test;

/**
 * This abstract class represents the tests for all concrete classes implementing the
 * {@link CalendarView} interface. Concrete classes may override the abstract method to provide
 * their constructor for objects used in the tests.
 */
public abstract class ViewTest {
  protected CalendarView view;
  protected ByteArrayOutputStream out;
  protected final String lineSeparator = System.lineSeparator();

  /**
   * Gets a concrete instance of the view class being tested.
   *
   * @return the concrete CalendarView instance
   */
  protected abstract CalendarView getView();

  /**
   * Instantiate the view object and set the output stream before each test.
   */
  @Before
  public void setUp() {
    view = getView();
    out = new ByteArrayOutputStream();
    System.setOut(new PrintStream(out));
  }

  @Test
  public void testDisplayEventOnDay() {
    Event event1 = SimpleEvent.getSimpleEventBuilder()
        .subject("Subject")
        .start(LocalDateTime.of(2026, 3, 15, 12, 0))
        .end(LocalDateTime.of(2026, 3, 15, 15, 0))
        .build();

    Event event2 = SimpleEvent.getSimpleEventBuilder()
        .subject("Subject")
        .start(LocalDateTime.of(2026, 3, 15, 12, 0))
        .end(LocalDateTime.of(2026, 3, 15, 15, 0))
        .description("Description")
        .location("Location")
        .status("Private")
        .build();

    view.displayEventOnDay(event1);
    String expected = "- \"Subject\" starting at 12:00, ending at 15:00" + lineSeparator;
    assertEquals(expected, out.toString());

    view.displayEventOnDay(event2);
    expected = "- \"Subject\" starting at 12:00, ending at 15:00, at location: \"Location\""
        + lineSeparator;
    assertTrue(out.toString().endsWith(expected));
  }

  @Test
  public void testDisplayEventInInterval() {
    Event event1 = SimpleEvent.getSimpleEventBuilder()
        .subject("Subject")
        .start(LocalDateTime.of(2026, 3, 15, 12, 0))
        .end(LocalDateTime.of(2026, 3, 15, 15, 0))
        .build();

    Event event2 = SimpleEvent.getSimpleEventBuilder()
        .subject("Subject")
        .start(LocalDateTime.of(2026, 3, 15, 12, 0))
        .end(LocalDateTime.of(2026, 3, 15, 15, 0))
        .description("Description")
        .location("Location")
        .status("Private")
        .build();

    view.displayEventInInterval(event1);
    String expected =
        "- \"Subject\" starting on 2026-03-15 at 12:00, ending on 2026-03-15 at 15:00"
            + lineSeparator;
    assertEquals(expected, out.toString());

    view.displayEventInInterval(event2);
    expected =
        "- \"Subject\" starting on 2026-03-15 at 12:00, ending on 2026-03-15 at 15:00, "
            + "at location: \"Location\"" + lineSeparator;
    assertTrue(out.toString().endsWith(expected));
  }

  @Test
  public void testDisplayStatus() {
    view.displayStatus(LocalDateTime.of(2026, 3, 15, 12, 0), "busy");
    String expected = "Status for this calendar at 2026-03-15T12:00 is \"busy\"\n" + lineSeparator;
    assertEquals(expected, out.toString());
  }

  @Test
  public void testDisplayErrorMessage() {
    view.displayErrorMessage("Error");
    String expected = "Error" + lineSeparator + lineSeparator;
    assertEquals(expected, out.toString());
  }

  @Test
  public void testDisplayFilePath() {
    view.displayFilePath(Path.of("filepath.csv"));
    String expected = "Calendar exported to filepath.csv" + lineSeparator + lineSeparator;
    assertEquals(expected, out.toString());
  }
}
