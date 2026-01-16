import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import calendar.model.AbstractEventBuilder;
import calendar.model.Calendar;
import calendar.model.Event;
import calendar.model.EventProperty;
import calendar.model.SimpleEvent;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.junit.Before;
import org.junit.Test;

/**
 * This abstract class represents the tests common to all implementations of the {@link Calendar}
 * interface. Concrete classes may make use of these tests by overriding the abstract method for
 * getting a calendar instance, {@link CalendarTest#getCalendar(String)}.
 */
public abstract class CalendarTest {

  Map<EventProperty, Function<Event, String>> propertyMap;
  Map<EventProperty, BiFunction<Event, String, Event>> editEventMap;
  protected Calendar calendar1;
  protected Event sampleEvent1;
  protected Event sampleEvent2;
  protected Event sampleEvent3;
  protected Event sampleEvent4;
  protected Event sampleEvent5;
  protected Event sampleEvent6;

  /**
   * Gets the concrete calendar class being tested.
   *
   * @return the concrete calendar instance
   */
  protected abstract Calendar getCalendar(String name);

  /**
   * Set up a calendar object and several events before each test.
   */
  @Before
  public void setUp() {
    calendar1 = getCalendar("Sample Calendar");
    sampleEvent1 = SimpleEvent.getSimpleEventBuilder()
        .subject("Meeting 1")
        .start(LocalDateTime.of(2026, 3, 15, 15, 0))
        .end(LocalDateTime.of(2026, 3, 15, 17, 0))
        .description("Design review for project.")
        .location("Room 330")
        .status("Private")
        .build();
    sampleEvent2 = SimpleEvent.getSimpleEventBuilder()
        .subject("Birthday Party")
        .start(LocalDateTime.of(2026, 3, 15, 15, 0))
        .end(LocalDateTime.of(2026, 3, 15, 17, 0))
        .description("Code walkthrough for project.")
        .location("Room 215")
        .status("Public")
        .build();
    sampleEvent3 = SimpleEvent.getSimpleEventBuilder()
        .subject("Meeting 2")
        .start(LocalDateTime.of(2026, 3, 15, 15, 0))
        .end(LocalDateTime.of(2026, 3, 15, 19, 0))
        .description("Maintenance overview and planning.")
        .build();
    sampleEvent4 = SimpleEvent.getSimpleEventBuilder()
        .subject("Class")
        .start(LocalDateTime.of(2026, 3, 15, 16, 30))
        .end(LocalDateTime.of(2026, 3, 15, 18, 0))
        .location("Room 550")
        .status("Public")
        .build();
    sampleEvent5 = SimpleEvent.getSimpleEventBuilder()
        .subject("Study Session")
        .start(LocalDateTime.of(2026, 3, 15, 23, 30))
        .end(LocalDateTime.of(2026, 3, 16, 1, 30))
        .build();
    sampleEvent6 = SimpleEvent.getSimpleEventBuilder()
        .subject("subject with words")
        .start(LocalDateTime.parse("2025-12-30T12:00"))
        .end(LocalDateTime.parse("2025-12-30T18:00"))
        .build();

    initPropertyMap();
    initEditEventMap();
  }

  @Test
  public void testCalendarName() {
    assertEquals("Sample Calendar", calendar1.getName());
  }

  @Test
  public void testGetDetailsOptional() {
    calendar1.createEvent(sampleEvent1);
    List<Event> eventsOnDay = calendar1.getEvents(LocalDate.parse("2026-03-15"));
    assertEquals(1, eventsOnDay.size());
    assertEquals("Design review for project.", eventsOnDay.get(0).getDescription());
    assertEquals("Meeting 1", eventsOnDay.get(0).getSubject());
    assertEquals("Room 330", eventsOnDay.get(0).getLocation());
    assertEquals("Private", eventsOnDay.get(0).getStatus());
    assertEquals("2026-03-15T15:00", eventsOnDay.get(0).getStartDateTime().toString());
    assertEquals("2026-03-15T17:00", eventsOnDay.get(0).getEndDateTime().toString());
  }

  @Test
  public void testGetDetailsRequired() {
    calendar1.createEvent(sampleEvent6);
    List<Event> eventsOnDay = calendar1.getEvents(LocalDate.parse("2025-12-30"));
    assertEquals(1, eventsOnDay.size());
    assertEquals("subject with words", eventsOnDay.get(0).getSubject());
    assertEquals("2025-12-30T12:00", eventsOnDay.get(0).getStartDateTime().toString());
    assertEquals("2025-12-30T18:00", eventsOnDay.get(0).getEndDateTime().toString());
  }


  @Test
  public void testCreateSeriesNumRepeats() {
    int numEvents = 6;
    calendar1.createSeries(sampleEvent6, "MWF", numEvents);
    LocalDate[] expectedDates = {
        LocalDate.parse("2025-12-30"),
        LocalDate.parse("2025-12-31"),
        LocalDate.parse("2026-01-02"),
        LocalDate.parse("2026-01-05"),
        LocalDate.parse("2026-01-07"),
        LocalDate.parse("2026-01-09")
    };

    List<Event> eventList = calendar1.getEvents(
        LocalDateTime.parse("2025-01-01T00:00"),
        LocalDateTime.parse("2026-12-31T23:59")
    );

    assertEquals(numEvents, eventList.size());
    for (int i = 0; i < expectedDates.length; i++) {
      assertEquals(expectedDates[i], eventList.get(i).getStartDateTime().toLocalDate());
      assertEquals(
          sampleEvent6.getStartDateTime().toLocalTime(),
          eventList.get(i).getStartDateTime().toLocalTime()
      );
    }
  }

