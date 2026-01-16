import static org.junit.Assert.assertEquals;

import calendar.model.AbstractEventBuilder;
import calendar.model.Calendar;
import calendar.model.CalendarModel;
import calendar.model.Event;
import calendar.model.EventProperty;
import calendar.model.SimpleEvent;
import calendar.model.TimeZoneCalendar;
import calendar.model.TimeZoneCalendarModel;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.TimeZone;
import org.junit.Before;
import org.junit.Test;

/**
 * This class represents the tests for the {@link TimeZoneCalendarModel} class, ensuring it meets
 * the specifications outlined in the {@link CalendarModel} interface.
 */
public class TimeZoneCalendarModelTest {
  private TimeZoneCalendarModel model;
  private TimeZone est;
  private TimeZone pst;
  private TimeZone ist;
  private TimeZone gmt;

  /**
   * Initializes the model, adds a calendar, and initializes several time zones before each test.
   */
  @Before
  public void setUp() {
    est = TimeZone.getTimeZone("America/New_York");
    pst = TimeZone.getTimeZone("America/Los_Angeles");
    ist = TimeZone.getTimeZone("Asia/Kolkata");
    gmt = TimeZone.getTimeZone("Europe/London");
    model = new TimeZoneCalendarModel();
    model.addCalendar("calendar1", est);
  }

  @Test(expected = IllegalArgumentException.class)
  public void testDuplicateCalendarCreationThrowsException() {
    model.addCalendar("calendar1", est);
  }

  @Test
  public void testTimeZoneCalendarCreated() {
    model.setActive("calendar1");
    String activeCalendar = model.getActiveCalendar().getName();
    assertEquals("calendar1", activeCalendar);
  }

  @Test
  public void testEditTimeZone() {
    model.setActive("calendar1");
    TimeZoneCalendar activeCalendar = model.getActiveCalendar();
    model.changeTimeZone("calendar1", pst);
    String timeZone = activeCalendar.getTimeZone().getID();
    assertEquals("America/Los_Angeles", timeZone);
    model.changeTimeZone("calendar1", ist);
    timeZone = activeCalendar.getTimeZone().getID();
    assertEquals("Asia/Kolkata", timeZone);
  }

  @Test(expected = IllegalArgumentException.class)
  public void testEditTimeZoneNonExistentCalendar() {
    model.changeTimeZone("calendar2", est);
  }

  @Test(expected = IllegalArgumentException.class)
  public void testEditCalendarSetSameName() {
    model.addCalendar("calendar2", est);
    model.renameCalendar("calendar2", "calendar1");
  }

  @Test
  public void testSetActiveCalendars() {
    model.setActive("calendar1");
    TimeZoneCalendar calendar = model.getActiveCalendar();
    assertEquals("calendar1", calendar.getName());
    model.addCalendar("calendar2", pst);
    model.setActive("calendar2");
    calendar = model.getActiveCalendar();
    assertEquals("calendar2", calendar.getName());
  }

  @Test
  public void testCreateAndModifyCalendars() {
    model.addCalendar("calendar2", est);
    model.setActive("calendar2");
    TimeZoneCalendar activeCalendar = model.getActiveCalendar();
    assertEquals("calendar2", activeCalendar.getName());
    String timeZone = activeCalendar.getTimeZone().getID();
    assertEquals("America/New_York", timeZone);
    model.changeTimeZone("calendar2", pst);
    timeZone = activeCalendar.getTimeZone().getID();
    assertEquals("America/Los_Angeles", timeZone);
  }

  @Test
  public void testRenameCalendar() {
    model.setActive("calendar1");
    TimeZoneCalendar activeCalendar = model.getActiveCalendar();
    assertEquals("calendar1", activeCalendar.getName());
    model.renameCalendar("calendar1", "New Name");
    assertEquals("New Name", model.getActiveCalendar().getName());
  }

  @Test(expected = IllegalArgumentException.class)
  public void testRenameNonExistentCalendar() {
    model.renameCalendar("calendar2", "calendar3");
  }

  @Test
  public void testCopyEventDiffCalendar() {
    model.addCalendar("calendar2", est);
    model.setActive("calendar1");
    Calendar calendar1 = model.getActiveCalendar();
    AbstractEventBuilder event1Builder = SimpleEvent.getSimpleEventBuilder()
        .subject("Meeting")
        .start(LocalDateTime.parse("2026-01-01T08:00"))
        .end(LocalDateTime.parse("2026-01-01T12:00"));
    calendar1.createEvent(event1Builder.build());
    model.copyEvent(
        "Meeting",
        LocalDateTime.parse("2026-01-01T08:00"),
        "calendar2",
        LocalDateTime.parse("2026-01-02T08:00")
    );

    model.setActive("calendar2");
    Calendar calendar2 = model.getActiveCalendar();

    List<Event> events = calendar2.getEvents(
        LocalDate.parse("2026-01-02")
    );

    event1Builder.start(LocalDateTime.parse("2026-01-02T08:00"))
            .end(LocalDateTime.parse("2026-01-02T12:00"));

    assertEquals(1, events.size());
    assertEquals(event1Builder.build(), events.get(0));
  }

