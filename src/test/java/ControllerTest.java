import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import calendar.controller.CalendarController;
import calendar.model.Event;
import calendar.model.EventProperty;
import calendar.model.SimpleEvent;
import calendar.model.TimeZoneCalendar;
import calendar.view.CalendarView;
import java.io.File;
import java.io.IOException;
import java.io.StringReader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.TimeZone;
import mock.MockTimeZoneCalendar;
import mock.MockView;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

/**
 * This abstract class represents the integration tests for all concrete classes implementing the
 * {@link CalendarController} interface. Concrete classes may override the abstract method to
 * provide their constructor for objects used in the tests.
 */
public abstract class ControllerTest {
  protected StringBuilder log;
  protected StringBuilder modelLog;
  protected String uniqueString;
  protected List<Event> uniqueEventList;
  protected TimeZone uniqueTimeZone;
  protected int uniqueInt;
  protected TimeZoneCalendar uniqueCalendar;
  protected CalendarView mockView;
  protected CalendarController controller;
  protected Readable input;

  /**
   * Gets an instance of the concrete controller class being tested with the given input and view.
   * The mock model is initialized internally according to the controller being instantiated.
   *
   * @param in the input
   * @return the SimpleController instance
   */
  protected abstract CalendarController getController(
      Readable in
  );

  /**
   * Creates necessary objects to initialize mocks used for integration testing.
   */
  @Before
  public void setUp() {
    log = new StringBuilder();
    modelLog = new StringBuilder();
    uniqueString = "dj1w@u3erh2184^2";
    uniqueInt = 281749;
    createResDirectory();

    Event event = SimpleEvent.getSimpleEventBuilder()
        .subject("<subject>")
        .start(LocalDateTime.of(2026, 5, 12, 15, 0))
        .end(LocalDateTime.of(2026, 5, 12, 18, 0))
        .description("Interesting Description!")
        .build();

    uniqueEventList = new ArrayList<>() {{
          add(event);
        }};

    uniqueTimeZone = TimeZone.getTimeZone("UTC");

    uniqueCalendar = new MockTimeZoneCalendar(log, uniqueString, uniqueEventList, uniqueTimeZone);

    mockView = new MockView(log);
  }

  /**
   * Removes any generated files after each test.
   */
  @After
  public void tearDown() {
    String[] filePaths = {
        "abc.csv",
        "datafile.csv",
        "datafile.ics",
        "cal"
    };

    for (String filepath : filePaths) {
      File calendarFile = new File(Path.of("res", filepath).toUri());

      if (calendarFile.exists()) {
        assertTrue(calendarFile.delete());
      }
    }
  }

  @Test
  public void testInvalidCommands() {
    StringReader[] invalidInputs = {
        new StringReader("create series <subject> on 2026-05-12"),
        new StringReader("create event from 2026-05-12T15:00 to 2026-05-12T18:30"),
        new StringReader("create event \"subject with many words on 2026-05-12"),
        new StringReader("create event <subject> on 2026-05-12 repeats MWF when scheduled"),
        new StringReader("export cal"),
        new StringReader("show status"),
        new StringReader("print events"),
        new StringReader("print events all"),
        new StringReader("edit event"),
        new StringReader("edit property of event on 2026-05-12")
    };

    String[] expected = {
        "Input: displayErrorMessage() Error: Improper command syntax -- expected 'event'\n",
        "Input: displayErrorMessage() Error: Improper command syntax -- expected 'from' or 'on' "
            + "after 'create event' with subject: 'from'\n",
        "Input: displayErrorMessage() Error: Improper command syntax -- command is incomplete\n",
        "Input: displayErrorMessage() Error: Improper command syntax after 'repeats' -- expected "
            + "'for' or 'until'\n",
        "Input: displayErrorMessage() Error: Improper command syntax -- command is incomplete\n",
        "Input: displayErrorMessage() Error: Improper command syntax -- command is incomplete\n",
        "Input: displayErrorMessage() Error: Improper command syntax -- command is incomplete\n",
        "Input: displayErrorMessage() Error: Improper command syntax -- expected 'from' or 'on' "
            + "after 'print events'\n",
        "Input: displayErrorMessage() Error: Improper command syntax -- command is incomplete\n",
        "Input: displayErrorMessage() Error: Improper command syntax -- expected one of ['event', "
            + "'events', 'series'] after 'edit'\n"
    };

    for (int i = 0; i < expected.length; i++) {
      controller = getController(invalidInputs[i]);
      controller.go();

      assertEquals(expected[i], log.toString());
      log.delete(0, log.length());
    }
  }