  @Test
  public void testCreateSingleAllDayEvent() {
    Event allDayEvent = getCopyBuilder(sampleEvent1).end(null).build();
    calendar1.createEvent(allDayEvent);
    List<Event> eventsOnDay = calendar1.getEvents(LocalDate.parse("2026-03-15"));
    assertEquals(1, eventsOnDay.size());
    assertEquals("Design review for project.", eventsOnDay.get(0).getDescription());
    assertEquals("Meeting 1", eventsOnDay.get(0).getSubject());
    assertEquals("Room 330", eventsOnDay.get(0).getLocation());
    assertEquals("Private", eventsOnDay.get(0).getStatus());
    assertEquals("2026-03-15T08:00", eventsOnDay.get(0).getStartDateTime().toString());
    assertEquals("2026-03-15T17:00", eventsOnDay.get(0).getEndDateTime().toString());
  }


  @Test
  public void testCreateSeriesRepeatsUntil() {
    calendar1.createSeries(sampleEvent6, "MWF", LocalDate.parse("2026-01-16"));
    LocalDate[] expectedDates = {
        LocalDate.parse("2025-12-30"),
        LocalDate.parse("2025-12-31"),
        LocalDate.parse("2026-01-02"),
        LocalDate.parse("2026-01-05"),
        LocalDate.parse("2026-01-07"),
        LocalDate.parse("2026-01-09"),
        LocalDate.parse("2026-01-12"),
        LocalDate.parse("2026-01-14"),
        LocalDate.parse("2026-01-16")
    };

    List<Event> eventList = calendar1.getEvents(
        LocalDateTime.parse("2025-01-01T00:00"),
        LocalDateTime.parse("2026-12-31T23:59")
    );

    assertEquals(expectedDates.length, eventList.size());
    for (int i = 0; i < expectedDates.length; i++) {
      assertEquals(expectedDates[i], eventList.get(i).getStartDateTime().toLocalDate());
      assertEquals(
          sampleEvent6.getStartDateTime().toLocalTime(),
          eventList.get(i).getStartDateTime().toLocalTime()
      );
    }

    List<LocalDate> eventDates = eventList.stream()
        .map(e -> e.getStartDateTime().toLocalDate())
        .collect(Collectors.toList());

    assertTrue(eventDates.stream().max(LocalDate::compareTo).isPresent());
    assertEquals(
        LocalDate.parse("2026-01-16"),
        eventDates.stream().max(LocalDate::compareTo).get()
    );
  }

  @Test
  public void testCreateSeriesUntilDateOnNonEventDay() {
    calendar1.createSeries(sampleEvent6, "MWF", LocalDate.parse("2026-01-06"));
    LocalDate[] expectedDates = {
        LocalDate.parse("2025-12-30"),
        LocalDate.parse("2025-12-31"),
        LocalDate.parse("2026-01-02"),
        LocalDate.parse("2026-01-05")
    };

    List<Event> eventList = calendar1.getEvents(
        LocalDateTime.parse("2025-01-01T00:00"),
        LocalDateTime.parse("2026-12-31T23:59")
    );

    assertEquals(expectedDates.length, eventList.size());
    for (int i = 0; i < expectedDates.length; i++) {
      assertEquals(expectedDates[i], eventList.get(i).getStartDateTime().toLocalDate());
      assertEquals(
          sampleEvent6.getStartDateTime().toLocalTime(),
          eventList.get(i).getStartDateTime().toLocalTime()
      );
    }

    List<LocalDate> eventDates = eventList.stream()
        .map(e -> e.getStartDateTime().toLocalDate())
        .collect(Collectors.toList());

    assertTrue(eventDates.stream().max(LocalDate::compareTo).isPresent());
    assertEquals(
        LocalDate.parse("2026-01-05"),
        eventDates.stream().max(LocalDate::compareTo).get()
    );
  }

  @Test
  public void testCreateSeriesRepeatsOneWeekday() {
    calendar1.createSeries(sampleEvent6, "M", 5);
    LocalDate[] expectedDates = {
        LocalDate.parse("2025-12-30"),
        LocalDate.parse("2026-01-05"),
        LocalDate.parse("2026-01-12"),
        LocalDate.parse("2026-01-19"),
        LocalDate.parse("2026-01-26")
    };

    List<Event> eventList = calendar1.getEvents(
        LocalDateTime.parse("2025-01-01T00:00"),
        LocalDateTime.parse("2026-12-31T23:59")
    );

    assertEquals(expectedDates.length, eventList.size());
    for (int i = 0; i < expectedDates.length; i++) {
      assertEquals(expectedDates[i], eventList.get(i).getStartDateTime().toLocalDate());
    }
  }

  @Test
  public void testCreateSeriesWeekdaysOutOfOrder() {
    calendar1.createSeries(sampleEvent6, "WTMR", 5);
    LocalDate[] expectedDates = {
        LocalDate.parse("2025-12-30"),
        LocalDate.parse("2025-12-31"),
        LocalDate.parse("2026-01-01"),
        LocalDate.parse("2026-01-05"),
        LocalDate.parse("2026-01-06")
    };

    List<Event> eventList = calendar1.getEvents(
        LocalDateTime.parse("2025-01-01T00:00"),
        LocalDateTime.parse("2026-12-31T23:59")
    );

    assertEquals(expectedDates.length, eventList.size());
    for (int i = 0; i < expectedDates.length; i++) {
      assertEquals(expectedDates[i], eventList.get(i).getStartDateTime().toLocalDate());
    }
  }

  @Test
  public void testNoEventSpansMoreThanOneDay() {
    calendar1.createSeries(sampleEvent6, "MWF", LocalDate.parse("2026-01-16"));
    LocalDate[] expectedDates = {
        LocalDate.parse("2025-12-30"),
        LocalDate.parse("2025-12-31"),
        LocalDate.parse("2026-01-02"),
        LocalDate.parse("2026-01-05"),
        LocalDate.parse("2026-01-07"),
        LocalDate.parse("2026-01-09"),
        LocalDate.parse("2026-01-12"),
        LocalDate.parse("2026-01-14"),
        LocalDate.parse("2026-01-16")
    };

    List<Event> eventList = calendar1.getEvents(
        LocalDateTime.parse("2025-12-30T00:00"),
        LocalDateTime.parse("2026-01-16T23:59")
    );

    assertEquals(expectedDates.length, eventList.size());
    for (int i = 0; i < expectedDates.length; i++) {
      assertEquals(expectedDates[i], eventList.get(i).getStartDateTime().toLocalDate());
      assertEquals(expectedDates[i], eventList.get(i).getEndDateTime().toLocalDate());
    }
  }