  @Test
  public void testCopyEventSameCalendar() {
    model.setActive("calendar1");
    Calendar calendar1 = model.getActiveCalendar();
    AbstractEventBuilder event1Builder = SimpleEvent.getSimpleEventBuilder()
        .subject("Meeting")
        .start(LocalDateTime.parse("2026-01-01T08:00"))
        .end(LocalDateTime.parse("2026-01-01T12:00"));
    calendar1.createEvent(event1Builder.build());
    model.copyEvent(
        "Meeting",
        LocalDateTime.parse("2026-01-01T08:00"),
        "calendar1",
        LocalDateTime.parse("2026-01-02T08:00")
    );

    List<Event> events = calendar1.getEvents(
        LocalDateTime.parse("2026-01-01T00:00"),
        LocalDateTime.parse("2026-01-02T23:59")
    );

    assertEquals(2, events.size());
    assertEquals(event1Builder.build(), events.get(0));

    event1Builder.start(LocalDateTime.parse("2026-01-02T08:00"))
        .end(LocalDateTime.parse("2026-01-02T12:00"));

    assertEquals(event1Builder.build(), events.get(1));
  }

  @Test(expected = IllegalArgumentException.class)
  public void testCopyEventCreatesDuplicateSameCal() {
    model.setActive("calendar1");
    Calendar calendar1 = model.getActiveCalendar();
    Event event1 = SimpleEvent.getSimpleEventBuilder()
        .subject("Meeting")
        .start(LocalDateTime.parse("2026-01-01T08:00"))
        .end(LocalDateTime.parse("2026-01-01T12:00"))
        .build();
    calendar1.createEvent(event1);
    model.copyEvent(
        "Meeting",
        LocalDateTime.parse("2026-01-01T08:00"),
        "calendar1",
        LocalDateTime.parse("2026-01-01T08:00")
    );
  }

  @Test(expected = IllegalArgumentException.class)
  public void testCopyEventCreatesDuplicateDiffCal() {
    model.addCalendar("calendar2", est);
    model.setActive("calendar1");
    Calendar calendar1 = model.getActiveCalendar();
    Event event1 = SimpleEvent.getSimpleEventBuilder()
        .subject("Meeting")
        .start(LocalDateTime.parse("2026-01-01T08:00"))
        .end(LocalDateTime.parse("2026-01-01T12:00"))
        .build();
    calendar1.createEvent(event1);
    model.setActive("calendar2");
    Calendar calendar2 = model.getActiveCalendar();
    calendar2.createEvent(event1);
    model.copyEvent(
        "Meeting",
        LocalDateTime.parse("2026-01-01T08:00"),
        "calendar2",
        LocalDateTime.parse("2026-01-01T08:00")
    );
  }

  @Test
  public void testCopiedEventAddedToSeries() {
    model.addCalendar("calendar2", est);
    model.setActive("calendar2");
    Calendar calendar2 = model.getActiveCalendar();
    Event event1 = SimpleEvent.getSimpleEventBuilder()
        .subject("Meeting")
        .start(LocalDateTime.parse("2026-01-01T08:00"))
        .end(LocalDateTime.parse("2026-01-01T12:00"))
        .build();
    calendar2.createSeries(event1, "MWF", 5);
    model.setActive("calendar1");
    Calendar calendar1 = model.getActiveCalendar();
    Event event2 = SimpleEvent.getSimpleEventBuilder()
        .subject("Meeting")
        .start(LocalDateTime.parse("2026-01-12T08:00"))
        .end(LocalDateTime.parse("2026-01-12T12:00"))
        .build();
    calendar1.createEvent(event2);
    model.copyEvent(
        "Meeting",
        LocalDateTime.parse("2026-01-12T08:00"),
        "calendar2",
        LocalDateTime.parse("2026-01-12T08:00")
    );

    calendar2.editSeries(EventProperty.SUBJECT, event1, "New Subject");

    List<Event> events = calendar2.getEvents(
        LocalDateTime.parse("2026-01-01T00:00"),
        LocalDateTime.parse("2026-01-12T23:59")
    );

    String expected = "New Subject";

    assertEquals(6, events.size());
    for (Event value : events) {
      assertEquals(expected, value.getSubject());
    }
  }

  @Test
  public void testCopiedEventInvalidForSeries() {
    model.addCalendar("calendar2", est);
    model.setActive("calendar2");
    Calendar calendar2 = model.getActiveCalendar();
    Event event1 = SimpleEvent.getSimpleEventBuilder()
        .subject("Meeting")
        .start(LocalDateTime.parse("2026-01-01T08:00"))
        .end(LocalDateTime.parse("2026-01-01T12:00"))
        .build();
    calendar2.createSeries(event1, "MWF", 5);
    model.setActive("calendar1");
    Calendar calendar1 = model.getActiveCalendar();
    Event event2 = SimpleEvent.getSimpleEventBuilder()
        .subject("Meeting")
        .start(LocalDateTime.parse("2026-01-12T08:00"))
        .end(LocalDateTime.parse("2026-01-13T12:00"))
        .build();
    calendar1.createEvent(event2);
    model.copyEvent(
        "Meeting",
        LocalDateTime.parse("2026-01-12T08:00"),
        "calendar2",
        LocalDateTime.parse("2026-01-12T08:00")
    );

    calendar2.editSeries(EventProperty.SUBJECT, event1, "New Subject");

    List<Event> events = calendar2.getEvents(
        LocalDateTime.parse("2026-01-01T00:00"),
        LocalDateTime.parse("2026-01-12T23:59")
    );

    String expected = "New Subject";

    assertEquals(6, events.size());
    for (int i = 0; i < events.size(); i++) {
      if (i == events.size() - 1) {
        assertEquals("Meeting", events.get(i).getSubject());
      } else {
        assertEquals(expected, events.get(i).getSubject());
      }
    }
  }