  @Test
  public void testInvalidDateTimeFormat() {
    StringReader[] invalidInputs = {
        new StringReader("create event <subject> on 2026"),
        new StringReader("create event <subject> from 2025-12-14 to May 9th"),
        new StringReader("show status on Tuesday"),
        new StringReader("print events on my birthday"),
        new StringReader("edit event start <subject> from tomorrow with 2026-05-12T05:00")
    };

    for (StringReader invalid : invalidInputs) {
      controller = getController(invalid);
      controller.go();

      String expected = "Input: displayErrorMessage() Error: Improper date/time format\n";
      assertEquals(expected, log.toString());
      log.delete(0, log.length());
    }
  }

  @Test
  public void testUnrecognizedCommands() {
    StringReader[] invalidInputs = {
        new StringReader("schedule event for next Thursday"),
        new StringReader("buy me a coffee"),
        new StringReader("get all events"),
    };

    for (StringReader invalid : invalidInputs) {
      controller = getController(invalid);
      controller.go();

      String expected = "Input: displayErrorMessage() Error: Unrecognized command entered\n";
      assertEquals(expected, log.toString());
      log.delete(0, log.length());
    }
  }

  @Test
  public void testCreateSingleAllDayEvent() {
    input = new StringReader("create event <subject> on 2026-05-12");
    controller = getController(input);
    controller.go();

    Event event = SimpleEvent.getSimpleEventBuilder()
        .subject("<subject>")
        .start(LocalDateTime.of(2026, 5, 12, 8, 0))
        .end(LocalDateTime.of(2026, 5, 12, 17, 0))
        .build();

    String expected = "Input: createEvent() " + event.toString() + "\n";
    assertEquals(expected, log.toString());
  }

  @Test
  public void testCreateSingleDateTimeEvent() {
    input = new StringReader("create event <subject> from 2026-05-12T15:00 to 2026-05-12T18:30");
    controller = getController(input);
    controller.go();

    Event event = SimpleEvent.getSimpleEventBuilder()
        .subject("<subject>")
        .start(LocalDateTime.of(2026, 5, 12, 15, 0))
        .end(LocalDateTime.of(2026, 5, 12, 18, 30))
        .build();

    String expected = "Input: createEvent() " + event.toString() + "\n";
    assertEquals(expected, log.toString());
  }

  @Test
  public void testCreateSeriesAllDayUntil() {
    input = new StringReader("create event <subject> on 2026-05-12 repeats MWF until 2026-07-12");
    controller = getController(input);
    controller.go();

    Event event = SimpleEvent.getSimpleEventBuilder()
        .subject("<subject>")
        .start(LocalDateTime.of(2026, 5, 12, 8, 0))
        .end(LocalDateTime.of(2026, 5, 12, 17, 0))
        .build();

    String expected = "Input: createSeries() " + event.toString() + ", MWF" + ", 2026-07-12" + "\n";
    assertEquals(expected, log.toString());
  }

  @Test
  public void testCreateSeriesAllDayNumEvents() {
    input = new StringReader("create event <subject> on 2026-05-12 repeats MWF for 6 times");
    controller = getController(input);
    controller.go();

    Event event = SimpleEvent.getSimpleEventBuilder()
        .subject("<subject>")
        .start(LocalDateTime.of(2026, 5, 12, 8, 0))
        .end(LocalDateTime.of(2026, 5, 12, 17, 0))
        .build();

    String expected = "Input: createSeries() " + event.toString() + ", MWF" + ", 6" + "\n";
    assertEquals(expected, log.toString());
  }

  @Test
  public void testCreateSeriesDateTimeUntil() {
    input = new StringReader(
        "create event <subject> from 2026-05-12T15:00 to 2026-05-12T18:30"
            + " repeats MWF until 2026-07-12"
    );
    controller = getController(input);
    controller.go();

    Event event = SimpleEvent.getSimpleEventBuilder()
        .subject("<subject>")
        .start(LocalDateTime.of(2026, 5, 12, 15, 0))
        .end(LocalDateTime.of(2026, 5, 12, 18, 30))
        .build();

    String expected = "Input: createSeries() " + event.toString() + ", MWF" + ", 2026-07-12" + "\n";
    assertEquals(expected, log.toString());
  }