  @Test(expected = IllegalArgumentException.class)
  public void testCheckTwoEventsSameParamNotCreated() {
    calendar1.createEvent(sampleEvent1);
    calendar1.createEvent(sampleEvent1);
  }

  @Test(expected = IllegalArgumentException.class)
  public void testCheckTwoSeriesSameParamNotCreated() {
    calendar1.createSeries(sampleEvent6, "MWF", LocalDate.parse("2026-01-16"));
    calendar1.createSeries(sampleEvent6, "MWF", LocalDate.parse("2026-01-16"));
  }

  @Test
  public void testEditSingleEventStartInSeries() {
    calendar1.createSeries(sampleEvent6, "MWF", LocalDate.parse("2026-01-16"));
    LocalDateTime[] expectedDateTimes = {
        LocalDateTime.parse("2025-12-30T11:00"),
        LocalDateTime.parse("2025-12-31T11:00"),
        LocalDateTime.parse("2026-01-02T10:00"),
        LocalDateTime.parse("2026-01-05T11:00"),
        LocalDateTime.parse("2026-01-07T11:00"),
        LocalDateTime.parse("2026-01-09T11:00"),
        LocalDateTime.parse("2026-01-12T11:00"),
        LocalDateTime.parse("2026-01-14T11:00"),
        LocalDateTime.parse("2026-01-16T11:00")
    };

    Event event6ToBeEdited = getCopyBuilder(sampleEvent6)
        .start(LocalDateTime.parse("2026-01-02T12:00"))
        .end(LocalDateTime.parse("2026-01-02T18:00"))
        .build();

    calendar1.editEvent(EventProperty.START, event6ToBeEdited, "2026-01-02T10:00");
    calendar1.editSeries(EventProperty.START, sampleEvent6, "2025-12-30T11:00");

    List<Event> eventList = calendar1.getEvents(
        LocalDateTime.parse("2025-12-30T00:00"),
        LocalDateTime.parse("2026-01-16T23:59")
    );

    assertEquals(expectedDateTimes.length, eventList.size());
    for (int i = 0; i < expectedDateTimes.length; i++) {
      assertEquals(expectedDateTimes[i], eventList.get(i).getStartDateTime());
    }
  }

  @Test
  public void testEditSingleEventSubjectInSeries() {
    calendar1.createSeries(sampleEvent6, "MWF", LocalDate.parse("2026-01-16"));

    Event event6ToBeEdited = getCopyBuilder(sampleEvent6)
        .start(LocalDateTime.parse("2026-01-02T12:00"))
        .end(LocalDateTime.parse("2026-01-02T18:00"))
        .build();

    calendar1.editEvent(EventProperty.SUBJECT, event6ToBeEdited, "New Subject");
    calendar1.editSeries(EventProperty.SUBJECT, sampleEvent6, "Series Subject");

    List<Event> eventList = calendar1.getEvents(
        LocalDateTime.parse("2025-12-30T00:00"),
        LocalDateTime.parse("2026-01-16T23:59")
    );

    for (int i = 0; i < eventList.size(); i++) {
      if (i == 2) {
        assertEquals("New Subject", eventList.get(i).getSubject());
      } else {
        assertEquals("Series Subject", eventList.get(i).getSubject());
      }
    }
  }

  @Test(expected = IllegalArgumentException.class)
  public void testCheckNonExistentEnumEdit() {
    calendar1.createEvent(sampleEvent6);
    calendar1.editEvent(
        EventProperty.valueOf("Email"),
        sampleEvent6,
        "exampleemail@whatever.com"
    );
  }


  @Test
  public void testGetEventsInDay() {
    calendar1.createEvent(sampleEvent1);
    calendar1.createEvent(sampleEvent2);
    calendar1.createEvent(sampleEvent3);
    calendar1.createEvent(sampleEvent4);
    List<Event> eventList = calendar1.getEvents(LocalDate.of(2026, 3, 15));
    String[] expected = {"Meeting 1", "Birthday Party", "Meeting 2", "Class"};
    for (int i = 0; i < eventList.size(); i++) {
      assertEquals(expected[i], eventList.get(i).getSubject());
    }
  }

  @Test
  public void testGetEventsInTimeFrame() {
    calendar1.createEvent(sampleEvent1);
    calendar1.createEvent(sampleEvent2);
    calendar1.createEvent(sampleEvent3);
    calendar1.createEvent(sampleEvent4);
    calendar1.createEvent(sampleEvent5);
    calendar1.createEvent(sampleEvent6);
    List<Event> eventList = calendar1.getEvents(LocalDateTime.of(2026, 3, 15, 17, 30),
        LocalDateTime.of(2026, 3, 15, 18, 0));
    String[] expected = {"Meeting 2", "Class"};
    for (int i = 0; i < eventList.size(); i++) {
      assertEquals(expected[i], eventList.get(i).getSubject());
    }
  }

  @Test
  public void testEditEvent() {
    calendar1.createEvent(sampleEvent1);
    List<String> expectedValues =
        List.of("subject2", "description2", "location2", "status2", "2025-10-18T16:00",
            "2025-10-18T17:00");
    List<EventProperty> expectedProperties =
        List.of(EventProperty.SUBJECT, EventProperty.DESCRIPTION, EventProperty.LOCATION,
            EventProperty.STATUS, EventProperty.START, EventProperty.END);

    for (int i = 0; i < expectedValues.size(); i++) {
      sampleEvent1 = editAndRetrieveEvent(calendar1, expectedProperties.get(i), sampleEvent1,
          expectedValues.get(i));
      assertPropertyEquals(expectedProperties.get(i), sampleEvent1, expectedValues.get(i));
    }
  }