  @Test(expected = IllegalArgumentException.class)
  public void testCopyNonExistentEvent() {
    model.addCalendar("calendar2", est);
    model.setActive("calendar1");
    model.copyEvent(
        "Meeting",
        LocalDateTime.parse("2026-01-01T08:00"),
        "calendar2",
        LocalDateTime.parse("2026-01-01T08:00")
    );
  }

  @Test(expected = IllegalArgumentException.class)
  public void testCopyEventWrongStartTime() {
    model.addCalendar("calendar2", est);
    model.setActive("calendar1");
    Event event = SimpleEvent.getSimpleEventBuilder()
        .subject("Meeting")
        .start(LocalDateTime.parse("2026-01-01T08:00"))
        .end(LocalDateTime.parse("2026-01-12T12:00"))
        .build();
    model.getActiveCalendar().createEvent(event);
    model.copyEvent(
        "Meeting",
        LocalDateTime.parse("2026-01-01T10:00"),
        "calendar2",
        LocalDateTime.parse("2026-01-01T10:00")
    );
  }

  @Test(expected = IllegalArgumentException.class)
  public void testCopyEventNonExistentCalendar() {
    model.setActive("calendar1");
    Calendar calendar1 = model.getActiveCalendar();
    Event event = SimpleEvent.getSimpleEventBuilder()
        .subject("Meeting")
        .start(LocalDateTime.parse("2026-01-01T08:00"))
        .end(LocalDateTime.parse("2026-01-01T12:00"))
        .build();
    calendar1.createEvent(event);
    model.copyEvent(
        "Meeting",
        LocalDateTime.parse("2026-01-01T08:00"),
        "calendar2",
        LocalDateTime.parse("2026-01-01T08:00")
    );
  }

  @Test
  public void testCopyEventDiffTimeZone() {
    model.addCalendar("calendar2", gmt);
    model.setActive("calendar1");
    Calendar calendar1 = model.getActiveCalendar();
    Event event = SimpleEvent.getSimpleEventBuilder()
        .subject("Meeting")
        .start(LocalDateTime.parse("2026-01-01T08:00"))
        .end(LocalDateTime.parse("2026-01-01T12:00"))
        .build();
    calendar1.createEvent(event);
    model.copyEvent(
        "Meeting",
        LocalDateTime.parse("2026-01-01T08:00"),
        "calendar2",
        LocalDateTime.parse("2026-01-01T08:00")
    );

    model.setActive("calendar2");
    Calendar calendar2 = model.getActiveCalendar();

    List<Event> events = calendar2.getEvents(
        LocalDate.parse("2026-01-01")
    );

    assertEquals(1, events.size());
    assertEquals(event, events.get(0));
  }

  @Test
  public void testCopyEventsOnDayDiffCal() {
    model.addCalendar("calendar2", est);
    model.setActive("calendar1");
    Calendar calendar1 = model.getActiveCalendar();
    AbstractEventBuilder event1Builder = SimpleEvent.getSimpleEventBuilder()
        .subject("Meeting")
        .start(LocalDateTime.parse("2026-01-01T08:00"))
        .end(LocalDateTime.parse("2026-01-01T12:00"));
    AbstractEventBuilder event2Builder = SimpleEvent.getSimpleEventBuilder()
        .subject("Class")
        .start(LocalDateTime.parse("2026-01-01T13:00"))
        .end(LocalDateTime.parse("2026-01-01T15:00"));
    calendar1.createEvent(event1Builder.build());
    calendar1.createEvent(event2Builder.build());
    assertEquals(2, model.copyEventsOn(
        LocalDate.parse("2026-01-01"),
        "calendar2",
        LocalDate.parse("2026-01-02")
    ));

    model.setActive("calendar2");
    Calendar calendar2 = model.getActiveCalendar();

    List<Event> events = calendar2.getEvents(
        LocalDateTime.parse("2026-01-02T00:00"),
        LocalDateTime.parse("2026-01-02T23:59")
    );

    event1Builder.start(LocalDateTime.parse("2026-01-02T08:00"))
        .end(LocalDateTime.parse("2026-01-02T12:00"));
    event2Builder.start(LocalDateTime.parse("2026-01-02T13:00"))
        .end(LocalDateTime.parse("2026-01-02T15:00"));

    assertEquals(2, events.size());
    assertEquals(event1Builder.build(), events.get(0));
    assertEquals(event2Builder.build(), events.get(1));
  }

  @Test
  public void testCopyEventsOnDaySameCal() {
    model.setActive("calendar1");
    Calendar calendar1 = model.getActiveCalendar();
    Event event1 = SimpleEvent.getSimpleEventBuilder()
        .subject("Meeting")
        .start(LocalDateTime.parse("2026-01-01T08:00"))
        .end(LocalDateTime.parse("2026-01-01T12:00"))
        .build();
    Event event2 = SimpleEvent.getSimpleEventBuilder()
        .subject("Class")
        .start(LocalDateTime.parse("2026-01-01T13:00"))
        .end(LocalDateTime.parse("2026-01-01T15:00"))
        .build();
    calendar1.createEvent(event1);
    calendar1.createEvent(event2);
    assertEquals(2, model.copyEventsOn(
        LocalDate.parse("2026-01-01"),
        "calendar1",
        LocalDate.parse("2026-01-02")
    ));

    List<Event> events = calendar1.getEvents(
        LocalDateTime.parse("2026-01-01T00:00"),
        LocalDateTime.parse("2026-01-02T23:59")
    );

    List<LocalDateTime> expected = List.of(
        LocalDateTime.parse("2026-01-01T08:00"),
        LocalDateTime.parse("2026-01-01T13:00"),
        LocalDateTime.parse("2026-01-02T08:00"),
        LocalDateTime.parse("2026-01-02T13:00")
    );

    assertEquals(4, events.size());
    for (int i = 0; i < events.size(); i++) {
      assertEquals(expected.get(i), events.get(i).getStartDateTime());
    }
  }