  @Test
  public void testCreateSeriesDateTimeNumEvents() {
    input = new StringReader(
        "create event <subject> from 2026-05-12T15:00 to 2026-05-12T18:30"
            + " repeats MWF for 6 times"
    );
    controller = getController(input);
    controller.go();

    Event event = SimpleEvent.getSimpleEventBuilder()
        .subject("<subject>")
        .start(LocalDateTime.of(2026, 5, 12, 15, 0))
        .end(LocalDateTime.of(2026, 5, 12, 18, 30))
        .build();

    String expected = "Input: createSeries() " + event.toString() + ", MWF" + ", 6" + "\n";
    assertEquals(expected, log.toString());
  }

  @Test
  public void testCreateMultipleEvents() {
    input = new StringReader(
        "create event <subject> from 2026-05-12T15:00 to 2026-05-12T18:30\n"
            + "create event <subject> from 2026-05-13T15:00 to 2026-05-13T18:30"
    );
    controller = getController(input);
    controller.go();

    Event event1 = SimpleEvent.getSimpleEventBuilder()
        .subject("<subject>")
        .start(LocalDateTime.of(2026, 5, 12, 15, 0))
        .end(LocalDateTime.of(2026, 5, 12, 18, 30))
        .build();
    Event event2 = SimpleEvent.getSimpleEventBuilder()
        .subject("<subject>")
        .start(LocalDateTime.of(2026, 5, 13, 15, 0))
        .end(LocalDateTime.of(2026, 5, 13, 18, 30))
        .build();

    String expected = "Input: createEvent() " + event1.toString() + "\n"
        + "Input: createEvent() " + event2.toString() + "\n";
    assertEquals(expected, log.toString());
  }

  @Test
  public void testCreateEventMultipleWordSubject() {
    input = new StringReader(
        "create event \"subject with many words\" from 2026-05-12T15:00 to 2026-05-12T18:30"
    );
    controller = getController(input);
    controller.go();

    Event event = SimpleEvent.getSimpleEventBuilder()
        .subject("subject with many words")
        .start(LocalDateTime.of(2026, 5, 12, 15, 0))
        .end(LocalDateTime.of(2026, 5, 12, 18, 30))
        .build();

    String expected = "Input: createEvent() " + event.toString() + "\n";
    assertEquals(expected, log.toString());
  }

  @Test
  public void testEditEventMultipleWordSubject() {
    input = new StringReader(
        "edit event start \"subject with many words\" from 2026-05-12T08:00 to 2026-05-12T17:00"
            + " with 2026-05-12T10:00"
    );
    controller = getController(input);
    controller.go();

    Event event = SimpleEvent.getSimpleEventBuilder()
        .subject("subject with many words")
        .start(LocalDateTime.of(2026, 5, 12, 8, 0))
        .end(LocalDateTime.of(2026, 5, 12, 17, 0))
        .build();

    String expected = "Input: editEvent() " + EventProperty.START + ", " + event.toString()
        + ", 2026-05-12T10:00\n";
    assertEquals(expected, log.toString());
  }

  @Test
  public void testEditSingleEvent() {
    input = new StringReader(
        "edit event start <subject> from 2026-05-12T08:00 to 2026-05-12T17:00"
            + " with 2026-05-12T10:00"
    );
    controller = getController(input);
    controller.go();

    Event event = SimpleEvent.getSimpleEventBuilder()
        .subject("<subject>")
        .start(LocalDateTime.of(2026, 5, 12, 8, 0))
        .end(LocalDateTime.of(2026, 5, 12, 17, 0))
        .build();

    String expected = "Input: editEvent() " + EventProperty.START + ", " + event.toString()
        + ", 2026-05-12T10:00\n";
    assertEquals(expected, log.toString());
  }

  @Test
  public void testEditEventAndSubsequent() {
    input = new StringReader(
        "edit events end <subject> from 2026-05-12T08:00 with 2026-05-12T10:00"
    );
    controller = getController(input);
    controller.go();

    Event event = SimpleEvent.getSimpleEventBuilder()
        .subject("<subject>")
        .start(LocalDateTime.of(2026, 5, 12, 8, 0))
        .end(LocalDateTime.of(2026, 5, 12, 8, 0))
        .build();

    String expected = "Input: editEvents() " + EventProperty.END + ", " + event.toString()
        + ", 2026-05-12T10:00\n";
    assertEquals(expected, log.toString());
  }

  @Test
  public void testEditWholeSeries() {
    input = new StringReader(
        "edit series description <subject> from 2026-05-12T08:00 with <new-description>"
    );
    controller = getController(input);
    controller.go();

    Event event = SimpleEvent.getSimpleEventBuilder()
        .subject("<subject>")
        .start(LocalDateTime.of(2026, 5, 12, 8, 0))
        .end(LocalDateTime.of(2026, 5, 12, 8, 0))
        .build();

    String expected = "Input: editSeries() " + EventProperty.DESCRIPTION + ", " + event.toString()
        + ", <new-description>\n";
    assertEquals(expected, log.toString());
  }