  @Test
  public void testEditEventTime() {
    calendar1.createEvent(sampleEvent1);
    Event newEvent = editAndRetrieveEvent(
        calendar1,
        EventProperty.START,
        sampleEvent1,
        "2026-03-15T15:30"
    );
    calendar1.editEvent(EventProperty.END, newEvent, "2026-03-15T16:30");

    Event edited = calendar1.getEvents(LocalDate.parse("2026-03-15")).get(0);

    assertEquals(LocalDateTime.parse("2026-03-15T15:30"), edited.getStartDateTime());
    assertEquals(LocalDateTime.parse("2026-03-15T16:30"), edited.getEndDateTime());
  }

  @Test
  public void testEditSeriesTime() {
    calendar1.createSeries(sampleEvent1, "MWF", 6);
    calendar1.editSeries(EventProperty.START, sampleEvent1, "2026-03-15T15:30");

    LocalDateTime[] expectedDateTimes = {
        LocalDateTime.parse("2026-03-15T15:30"),
        LocalDateTime.parse("2026-03-16T15:30"),
        LocalDateTime.parse("2026-03-18T15:30"),
        LocalDateTime.parse("2026-03-20T15:30"),
        LocalDateTime.parse("2026-03-23T15:30"),
        LocalDateTime.parse("2026-03-25T15:30")
    };

    List<Event> events = calendar1.getEvents(
        LocalDateTime.parse("2026-03-15T00:00"),
        LocalDateTime.parse("2026-03-25T23:59")
    );

    for (int i = 0; i < events.size(); i++) {
      assertEquals(expectedDateTimes[i], events.get(i).getStartDateTime());
    }

    Event newIdentifier = getCopyBuilder(sampleEvent1)
        .start(LocalDateTime.parse("2026-03-15T15:30"))
        .build();

    calendar1.editSeries(EventProperty.START, newIdentifier, "2026-03-15T16:00");

    events = calendar1.getEvents(
        LocalDateTime.parse("2026-03-15T00:00"),
        LocalDateTime.parse("2026-03-25T23:59")
    );

    for (int i = 0; i < events.size(); i++) {
      assertEquals(expectedDateTimes[i].plusMinutes(30), events.get(i).getStartDateTime());
    }
  }

  @Test
  public void testEditEventIntoSeries() {
    Event single = SimpleEvent.getSimpleEventBuilder()
        .subject("subject with words")
        .start(LocalDateTime.parse("2026-01-10T00:00"))
        .end(LocalDateTime.parse("2026-01-10T18:00"))
        .build();
    calendar1.createEvent(single);
    calendar1.createSeries(sampleEvent6, "MWF", 6);

    calendar1.editEvent(EventProperty.START, single, "2026-01-10T12:00");
    calendar1.editSeries(EventProperty.SUBJECT, sampleEvent6, "New Subject");

    Event edited = calendar1.getEvents(LocalDate.parse("2026-01-10")).get(0);
    assertEquals("New Subject", edited.getSubject());
  }

  @Test
  public void testEditEventIntoMiddleOfSeries() {
    Event single = SimpleEvent.getSimpleEventBuilder()
        .subject("subject with words")
        .start(LocalDateTime.parse("2026-01-06T00:00"))
        .end(LocalDateTime.parse("2026-01-06T18:00"))
        .build();
    calendar1.createEvent(single);
    calendar1.createSeries(sampleEvent6, "MWF", 6);

    calendar1.editEvent(EventProperty.START, single, "2026-01-06T12:00");
    calendar1.editSeries(EventProperty.SUBJECT, sampleEvent6, "New Subject");

    List<Event> events = calendar1.getEvents(
        LocalDateTime.parse("2025-12-29T00:00"),
        LocalDateTime.parse("2026-01-09T23:59")
    );

    assertEquals(7, events.size());
    for (Event event : events) {
      assertEquals("New Subject", event.getSubject());
    }
  }

  @Test
  public void testEditedEventCannotBeInSeries() {
    Event single = SimpleEvent.getSimpleEventBuilder()
        .subject("subject with words")
        .start(LocalDateTime.parse("2026-01-10T00:00"))
        .end(LocalDateTime.parse("2026-01-11T18:00"))
        .build();
    calendar1.createEvent(single);
    calendar1.createSeries(sampleEvent6, "MWF", 6);

    calendar1.editEvent(EventProperty.START, single, "2026-01-10T12:00");
    calendar1.editSeries(EventProperty.SUBJECT, sampleEvent6, "New Subject");

    Event edited = calendar1.getEvents(LocalDate.parse("2026-01-10")).get(0);
    assertEquals("subject with words", edited.getSubject());
  }

  @Test
  public void testEditedNodeBecomesSeriesHead() {
    Event single = SimpleEvent.getSimpleEventBuilder()
        .subject("subject with words")
        .start(LocalDateTime.parse("2025-12-29T00:00"))
        .end(LocalDateTime.parse("2025-12-29T18:00"))
        .build();
    calendar1.createEvent(single);
    calendar1.createSeries(sampleEvent6, "MWF", 6);

    calendar1.editEvent(EventProperty.START, single, "2025-12-29T12:00");
    calendar1.editSeries(EventProperty.SUBJECT, sampleEvent6, "New Subject");

    List<Event> events = calendar1.getEvents(
        LocalDateTime.parse("2025-12-29T00:00"),
        LocalDateTime.parse("2026-01-09T23:59")
    );

    assertEquals(7, events.size());
    for (Event event : events) {
      assertEquals("New Subject", event.getSubject());
    }
  }

  @Test
  public void testEditSingleEventFromSeriesToSeries() {
    Event event = SimpleEvent.getSimpleEventBuilder()
        .subject("Appointment")
        .start(LocalDateTime.parse("2026-03-17T15:00"))
        .end(LocalDateTime.parse("2026-03-17T17:00"))
        .build();
    calendar1.createSeries(sampleEvent1, "MWF", 4);
    calendar1.createSeries(event, "TR", 3);

    calendar1.editEvent(EventProperty.SUBJECT, event, "Meeting 1");
    calendar1.editSeries(EventProperty.SUBJECT, sampleEvent1, "New Subject");

    String[] expectedSubjects = {
        "New Subject",
        "New Subject",
        "New Subject",
        "New Subject",
        "Appointment",
        "New Subject",
        "Appointment"
    };

    List<Event> events = calendar1.getEvents(
        LocalDateTime.parse("2026-03-15T00:00"),
        LocalDateTime.parse("2026-03-24T23:59")
    );

    for (int i = 0; i < expectedSubjects.length; i++) {
      assertEquals(expectedSubjects[i], events.get(i).getSubject());
    }
  }