  @Test(expected = IllegalArgumentException.class)
  public void testCopyEventsOnDayCreatesDuplicateSameCal() {
    model.setActive("calendar1");
    Calendar calendar1 = model.getActiveCalendar();
    Event event1 = SimpleEvent.getSimpleEventBuilder()
        .subject("Meeting")
        .start(LocalDateTime.parse("2026-01-01T08:00"))
        .end(LocalDateTime.parse("2026-01-01T12:00"))
        .build();
    calendar1.createEvent(event1);
    model.copyEventsOn(
        LocalDate.parse("2026-01-01"),
        "calendar1",
        LocalDate.parse("2026-01-01")
    );
  }

  @Test(expected = IllegalArgumentException.class)
  public void testCopyEventsOnDayCreatesDuplicateDiffCal() {
    model.addCalendar("calendar2", est);
    model.setActive("calendar1");
    Calendar calendar1 = model.getActiveCalendar();
    Event event1 = SimpleEvent.getSimpleEventBuilder()
        .subject("Meeting")
        .start(LocalDateTime.parse("2026-01-01T08:00"))
        .end(LocalDateTime.parse("2026-01-01T12:00"))
        .build();
    calendar1.createEvent(event1);
    model.setActive("calendar2");
    Calendar calendar2 = model.getActiveCalendar();
    calendar2.createEvent(event1);
    model.copyEventsOn(
        LocalDate.parse("2026-01-01"),
        "calendar1",
        LocalDate.parse("2026-01-01")
    );
  }

  @Test
  public void testCopiedEventsOnDayAddedToSeries() {
    model.addCalendar("calendar2", est);
    model.setActive("calendar2");
    Calendar calendar2 = model.getActiveCalendar();
    Event event1 = SimpleEvent.getSimpleEventBuilder()
        .subject("Meeting")
        .start(LocalDateTime.parse("2026-01-01T08:00"))
        .end(LocalDateTime.parse("2026-01-01T12:00"))
        .build();
    calendar2.createSeries(event1, "MWF", 5);
    model.setActive("calendar1");
    Calendar calendar1 = model.getActiveCalendar();
    Event event2 = SimpleEvent.getSimpleEventBuilder()
        .subject("Meeting")
        .start(LocalDateTime.parse("2026-01-12T08:00"))
        .end(LocalDateTime.parse("2026-01-12T12:00"))
        .build();
    calendar1.createEvent(event2);
    assertEquals(1, model.copyEventsOn(
        LocalDate.parse("2026-01-12"),
        "calendar2",
        LocalDate.parse("2026-01-12")
    ));

    calendar2.editSeries(EventProperty.SUBJECT, event1, "New Subject");

    List<Event> events = calendar2.getEvents(
        LocalDateTime.parse("2026-01-01T00:00"),
        LocalDateTime.parse("2026-01-12T23:59")
    );

    String expected = "New Subject";

    assertEquals(6, events.size());
    for (Event value : events) {
      assertEquals(expected, value.getSubject());
    }
  }

  @Test
  public void testCopyZeroEventsOnDay() {
    model.addCalendar("calendar2", est);
    model.setActive("calendar1");
    assertEquals(0, model.copyEventsOn(
        LocalDate.parse("2026-01-01"),
        "calendar2",
        LocalDate.parse("2026-01-01")
    ));

    model.setActive("calendar2");
    Calendar calendar2 = model.getActiveCalendar();

    List<Event> events = calendar2.getEvents(
        LocalDateTime.parse("2026-01-01T00:00"),
        LocalDateTime.parse("2026-01-01T23:59")
    );

    assertEquals(0, events.size());
  }

  @Test(expected = IllegalArgumentException.class)
  public void testCopyEventsOnDayNonExistentCalendar() {
    model.setActive("calendar1");
    Calendar calendar1 = model.getActiveCalendar();
    Event event1 = SimpleEvent.getSimpleEventBuilder()
        .subject("Meeting")
        .start(LocalDateTime.parse("2026-01-01T08:00"))
        .end(LocalDateTime.parse("2026-01-01T12:00"))
        .build();
    Event event2 = SimpleEvent.getSimpleEventBuilder()
        .subject("Class")
        .start(LocalDateTime.parse("2026-01-01T13:00"))
        .end(LocalDateTime.parse("2026-01-01T15:00"))
        .build();
    calendar1.createEvent(event1);
    calendar1.createEvent(event2);
    model.copyEventsOn(
        LocalDate.parse("2026-01-01"),
        "calendar2",
        LocalDate.parse("2026-01-01")
    );
  }