  @Test
  public void testPrintEventsOnDate() {
    input = new StringReader("print events on 2026-05-12");
    controller = getController(input);
    controller.go();

    String expected = "Input: getEvents() 2026-05-12\n"
        + "Input: displayEventOnDay() " + uniqueEventList.get(0).toString() + "\n";
    assertEquals(expected, log.toString());
  }

  @Test
  public void testPrintEventsInInterval() {
    input = new StringReader("print events from 2026-05-12T08:00 to 2026-07-12T17:00");
    controller = getController(input);
    controller.go();

    String expected = "Input: getEvents() 2026-05-12T08:00, 2026-07-12T17:00\n"
        + "Input: displayEventInInterval() " + uniqueEventList.get(0).toString() + "\n";
    assertEquals(expected, log.toString());
  }

  @Test
  public void testExportCalendar() {
    input = new StringReader("export cal datafile.csv");
    controller = getController(input);
    controller.go();

    String expected = "Input: export() datafile.csv\n"
        + "Input: displayFilePath() " + Path.of("res", "datafile.csv") + "\n";
    assertEquals(expected, log.toString());
  }

  @Test
  public void testShowStatus() {
    input = new StringReader("show status on 2026-05-12T09:00");
    controller = getController(input);
    controller.go();

    String expected = "Input: getStatus() 2026-05-12T09:00\n"
        + "Input: displayStatus() 2026-05-12T09:00, " + uniqueString + "\n";
    assertEquals(expected, log.toString());
  }

  @Test
  public void testCreateAndExit() {
    input = new StringReader(
        "create event <subject> from 2026-05-12T15:00 to 2026-05-12T18:30"
            + " repeats MWF for 6 times\nexit"
    );
    controller = getController(input);
    controller.go();

    Event event = SimpleEvent.getSimpleEventBuilder()
        .subject("<subject>")
        .start(LocalDateTime.of(2026, 5, 12, 15, 0))
        .end(LocalDateTime.of(2026, 5, 12, 18, 30))
        .build();

    String expected = "Input: createSeries() " + event.toString() + ", MWF" + ", 6" + "\n";
    assertEquals(expected, log.toString());
  }

  @Test
  public void testInvalidDateRangeThrowsException() {
    StringReader[] invalidInputs = {
        new StringReader("create event <subject> from 2026-05-12T15:00 to 2026-05-12T12:00"),
        new StringReader("print events from 2026-05-12T15:00 to 2026-05-03T22:00")
    };

    for (StringReader invalid : invalidInputs) {
      controller = getController(invalid);
      controller.go();

      String expected = "Input: displayErrorMessage() Error: "
          + "End date/time cannot be before start date/time\n";
      assertEquals(expected, log.toString());
      log.delete(0, log.length());
    }
  }

  @Test
  public void testInvalidExportFileName() {
    input = new StringReader(
        "export cal https://example<>" + (char) 0 + ".csv"
    );
    controller = getController(input);
    controller.go();

    String expected = "Input: export() https://example<>" + (char) 0 + ".csv\n"
        + "Input: displayErrorMessage() Error: File name is invalid\n";
    assertEquals(expected, log.toString());
  }

  @Test
  public void testExportFileIoError() {
    Path readOnly = Path.of("res", "datafile.csv");
    File file = new File(readOnly.toString());
    try {
      assertTrue(file.createNewFile());
    } catch (IOException e) {
      fail(e.getMessage());
    }

    assertTrue(file.setReadOnly());

    StringReader input = new StringReader(
        "export cal datafile.csv"
    );
    controller = getController(input);
    controller.go();

    String expected = "Input: export() datafile.csv\n"
        + "Input: displayErrorMessage() Error: I/O error while writing to file\n";
    assertEquals(expected, log.toString());
  }

  @Test
  public void testInvalidPropertyName() {
    StringReader input = new StringReader(
        "edit event details <subject> from 2026-05-12T12:00 with \"new details\""
    );
    controller = getController(input);
    controller.go();

    String expected = "Input: displayErrorMessage() Error: Invalid event property\n";
    assertEquals(expected, log.toString());
  }

  private void createResDirectory() {
    Path directory = Path.of("res");
    if (!Files.exists(directory)) {
      try {
        Files.createDirectories(directory);
      } catch (IOException e) {
        fail(e.getMessage());
      }
    }
  }
}