  @Test
  public void testEditSingleEventIntoSingleEventSeries() {
    calendar1.createSeries(sampleEvent1, "MWF", 1);
    Event event = SimpleEvent.getSimpleEventBuilder()
        .subject("Different")
        .start(LocalDateTime.parse("2026-03-16T15:00"))
        .end(LocalDateTime.parse("2026-03-16T17:00"))
        .build();
    calendar1.createEvent(event);
    calendar1.editEvent(EventProperty.SUBJECT, event, "Meeting 1");
    calendar1.editSeries(EventProperty.SUBJECT, sampleEvent1, "New Subject");

    List<Event> events = calendar1.getEvents(
        LocalDateTime.parse("2026-03-15T00:00"),
        LocalDateTime.parse("2026-03-16T23:59")
    );

    for (Event value : events) {
      assertEquals("New Subject", value.getSubject());
    }
  }

  @Test
  public void testEditEventIntoSeriesAndEditEvents() {
    calendar1.createSeries(sampleEvent1, "MWF", 4);
    Event event = SimpleEvent.getSimpleEventBuilder()
        .subject("Different")
        .start(LocalDateTime.parse("2026-03-19T15:00"))
        .end(LocalDateTime.parse("2026-03-19T17:00"))
        .build();
    calendar1.createEvent(event);
    calendar1.editEvent(EventProperty.SUBJECT, event, "Meeting 1");
    Event edited = getCopyBuilder(event)
        .subject("Meeting 1")
        .build();
    calendar1.editEvents(EventProperty.SUBJECT, edited, "New Subject");

    List<Event> events = calendar1.getEvents(
        LocalDateTime.parse("2026-03-15T00:00"),
        LocalDateTime.parse("2026-03-16T23:59")
    );

    for (int i = 0; i < events.size(); i++) {
      if (i >= 3) {
        assertEquals("New Subject", events.get(i).getSubject());
      } else {
        assertEquals("Meeting 1", events.get(i).getSubject());
      }
    }
  }

  @Test
  public void testEditEventsStart() {
    calendar1.createSeries(sampleEvent1, "MWF", 10);
    List<String> expected = List.of(
        "2026-03-15T15:00",
        "2026-03-16T15:00",
        "2026-03-18T16:00",
        "2026-03-20T16:00",
        "2026-03-23T16:00",
        "2026-03-25T16:00",
        "2026-03-27T16:00",
        "2026-03-30T16:00",
        "2026-04-01T16:00",
        "2026-04-03T16:00"
    );

    Event start = getCopyBuilder(sampleEvent1)
        .start(LocalDateTime.parse("2026-03-18T15:00"))
        .end(LocalDateTime.parse("2026-03-18T17:00"))
        .build();

    calendar1.editEvents(EventProperty.START, start, "2026-03-18T16:00");
    List<Event> resultEvents = calendar1.getEvents(LocalDateTime.parse("2026-01-01T00:00"),
        LocalDateTime.parse("2026-12-31T23:59"));

    assertEquals(10, resultEvents.size());

    for (int i = 0; i < expected.size(); i++) {
      assertEquals(expected.get(i), resultEvents.get(i).getStartDateTime().toString());
    }
  }

  @Test
  public void testEditEventsEnd() {
    calendar1.createSeries(sampleEvent1, "MWF", 10);
    List<String> expected = List.of(
        "2026-03-15T17:00",
        "2026-03-16T17:00",
        "2026-03-18T17:00",
        "2026-03-20T17:00",
        "2026-03-23T17:00",
        "2026-03-25T16:00",
        "2026-03-27T16:00",
        "2026-03-30T16:00",
        "2026-04-01T16:00",
        "2026-04-03T16:00"
    );

    Event start = getCopyBuilder(sampleEvent1)
        .start(LocalDateTime.parse("2026-03-25T15:00"))
        .end(LocalDateTime.parse("2026-03-25T17:00"))
        .build();

    calendar1.editEvents(EventProperty.END, start, "2026-03-25T16:00");
    List<Event> resultEvents = calendar1.getEvents(LocalDateTime.parse("2026-01-01T00:00"),
        LocalDateTime.parse("2026-12-31T23:59"));

    assertEquals(10, resultEvents.size());

    for (int i = 0; i < expected.size(); i++) {
      assertEquals(expected.get(i), resultEvents.get(i).getEndDateTime().toString());
    }
  }

  @Test
  public void testEditEventsDescription() {
    calendar1.createSeries(sampleEvent1, "MWF", 10);
    List<String> expected = List.of(
        "Design review for project.",
        "Design review for project.",
        "Design review for project.",
        "New Description",
        "New Description",
        "New Description",
        "New Description",
        "New Description",
        "New Description",
        "New Description"
    );

    Event start = getCopyBuilder(sampleEvent1)
        .start(LocalDateTime.parse("2026-03-20T15:00"))
        .end(LocalDateTime.parse("2026-03-20T17:00"))
        .build();

    calendar1.editEvents(EventProperty.DESCRIPTION, start, "New Description");
    List<Event> resultEvents = calendar1.getEvents(LocalDateTime.parse("2026-01-01T00:00"),
        LocalDateTime.parse("2026-12-31T23:59"));

    assertEquals(10, resultEvents.size());

    for (int i = 0; i < expected.size(); i++) {
      assertEquals(expected.get(i), resultEvents.get(i).getDescription());
    }
  }