  @Test
  public void testCopyEventsOnDayDiffTimeZone() {
    model.addCalendar("calendar2", gmt);
    model.setActive("calendar1");
    Calendar calendar1 = model.getActiveCalendar();
    AbstractEventBuilder event1Builder = SimpleEvent.getSimpleEventBuilder()
        .subject("Meeting")
        .start(LocalDateTime.parse("2026-01-01T08:00"))
        .end(LocalDateTime.parse("2026-01-01T12:00"));
    AbstractEventBuilder event2Builder = SimpleEvent.getSimpleEventBuilder()
        .subject("Class")
        .start(LocalDateTime.parse("2026-01-01T13:00"))
        .end(LocalDateTime.parse("2026-01-01T15:00"));
    calendar1.createEvent(event1Builder.build());
    calendar1.createEvent(event2Builder.build());
    assertEquals(2, model.copyEventsOn(
        LocalDate.parse("2026-01-01"),
        "calendar2",
        LocalDate.parse("2026-01-01")
    ));

    model.setActive("calendar2");
    Calendar calendar2 = model.getActiveCalendar();

    List<Event> events = calendar2.getEvents(
        LocalDateTime.parse("2026-01-01T00:00"),
        LocalDateTime.parse("2026-01-01T23:59")
    );

    event1Builder.start(LocalDateTime.parse("2026-01-01T13:00"))
        .end(LocalDateTime.parse("2026-01-01T17:00"));
    event2Builder.start(LocalDateTime.parse("2026-01-01T18:00"))
        .end(LocalDateTime.parse("2026-01-01T20:00"));

    assertEquals(2, events.size());
    assertEquals(event1Builder.build(), events.get(0));
    assertEquals(event2Builder.build(), events.get(1));
  }

  @Test
  public void testCopyEventsIntervalDiffCalendar() {
    model.addCalendar("calendar2", est);
    model.setActive("calendar1");
    Calendar calendar1 = model.getActiveCalendar();
    Event event1 = SimpleEvent.getSimpleEventBuilder()
        .subject("Meeting")
        .start(LocalDateTime.parse("2026-01-01T08:00"))
        .end(LocalDateTime.parse("2026-01-01T12:00"))
        .build();
    calendar1.createSeries(event1, "MWF", 10);
    model.setActive("calendar1");
    model.copyEventsBetween(
        LocalDate.parse("2026-01-01"),
        LocalDate.parse("2026-01-21"),
        "calendar2",
        LocalDate.parse("2026-02-01")
    );

    model.setActive("calendar2");
    Calendar calendar2 = model.getActiveCalendar();

    List<Event> events = calendar2.getEvents(
        LocalDateTime.parse("2026-02-01T00:00"),
        LocalDateTime.parse("2026-02-21T23:59")
    );

    List<LocalDateTime> expected = List.of(
        LocalDateTime.parse("2026-02-01T08:00"),
        LocalDateTime.parse("2026-02-02T08:00"),
        LocalDateTime.parse("2026-02-05T08:00"),
        LocalDateTime.parse("2026-02-07T08:00"),
        LocalDateTime.parse("2026-02-09T08:00"),
        LocalDateTime.parse("2026-02-12T08:00"),
        LocalDateTime.parse("2026-02-14T08:00"),
        LocalDateTime.parse("2026-02-16T08:00"),
        LocalDateTime.parse("2026-02-19T08:00"),
        LocalDateTime.parse("2026-02-21T08:00")
    );

    assertEquals(10, events.size());
    for (int i = 0; i < events.size(); i++) {
      assertEquals(expected.get(i), events.get(i).getStartDateTime());
    }
  }

  @Test
  public void testCopyEventsIntervalSameCalendar() {
    model.setActive("calendar1");
    Calendar calendar1 = model.getActiveCalendar();
    Event event1 = SimpleEvent.getSimpleEventBuilder()
        .subject("Meeting")
        .start(LocalDateTime.parse("2026-01-01T08:00"))
        .end(LocalDateTime.parse("2026-01-01T12:00"))
        .build();
    calendar1.createSeries(event1, "MWF", 5);
    model.setActive("calendar1");
    model.copyEventsBetween(
        LocalDate.parse("2026-01-01"),
        LocalDate.parse("2026-01-09"),
        "calendar1",
        LocalDate.parse("2026-01-12")
    );

    List<Event> events = calendar1.getEvents(
        LocalDateTime.parse("2026-01-01T00:00"),
        LocalDateTime.parse("2026-01-21T23:59")
    );

    List<LocalDateTime> expected = List.of(
        LocalDateTime.parse("2026-01-01T08:00"),
        LocalDateTime.parse("2026-01-02T08:00"),
        LocalDateTime.parse("2026-01-05T08:00"),
        LocalDateTime.parse("2026-01-07T08:00"),
        LocalDateTime.parse("2026-01-09T08:00"),
        LocalDateTime.parse("2026-01-12T08:00"),
        LocalDateTime.parse("2026-01-13T08:00"),
        LocalDateTime.parse("2026-01-16T08:00"),
        LocalDateTime.parse("2026-01-18T08:00"),
        LocalDateTime.parse("2026-01-20T08:00")
    );

    assertEquals(10, events.size());
    for (int i = 0; i < events.size(); i++) {
      assertEquals(expected.get(i), events.get(i).getStartDateTime());
    }
  }

  @Test(expected = IllegalArgumentException.class)
  public void testCopyEventsIntervalCreatesDuplicateSameCalendar() {
    model.setActive("calendar1");
    Calendar calendar1 = model.getActiveCalendar();
    Event event1 = SimpleEvent.getSimpleEventBuilder()
        .subject("Meeting")
        .start(LocalDateTime.parse("2026-01-01T08:00"))
        .end(LocalDateTime.parse("2026-01-01T12:00"))
        .build();
    calendar1.createSeries(event1, "MWF", 5);
    model.setActive("calendar1");
    model.copyEventsBetween(
        LocalDate.parse("2026-01-01"),
        LocalDate.parse("2026-01-09"),
        "calendar1",
        LocalDate.parse("2026-01-09")
    );
  }

