import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertTrue;

import calendar.model.Event;
import calendar.model.SimpleCalendar;
import calendar.model.SimpleEvent;
import java.time.LocalDateTime;
import org.junit.Before;
import org.junit.Test;

/**
 * This class contains the tests for {@link SimpleEvent}, which implements the {@link Event}
 * interface.
 */
public class SimpleEventTest {
  private Event[] equalEvents;
  private Event[] unequalEvents;
  private Event[] duplicates;

  /**
   * Set up several arrays of events before each test.
   */
  @Before
  public void setUp() {
    equalEvents = getEqualEvents();
    unequalEvents = getUnequalEvents();
    duplicates = getEqualEvents();
  }

  @Test
  public void testEventEquality() {
    assertEquals(equalEvents[0], duplicates[0]);
    assertEquals(equalEvents[1], duplicates[1]);
    assertEquals(equalEvents[2], duplicates[2]);

    assertEquals(equalEvents[0], equalEvents[1]);
    assertEquals(equalEvents[1], equalEvents[0]);

    assertEquals(equalEvents[1], equalEvents[2]);
    assertEquals(equalEvents[0], equalEvents[2]);
  }

  @Test
  public void testEventsNotEqual() {
    assertNotEquals(unequalEvents[0], unequalEvents[1]);
    assertNotEquals(unequalEvents[1], unequalEvents[2]);
    assertNotEquals(unequalEvents[0], unequalEvents[2]);
  }

  @Test
  public void testEventHashcodeEquality() {
    assertEquals(equalEvents[0].hashCode(), duplicates[0].hashCode());
    assertEquals(equalEvents[1].hashCode(), duplicates[1].hashCode());
    assertEquals(equalEvents[2].hashCode(), duplicates[2].hashCode());

    assertEquals(equalEvents[0].hashCode(), equalEvents[1].hashCode());
    assertEquals(equalEvents[1].hashCode(), equalEvents[0].hashCode());

    assertEquals(equalEvents[1].hashCode(), equalEvents[2].hashCode());
    assertEquals(equalEvents[0].hashCode(), equalEvents[2].hashCode());
  }

  @Test
  public void testEventHashcodeNotEqual() {
    assertNotEquals(unequalEvents[0].hashCode(), unequalEvents[1].hashCode());
    assertNotEquals(unequalEvents[1].hashCode(), unequalEvents[2].hashCode());
    assertNotEquals(unequalEvents[0].hashCode(), unequalEvents[2].hashCode());
  }

  @SuppressWarnings({"MisorderedAssertEqualsArguments", "AssertBetweenInconvertibleTypes"})
  @Test
  public void testEqualityDifferentObjects() {
    Event event = SimpleEvent.getSimpleEventBuilder()
        .subject("Meeting")
        .start(LocalDateTime.parse("2026-01-01T08:00"))
        .end(LocalDateTime.parse("2026-01-01T18:00"))
        .build();

    assertNotEquals(event, new SimpleCalendar("name"));
    assertNotEquals(event, new Object());
  }

  @Test
  public void testEventOverlaps() {
    assertFalse(equalEvents[0].overlaps(LocalDateTime.parse("2026-03-15T14:00")));
    assertTrue(equalEvents[0].overlaps(LocalDateTime.parse("2026-03-15T15:00")));
    assertTrue(equalEvents[0].overlaps(LocalDateTime.parse("2026-03-15T16:00")));
    assertTrue(equalEvents[0].overlaps(LocalDateTime.parse("2026-03-15T17:00")));
    assertFalse(equalEvents[0].overlaps(LocalDateTime.parse("2026-03-15T18:00")));
  }

  @Test
  public void testEventsConflict() {
    Event event1 = SimpleEvent.getSimpleEventBuilder()
        .subject("Meeting")
        .start(LocalDateTime.parse("2026-01-01T08:00"))
        .end(LocalDateTime.parse("2026-01-01T18:00"))
        .build();

    Event event2 = SimpleEvent.getSimpleEventBuilder()
        .subject("Appointment")
        .start(LocalDateTime.parse("2026-01-01T18:00"))
        .end(LocalDateTime.parse("2026-01-01T20:00"))
        .build();

    Event event3 = SimpleEvent.getSimpleEventBuilder()
        .subject("Coffee")
        .start(LocalDateTime.parse("2026-01-01T07:00"))
        .end(LocalDateTime.parse("2026-01-01T07:30"))
        .build();

    assertTrue(event1.conflictsWith(event2));
    assertTrue(event2.conflictsWith(event1));
    assertFalse(event1.conflictsWith(event3));
    assertFalse(event2.conflictsWith(event3));
  }

  @Test
  public void testEventToString() {
    String expected = "SimpleEvent ["
        + "subject=Meeting, "
        + "start=2026-03-15T15:00, "
        + "end=2026-03-15T17:00, "
        + "description=Design review for project, "
        + "location=Room 330, "
        + "status=Private]";

    assertEquals(expected, equalEvents[0].toString());
  }

  private Event[] getEqualEvents() {
    Event event1 = SimpleEvent.getSimpleEventBuilder()
        .subject("Meeting")
        .start(LocalDateTime.of(2026, 3, 15, 15, 0))
        .end(LocalDateTime.of(2026, 3, 15, 17, 0))
        .description("Design review for project")
        .location("Room 330")
        .status("Private")
        .build();

    Event event2 = SimpleEvent.getSimpleEventBuilder()
        .subject("Meeting")
        .start(LocalDateTime.of(2026, 3, 15, 15, 0))
        .end(LocalDateTime.of(2026, 3, 15, 17, 0))
        .description("Code walkthrough for project.")
        .location("Room 215")
        .status("Public")
        .build();

    Event event3 = SimpleEvent.getSimpleEventBuilder()
        .subject("Meeting")
        .start(LocalDateTime.of(2026, 3, 15, 15, 0))
        .end(LocalDateTime.of(2026, 3, 15, 17, 0))
        .description("Maintenance overview and planning.")
        .build();

    return new Event[] {event1, event2, event3};
  }

  private Event[] getUnequalEvents() {
    Event event1 = SimpleEvent.getSimpleEventBuilder()
        .subject("Meeting")
        .start(LocalDateTime.of(2026, 3, 15, 13, 0))
        .end(LocalDateTime.of(2026, 3, 15, 17, 0))
        .description("Design review for project.")
        .location("Room 330")
        .status("Private")
        .build();

    Event event2 = SimpleEvent.getSimpleEventBuilder()
        .subject("Birthday Party")
        .start(LocalDateTime.of(2026, 3, 15, 15, 0))
        .end(LocalDateTime.of(2026, 3, 15, 17, 0))
        .description("Code walkthrough for project.")
        .location("Room 215")
        .status("Public")
        .build();

    Event event3 = SimpleEvent.getSimpleEventBuilder()
        .subject("Meeting")
        .start(LocalDateTime.of(2026, 3, 15, 15, 0))
        .end(LocalDateTime.of(2026, 3, 15, 19, 0))
        .description("Maintenance overview and planning.")
        .build();

    return new Event[] {event1, event2, event3};
  }
}