  @Test
  public void testEditSeriesStart() {
    calendar1.createSeries(sampleEvent1, "MWF", 10);
    List<String> expected = List.of(
        "2026-03-15T16:00",
        "2026-03-16T16:00",
        "2026-03-18T16:00",
        "2026-03-20T16:00",
        "2026-03-23T16:00",
        "2026-03-25T16:00",
        "2026-03-27T16:00",
        "2026-03-30T16:00",
        "2026-04-01T16:00",
        "2026-04-03T16:00"
    );

    calendar1.editSeries(EventProperty.START, sampleEvent1, "2026-03-15T16:00");
    List<Event> resultEvents = calendar1.getEvents(LocalDateTime.parse("2026-01-01T00:00"),
        LocalDateTime.parse("2026-12-31T23:59"));

    assertEquals(10, resultEvents.size());

    for (int i = 0; i < expected.size(); i++) {
      assertEquals(expected.get(i), resultEvents.get(i).getStartDateTime().toString());
    }
  }

  @Test
  public void testEditSeriesEnd() {
    calendar1.createSeries(sampleEvent1, "MWF", 10);
    List<String> expected = List.of(
        "2026-03-15T16:00",
        "2026-03-16T16:00",
        "2026-03-18T16:00",
        "2026-03-20T16:00",
        "2026-03-23T16:00",
        "2026-03-25T16:00",
        "2026-03-27T16:00",
        "2026-03-30T16:00",
        "2026-04-01T16:00",
        "2026-04-03T16:00"
    );

    calendar1.editSeries(EventProperty.END, sampleEvent1, "2026-03-15T16:00");
    List<Event> resultEvents = calendar1.getEvents(LocalDateTime.parse("2026-01-01T00:00"),
        LocalDateTime.parse("2026-12-31T23:59"));

    assertEquals(10, resultEvents.size());

    for (int i = 0; i < expected.size(); i++) {
      assertEquals(expected.get(i), resultEvents.get(i).getEndDateTime().toString());
    }
  }

  @Test
  public void testEditSeriesDescription() {
    int numEvents = 10;
    calendar1.createSeries(sampleEvent1, "MWF", numEvents);
    String expected = "New Description";

    calendar1.editSeries(EventProperty.DESCRIPTION, sampleEvent1, "New Description");
    List<Event> resultEvents = calendar1.getEvents(LocalDateTime.parse("2026-01-01T00:00"),
        LocalDateTime.parse("2026-12-31T23:59"));

    assertEquals(10, resultEvents.size());

    for (int i = 0; i < numEvents; i++) {
      assertEquals(expected, resultEvents.get(i).getDescription());
    }
  }

  @Test
  public void testCreateAndEditSeriesSingleEvent() {
    calendar1.createSeries(sampleEvent1, "MWF", 1);

    List<Event> resultList = calendar1.getEvents(LocalDate.parse("2026-03-15"));

    assertEquals(1, resultList.size());
    assertEquals(sampleEvent1, resultList.get(0));

    calendar1.editEvent(EventProperty.START, sampleEvent1, "2026-03-15T16:00");

    resultList = calendar1.getEvents(LocalDate.parse("2026-03-15"));
    Event edited = getCopyBuilder(sampleEvent1)
        .start(LocalDateTime.parse("2026-03-15T16:00"))
        .build();

    assertEquals(1, resultList.size());
    assertEquals(edited, resultList.get(0));
  }

  @Test
  public void testCreateSeriesAndEditFirstEventStart() {
    calendar1.createSeries(sampleEvent1, "MWF", 2);
    calendar1.editEvent(EventProperty.START, sampleEvent1, "2026-03-15T16:00");

    Event firstEvent = calendar1.getEvents(LocalDate.parse("2026-03-15")).get(0);
    calendar1.editSeries(EventProperty.SUBJECT, firstEvent, "New first subject");
    List<Event> events = calendar1.getEvents(
        LocalDateTime.parse("2026-03-15T00:00"),
        LocalDateTime.parse("2026-03-16T23:59")
    );
    assertEquals("New first subject", events.get(0).getSubject());
    assertEquals("Meeting 1", events.get(1).getSubject());

    Event secondEvent = calendar1.getEvents(LocalDate.parse("2026-03-16")).get(0);
    calendar1.editSeries(EventProperty.SUBJECT, secondEvent, "New second subject");
    events = calendar1.getEvents(
        LocalDateTime.parse("2026-03-15T00:00"),
        LocalDateTime.parse("2026-03-16T23:59")
    );
    assertEquals("New first subject", events.get(0).getSubject());
    assertEquals("New second subject", events.get(1).getSubject());
  }

  @Test
  public void testCreateSingleEventSeriesAndEditEvents() {
    calendar1.createSeries(sampleEvent1, "MWF", 1);
    calendar1.editEvents(EventProperty.LOCATION, sampleEvent1, "New Location");
    List<Event> resultList = calendar1.getEvents(LocalDate.parse("2026-03-15"));

    assertEquals("New Location", resultList.get(0).getLocation());
  }

  @Test
  public void testBusy() {
    calendar1.createEvent(sampleEvent1);
    assertEquals("Available", calendar1.getStatus(LocalDateTime.parse("2026-03-15T00:00")));
    assertEquals("Busy", calendar1.getStatus(sampleEvent1.getStartDateTime()));
    assertEquals("Busy", calendar1.getStatus(LocalDateTime.parse("2026-03-15T16:00")));
    assertEquals("Busy", calendar1.getStatus(sampleEvent1.getEndDateTime()));
    assertEquals("Available", calendar1.getStatus(LocalDateTime.parse("2026-03-16T00:00")));
  }

  @Test
  public void testInvalidInputsCreateSeriesNumEvents() {
    Event[] events = {
        sampleEvent1,
        sampleEvent2,
        sampleEvent3,
        sampleEvent4,
        sampleEvent5,
        sampleEvent6
    };
    String[] weekdays = {"MWF", "MWF", "MWFB", "", "MWFB", ""};
    int[] numEvents = {0, -2, 3, 4, -3, -4};

    for (int i = 0; i < events.length; i++) {
      try {
        calendar1.createSeries(events[i], weekdays[i], numEvents[i]);
        fail();
      } catch (IllegalArgumentException e) {
        assert true;
      } catch (Exception e) {
        fail();
      }
    }
  }