  @Test(expected = IllegalArgumentException.class)
  public void testCopyEventsIntervalCreatesDuplicateDiffCalendar() {
    model.addCalendar("calendar2", est);
    model.setActive("calendar2");
    Calendar calendar2 = model.getActiveCalendar();
    Event event1 = SimpleEvent.getSimpleEventBuilder()
        .subject("Meeting")
        .start(LocalDateTime.parse("2026-01-01T08:00"))
        .end(LocalDateTime.parse("2026-01-01T12:00"))
        .build();
    calendar2.createSeries(event1, "MWF", 5);
    model.setActive("calendar1");
    Calendar calendar1 = model.getActiveCalendar();
    Event event2 = SimpleEvent.getSimpleEventBuilder()
        .subject("Meeting")
        .start(LocalDateTime.parse("2026-01-09T08:00"))
        .end(LocalDateTime.parse("2026-01-09T12:00"))
        .build();
    calendar1.createSeries(event2, "MWF", 6);
    model.copyEventsBetween(
        LocalDate.parse("2026-01-09"),
        LocalDate.parse("2026-01-21"),
        "calendar2",
        LocalDate.parse("2026-01-09")
    );
  }

  @Test
  public void testCopyEventsIntervalAddedToSeries() {
    model.addCalendar("calendar2", est);
    model.setActive("calendar2");
    Calendar calendar2 = model.getActiveCalendar();
    Event event1 = SimpleEvent.getSimpleEventBuilder()
        .subject("Meeting")
        .start(LocalDateTime.parse("2026-01-01T08:00"))
        .end(LocalDateTime.parse("2026-01-01T12:00"))
        .build();
    calendar2.createSeries(event1, "MWF", 5);
    model.setActive("calendar1");
    Calendar calendar1 = model.getActiveCalendar();
    Event event2 = SimpleEvent.getSimpleEventBuilder()
        .subject("Meeting")
        .start(LocalDateTime.parse("2026-01-12T08:00"))
        .end(LocalDateTime.parse("2026-01-12T12:00"))
        .build();
    calendar1.createSeries(event2, "MWF", 5);
    assertEquals(5, model.copyEventsBetween(
        LocalDate.parse("2026-01-12"),
        LocalDate.parse("2026-01-21"),
        "calendar2",
        LocalDate.parse("2026-01-12")
    ));

    calendar2.editSeries(EventProperty.SUBJECT, event1, "New Subject");

    List<Event> events = calendar2.getEvents(
        LocalDateTime.parse("2026-01-01T00:00"),
        LocalDateTime.parse("2026-01-21T23:59")
    );

    String expected = "New Subject";

    assertEquals(10, events.size());
    for (Event value : events) {
      assertEquals(expected, value.getSubject());
    }
  }

  @Test
  public void testCopyZeroEventsInInterval() {
    model.addCalendar("calendar2", est);
    model.setActive("calendar1");
    assertEquals(0, model.copyEventsBetween(
        LocalDate.parse("2026-01-01"),
        LocalDate.parse("2026-01-21"),
        "calendar2",
        LocalDate.parse("2026-01-01")
    ));

    model.setActive("calendar2");
    Calendar calendar2 = model.getActiveCalendar();

    List<Event> events = calendar2.getEvents(
        LocalDateTime.parse("2026-01-01T00:00"),
        LocalDateTime.parse("2026-01-21T23:59")
    );

    assertEquals(0, events.size());
  }

  @Test(expected = IllegalArgumentException.class)
  public void testCopyEventsInIntervalNonExistentCalendar() {
    model.setActive("calendar1");
    Calendar calendar1 = model.getActiveCalendar();
    Event event = SimpleEvent.getSimpleEventBuilder()
        .subject("Meeting")
        .start(LocalDateTime.parse("2026-01-01T08:00"))
        .end(LocalDateTime.parse("2026-01-01T12:00"))
        .build();
    calendar1.createSeries(event, "MWF", 10);
    model.copyEventsBetween(
        LocalDate.parse("2026-01-01"),
        LocalDate.parse("2026-01-21"),
        "calendar2",
        LocalDate.parse("2026-01-01")
    );
  }

  @Test(expected = IllegalArgumentException.class)
  public void testCopyEventsInvalidInterval() {
    model.addCalendar("calendar2", gmt);
    model.setActive("calendar1");
    Calendar calendar1 = model.getActiveCalendar();
    Event event = SimpleEvent.getSimpleEventBuilder()
        .subject("Meeting")
        .start(LocalDateTime.parse("2026-01-01T08:00"))
        .end(LocalDateTime.parse("2026-01-01T12:00"))
        .build();
    calendar1.createSeries(event, "MWF", 10);
    model.copyEventsBetween(
        LocalDate.parse("2026-01-21"),
        LocalDate.parse("2026-01-01"),
        "calendar2",
        LocalDate.parse("2026-01-21")
    );
  }

  @Test
  public void testCopyEventsInIntervalDiffTimeZone() {
    model.addCalendar("calendar2", gmt);
    model.setActive("calendar1");
    Calendar calendar1 = model.getActiveCalendar();
    Event event = SimpleEvent.getSimpleEventBuilder()
        .subject("Meeting")
        .start(LocalDateTime.parse("2026-01-01T08:00"))
        .end(LocalDateTime.parse("2026-01-01T12:00"))
        .build();
    calendar1.createSeries(event, "MWF", 10);
    assertEquals(10, model.copyEventsBetween(
        LocalDate.parse("2026-01-01"),
        LocalDate.parse("2026-01-21"),
        "calendar2",
        LocalDate.parse("2026-01-01")
    ));

    model.setActive("calendar2");
    Calendar calendar2 = model.getActiveCalendar();

    List<Event> events = calendar2.getEvents(
        LocalDateTime.parse("2026-01-01T00:00"),
        LocalDateTime.parse("2026-01-21T23:59")
    );

    List<LocalDateTime> expected = List.of(
        LocalDateTime.parse("2026-01-01T13:00"),
        LocalDateTime.parse("2026-01-02T13:00"),
        LocalDateTime.parse("2026-01-05T13:00"),
        LocalDateTime.parse("2026-01-07T13:00"),
        LocalDateTime.parse("2026-01-09T13:00"),
        LocalDateTime.parse("2026-01-12T13:00"),
        LocalDateTime.parse("2026-01-14T13:00"),
        LocalDateTime.parse("2026-01-16T13:00"),
        LocalDateTime.parse("2026-01-19T13:00"),
        LocalDateTime.parse("2026-01-21T13:00")
    );

    assertEquals(10, events.size());
    for (int i = 0; i < events.size(); i++) {
      assertEquals(expected.get(i), events.get(i).getStartDateTime());
      assertEquals(expected.get(i).plusHours(4), events.get(i).getEndDateTime());
    }
  }

  @Test
  public void testCopyEventsInIntervalEndpointInclusive() {
    model.addCalendar("calendar2", est);
    model.setActive("calendar1");
    Calendar calendar1 = model.getActiveCalendar();
    Event event = SimpleEvent.getSimpleEventBuilder()
        .subject("Meeting")
        .start(LocalDateTime.parse("2026-01-01T08:00"))
        .end(LocalDateTime.parse("2026-01-01T12:00"))
        .build();
    calendar1.createSeries(event, "MWF", 10);
    assertEquals(10, model.copyEventsBetween(
        LocalDate.parse("2026-01-01"),
        LocalDate.parse("2026-01-21"),
        "calendar2",
        LocalDate.parse("2026-01-01")
    ));

    model.setActive("calendar2");
    Calendar calendar2 = model.getActiveCalendar();

    List<Event> events = calendar2.getEvents(
        LocalDateTime.parse("2026-01-01T00:00"),
        LocalDateTime.parse("2026-01-21T23:59")
    );

    assertEquals(10, events.size());
    assertEquals(LocalDateTime.parse("2026-01-01T08:00"), events.get(0).getStartDateTime());
    assertEquals(
        LocalDateTime.parse("2026-01-21T12:00"),
        events.get(events.size() - 1).getEndDateTime()
    );
  }

  @Test
  public void testCopyEventsOnDayPreservesSeries() {
    model.addCalendar("calendar2", est);
    model.setActive("calendar1");
    Calendar calendar1 = model.getActiveCalendar();
    Event event = SimpleEvent.getSimpleEventBuilder()
        .subject("Meeting")
        .start(LocalDateTime.parse("2026-01-01T08:00"))
        .end(LocalDateTime.parse("2026-01-01T12:00"))
        .build();
    calendar1.createSeries(event, "MWF", 10);
    assertEquals(1, model.copyEventsOn(
        LocalDate.parse("2026-01-01"),
        "calendar2",
        LocalDate.parse("2026-01-01")
    ));
    assertEquals(1, model.copyEventsOn(
        LocalDate.parse("2026-01-02"),
        "calendar2",
        LocalDate.parse("2026-01-02")
    ));

    model.setActive("calendar2");
    Calendar calendar2 = model.getActiveCalendar();
    calendar2.editSeries(EventProperty.SUBJECT, event, "New Subject");

    List<Event> events = calendar2.getEvents(
        LocalDateTime.parse("2026-01-01T00:00"),
        LocalDateTime.parse("2026-01-02T23:59")
    );

    String expected = "New Subject";

    assertEquals(2, events.size());
    for (Event value : events) {
      assertEquals(expected, value.getSubject());
    }
  }

  @Test
  public void testCopyEventsIntervalPreservesSeries() {
    model.addCalendar("calendar2", est);
    model.setActive("calendar1");
    Calendar calendar1 = model.getActiveCalendar();
    Event event = SimpleEvent.getSimpleEventBuilder()
        .subject("Meeting")
        .start(LocalDateTime.parse("2026-01-01T08:00"))
        .end(LocalDateTime.parse("2026-01-01T12:00"))
        .build();
    calendar1.createSeries(event, "MWF", 10);
    assertEquals(10, model.copyEventsBetween(
        LocalDate.parse("2026-01-01"),
        LocalDate.parse("2026-01-21"),
        "calendar2",
        LocalDate.parse("2026-01-01")
    ));

    model.setActive("calendar2");
    Calendar calendar2 = model.getActiveCalendar();
    calendar2.editSeries(EventProperty.SUBJECT, event, "New Subject");

    List<Event> events = calendar2.getEvents(
        LocalDateTime.parse("2026-01-01T00:00"),
        LocalDateTime.parse("2026-01-21T23:59")
    );

    String expected = "New Subject";

    assertEquals(10, events.size());
    for (Event value : events) {
      assertEquals(expected, value.getSubject());
    }
  }