  @Test
  public void testInvalidInputsCreateSeriesUntil() {
    Event[] events = {
        sampleEvent1,
        sampleEvent2,
        sampleEvent3,
        sampleEvent4,
        sampleEvent5
    };
    String[] weekdays = {"MWF", "MWF", "MWFB", "", "MWFB"};
    LocalDate[] untils = {
        LocalDate.parse("2026-03-04"),
        LocalDate.parse("2026-03-14"),
        LocalDate.parse("2026-03-31"),
        LocalDate.parse("2026-03-31"),
        LocalDate.parse("2026-03-31"),
    };

    for (int i = 0; i < events.length; i++) {
      try {
        calendar1.createSeries(events[i], weekdays[i], untils[i]);
        fail();
      } catch (IllegalArgumentException e) {
        assert true;
      } catch (Exception e) {
        fail();
      }
    }
  }

  @Test(expected = IllegalArgumentException.class)
  public void testEditEventToDuplicateThrowsException() {
    calendar1.createEvent(sampleEvent1);
    calendar1.createEvent(sampleEvent2);
    calendar1.editEvent(EventProperty.SUBJECT, sampleEvent2, "Meeting 1");
  }

  @Test(expected = IllegalArgumentException.class)
  public void testEditEventsWithInvalidEvent() {
    calendar1.createEvent(sampleEvent1);
    Event nonExistentEvent = SimpleEvent.getSimpleEventBuilder()
        .subject("Non-existent Event")
        .start(LocalDateTime.of(2026, 1, 1, 10, 0))
        .end(LocalDateTime.of(2026, 1, 1, 11, 0))
        .build();
    calendar1.editEvents(EventProperty.SUBJECT, nonExistentEvent, "New Subject");
  }

  @Test(expected = IllegalArgumentException.class)
  public void testEditEventsInvalid() {
    calendar1.createSeries(sampleEvent1, "MWF", 20);
    calendar1.editEvents(EventProperty.START, sampleEvent1, "2026-03-19T16:00");
  }

  @Test(expected = IllegalArgumentException.class)
  public void testEditSeriesToSpanMultipleDays() {
    calendar1.createSeries(sampleEvent1, "MWF", 20);
    calendar1.editSeries(EventProperty.START, sampleEvent1, "2026-03-19T16:00");
  }

  @Test(expected = IllegalArgumentException.class)
  public void testEditSeriesEndTimeBeforeStartTime() {
    calendar1.createSeries(sampleEvent1, "MWF", 20);
    calendar1.editSeries(EventProperty.END, sampleEvent1, "2026-03-15T14:00");
  }

  @Test(expected = IllegalArgumentException.class)
  public void testCreateDuplicateSeriesDifferentEndTimes() {
    Event event1 = SimpleEvent.getSimpleEventBuilder()
        .subject("Subject")
        .start(LocalDateTime.parse("2026-01-01T08:00"))
        .end(LocalDateTime.parse("2026-01-01T12:00"))
        .build();

    Event event2 = SimpleEvent.getSimpleEventBuilder()
        .subject("Subject")
        .start(LocalDateTime.parse("2026-01-01T08:00"))
        .end(LocalDateTime.parse("2026-01-01T11:00"))
        .build();

    calendar1.createSeries(event1, "MWF", 10);
    calendar1.createSeries(event2, "MWF", 10);
  }

  @Test(expected = IllegalArgumentException.class)
  public void testCreateSeriesSpanningMultipleDays() {
    Event event1 = SimpleEvent.getSimpleEventBuilder()
        .subject("Subject")
        .start(LocalDateTime.parse("2026-01-01T08:00"))
        .end(LocalDateTime.parse("2026-01-02T12:00"))
        .build();

    calendar1.createSeries(event1, "MWF", 10);
  }

  @Test(expected = IllegalArgumentException.class)
  public void testCreateOverlappingSeries() {
    Event event1 = SimpleEvent.getSimpleEventBuilder()
        .subject("Subject")
        .start(LocalDateTime.parse("2026-01-01T08:00"))
        .end(LocalDateTime.parse("2026-01-01T12:00"))
        .build();

    Event event2 = SimpleEvent.getSimpleEventBuilder()
        .subject("Subject")
        .start(LocalDateTime.parse("2025-12-30T08:00"))
        .end(LocalDateTime.parse("2025-12-30T12:00"))
        .build();

    calendar1.createSeries(event1, "MWF", 10);
    calendar1.createSeries(event2, "MWF", 10);
  }

  @Test(expected = IllegalArgumentException.class)
  public void testEditEventBetweenSeriesEvents() {
    calendar1.createSeries(sampleEvent1, "MWF", 10);
    Event between = SimpleEvent.getSimpleEventBuilder()
        .subject("Meeting 1")
        .start(LocalDateTime.parse("2026-03-17T15:00"))
        .end(LocalDateTime.parse("2026-03-17T17:00"))
        .build();

    calendar1.editEvents(EventProperty.SUBJECT, between, "New Subject");
  }

  @Test(expected = IllegalArgumentException.class)
  public void testEditSeriesCreatesDuplicateEvent() {
    calendar1.createSeries(sampleEvent1, "MWF", 10);
    Event other = SimpleEvent.getSimpleEventBuilder()
        .subject("Meeting 1")
        .start(LocalDateTime.parse("2026-03-18T16:00"))
        .end(LocalDateTime.parse("2026-03-18T17:00"))
        .build();

    calendar1.createEvent(other);
    calendar1.editSeries(EventProperty.START, sampleEvent1, "2026-03-15T16:00");
  }

  @Test(expected = IllegalArgumentException.class)
  public void testEditSeriesOldTimeInvalid() {
    calendar1.createSeries(sampleEvent1, "MWF", 10);
    calendar1.editSeries(EventProperty.START, sampleEvent1, "2026-03-15T16:00");
    calendar1.editSeries(EventProperty.END, sampleEvent1, "2026-03-15T15:30");
  }

  @Test(expected = IllegalArgumentException.class)
  public void testEditStartTimeAfterEndTime() {
    calendar1.createEvent(sampleEvent1);
    calendar1.editEvent(EventProperty.START, sampleEvent1, "2026-03-15T18:00");
  }

  @Test(expected = IllegalArgumentException.class)
  public void testEditEndTimeAfterStartTime() {
    calendar1.createEvent(sampleEvent1);
    calendar1.editEvent(EventProperty.END, sampleEvent1, "2026-03-15T14:00");
  }

  @Test(expected = IllegalArgumentException.class)
  public void testMisspellSubject1() {
    calendar1.createSeries(sampleEvent1, "MWF", 10);

    Event misspelledEvent = SimpleEvent.getSimpleEventBuilder()
        .subject("Metting 1")  // Misspelled: missing an 'e'
        .start(LocalDateTime.of(2026, 3, 15, 15, 0))
        .build();

    calendar1.editSeries(EventProperty.SUBJECT, misspelledEvent, "New Subject");
  }

  @Test(expected = IllegalArgumentException.class)
  public void testMisspellSubject2() {
    calendar1.createSeries(sampleEvent1, "MWF", 10);

    Event misspelledEvent = SimpleEvent.getSimpleEventBuilder()
        .subject("Metting 1")  // Misspelled: missing an 'e'
        .start(LocalDateTime.of(2026, 3, 15, 15, 0))
        .build();

    calendar1.editEvent(EventProperty.SUBJECT, misspelledEvent, "New Subject");
  }


  @Test
  public void testEditEventsStartOnFirstEvent() {
    calendar1.createSeries(sampleEvent1, "MWF", 10);
    List<String> expected = List.of(
        "2026-03-15T16:00",
        "2026-03-16T16:00",
        "2026-03-18T16:00",
        "2026-03-20T16:00",
        "2026-03-23T16:00",
        "2026-03-25T16:00",
        "2026-03-27T16:00",
        "2026-03-30T16:00",
        "2026-04-01T16:00",
        "2026-04-03T16:00"
    );

    calendar1.editEvents(EventProperty.START, sampleEvent1, "2026-03-15T16:00");
    List<Event> resultEvents = calendar1.getEvents(LocalDateTime.parse("2026-01-01T00:00"),
        LocalDateTime.parse("2026-12-31T23:59"));

    assertEquals(10, resultEvents.size());

    for (int i = 0; i < expected.size(); i++) {
      assertEquals(expected.get(i), resultEvents.get(i).getStartDateTime().toString());
    }
  }

  @Test
  public void testEditSeriesOnMiddleEvent() {
    calendar1.createSeries(sampleEvent1, "MWF", 10);
    List<String> expected = List.of(
        "2026-03-15T16:00",
        "2026-03-16T16:00",
        "2026-03-18T16:00",
        "2026-03-20T16:00",
        "2026-03-23T16:00",
        "2026-03-25T16:00",
        "2026-03-27T16:00",
        "2026-03-30T16:00",
        "2026-04-01T16:00",
        "2026-04-03T16:00"
    );

    Event start = getCopyBuilder(sampleEvent1)
        .start(LocalDateTime.parse("2026-03-18T15:00"))
        .end(LocalDateTime.parse("2026-03-18T17:00"))
        .build();

    calendar1.editSeries(EventProperty.START, start, "2026-03-18T16:00");
    List<Event> resultEvents = calendar1.getEvents(LocalDateTime.parse("2026-01-01T00:00"),
        LocalDateTime.parse("2026-12-31T23:59"));

    assertEquals(10, resultEvents.size());

    for (int i = 0; i < expected.size(); i++) {
      assertEquals(expected.get(i), resultEvents.get(i).getStartDateTime().toString());
    }
  }

  private void initPropertyMap() {
    propertyMap = new HashMap<>();
    propertyMap.put(EventProperty.SUBJECT, Event::getSubject);
    propertyMap.put(EventProperty.DESCRIPTION, Event::getDescription);
    propertyMap.put(EventProperty.LOCATION, Event::getLocation);
    propertyMap.put(EventProperty.STATUS, Event::getStatus);
    propertyMap.put(EventProperty.START, e -> e.getStartDateTime().toString());
    propertyMap.put(EventProperty.END, e -> e.getEndDateTime().toString());
  }

  private void initEditEventMap() {
    editEventMap = new HashMap<>();
    editEventMap.put(EventProperty.SUBJECT, (e, value) -> getCopyBuilder(e).subject(value).build());
    editEventMap.put(EventProperty.DESCRIPTION,
        (e, value) -> getCopyBuilder(e).description(value).build());
    editEventMap.put(EventProperty.LOCATION,
        (e, value) -> getCopyBuilder(e).location(value).build());
    editEventMap.put(EventProperty.STATUS, (e, value) -> getCopyBuilder(e).status(value).build());
    editEventMap.put(EventProperty.START,
        (e, value) -> getCopyBuilder(e).start(LocalDateTime.parse(value)).build());
    editEventMap.put(EventProperty.END,
        (e, value) -> getCopyBuilder(e).end(LocalDateTime.parse(value)).build());
  }

  private AbstractEventBuilder getCopyBuilder(Event event) {
    return SimpleEvent.getSimpleEventBuilder()
        .subject(event.getSubject())
        .description(event.getDescription())
        .location(event.getLocation())
        .status(event.getStatus())
        .start(event.getStartDateTime())
        .end(event.getEndDateTime());
  }

  private void assertPropertyEquals(EventProperty property, Event event, String value) {
    Function<Event, String> func = propertyMap.get(property);
    assertEquals(value, func.apply(event));
  }

  private Event editAndRetrieveEvent(Calendar calendar, EventProperty property, Event event,
                                     String value) {
    calendar.editEvent(property, event, value);
    BiFunction<Event, String, Event> func = editEventMap.get(property);
    return func.apply(event, value);
  }
}