  @Test
  public void testCopyOnDayOnlyOverlappingSeries() {
    model.addCalendar("calendar2", est);
    model.setActive("calendar1");
    Calendar calendar1 = model.getActiveCalendar();
    Event event = SimpleEvent.getSimpleEventBuilder()
        .subject("Meeting")
        .start(LocalDateTime.parse("2026-01-01T08:00"))
        .end(LocalDateTime.parse("2026-01-01T12:00"))
        .build();
    calendar1.createSeries(event, "MWF", 10);
    assertEquals(1, model.copyEventsOn(
        LocalDate.parse("2026-01-05"),
        "calendar2",
        LocalDate.parse("2026-01-05")
    ));

    model.setActive("calendar2");
    Calendar calendar2 = model.getActiveCalendar();

    List<Event> events = calendar2.getEvents(
        LocalDateTime.parse("2026-01-01T00:00"),
        LocalDateTime.parse("2026-01-21T23:59")
    );

    LocalDateTime expected = LocalDateTime.parse("2026-01-05T08:00");

    assertEquals(1, events.size());
    assertEquals(expected, events.get(0).getStartDateTime());
  }

  @Test
  public void testCopyIntervalOnlyOverlappingSeries() {
    model.addCalendar("calendar2", est);
    model.setActive("calendar1");
    Calendar calendar1 = model.getActiveCalendar();
    Event event = SimpleEvent.getSimpleEventBuilder()
        .subject("Meeting")
        .start(LocalDateTime.parse("2026-01-01T08:00"))
        .end(LocalDateTime.parse("2026-01-01T12:00"))
        .build();
    calendar1.createSeries(event, "MWF", 10);
    assertEquals(3, model.copyEventsBetween(
        LocalDate.parse("2026-01-05"),
        LocalDate.parse("2026-01-09"),
        "calendar2",
        LocalDate.parse("2026-01-05")
    ));

    model.setActive("calendar2");
    Calendar calendar2 = model.getActiveCalendar();

    List<Event> events = calendar2.getEvents(
        LocalDateTime.parse("2026-01-01T00:00"),
        LocalDateTime.parse("2026-01-21T23:59")
    );

    List<LocalDateTime> expected = List.of(
        LocalDateTime.parse("2026-01-05T08:00"),
        LocalDateTime.parse("2026-01-07T08:00"),
        LocalDateTime.parse("2026-01-09T08:00")
    );

    assertEquals(3, events.size());
    for (int i = 0; i < events.size(); i++) {
      assertEquals(expected.get(i), events.get(i).getStartDateTime());
    }
  }

  @Test
  public void testCopyOnDaySameCopyInterval() {
    model.addCalendar("calendar2", est);
    model.addCalendar("calendar3", est);
    model.addCalendar("calendar4", est);

    AbstractEventBuilder event1Builder = SimpleEvent.getSimpleEventBuilder()
        .subject("Meeting")
        .start(LocalDateTime.parse("2026-01-01T08:00"))
        .end(LocalDateTime.parse("2026-01-01T12:00"));
    AbstractEventBuilder event2Builder = SimpleEvent.getSimpleEventBuilder()
        .subject("Class")
        .start(LocalDateTime.parse("2026-01-01T13:00"))
        .end(LocalDateTime.parse("2026-01-01T15:00"));

    model.setActive("calendar1");
    Calendar calendar1 = model.getActiveCalendar();
    calendar1.createEvent(event1Builder.build());
    calendar1.createEvent(event2Builder.build());
    assertEquals(2, model.copyEventsOn(
        LocalDate.parse("2026-01-01"),
        "calendar2",
        LocalDate.parse("2026-01-02")
    ));

    model.setActive("calendar3");
    Calendar calendar3 = model.getActiveCalendar();
    calendar3.createEvent(event1Builder.build());
    calendar3.createEvent(event2Builder.build());
    assertEquals(2, model.copyEventsBetween(
        LocalDate.parse("2026-01-01"),
        LocalDate.parse("2026-01-01"),
        "calendar4",
        LocalDate.parse("2026-01-02")
    ));

    event1Builder.start(LocalDateTime.parse("2026-01-02T08:00"))
        .end(LocalDateTime.parse("2026-01-02T12:00"));
    event2Builder.start(LocalDateTime.parse("2026-01-02T13:00"))
        .end(LocalDateTime.parse("2026-01-02T15:00"));

    model.setActive("calendar2");
    Calendar calendar2 = model.getActiveCalendar();
    List<Event> events1 = calendar2.getEvents(
        LocalDateTime.parse("2026-01-02T00:00"),
        LocalDateTime.parse("2026-01-02T23:59")
    );

    assertEquals(2, events1.size());
    assertEquals(event1Builder.build(), events1.get(0));
    assertEquals(event2Builder.build(), events1.get(1));

    model.setActive("calendar4");
    Calendar calendar4 = model.getActiveCalendar();
    List<Event> events2 = calendar4.getEvents(
        LocalDateTime.parse("2026-01-02T00:00"),
        LocalDateTime.parse("2026-01-02T23:59")
    );

    assertEquals(2, events2.size());
    assertEquals(event1Builder.build(), events2.get(0));
    assertEquals(event2Builder.build(), events2.get(1));
    assertEquals(events1, events2);
  }
}
