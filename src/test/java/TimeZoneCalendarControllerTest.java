import static org.junit.Assert.assertEquals;

import calendar.controller.CalendarController;
import calendar.controller.TimeZoneCalendarController;
import calendar.model.CalendarModel;
import calendar.view.TimeZoneCalendarView;
import java.io.StringReader;
import java.nio.file.Path;
import mock.MockCalendarModel;
import mock.MockTimeZoneView;
import org.junit.Test;

/**
 * This class extends {@link ControllerTest} and represents the tests for the
 * {@link TimeZoneCalendarController} class.
 */
public class TimeZoneCalendarControllerTest extends ControllerTest {
  @Override
  protected CalendarController getController(Readable in) {
    CalendarModel model = new MockCalendarModel(
        modelLog,
        uniqueInt,
        uniqueCalendar
    );
    TimeZoneCalendarView view = new MockTimeZoneView(log);

    return new TimeZoneCalendarController(in, model, view);
  }

  @Test
  public void testExportIcal() {
    input = new StringReader("export cal datafile.ical");
    controller = getController(input);
    controller.go();

    String expectedModel = "Input: getActiveCalendar()\n";
    String expected = "Input: export() datafile.ical\n"
        + "Input: getTimeZone()\n"
        + "Input: displayFilePath() " + Path.of("res", "datafile.ics") + "\n";
    assertEquals(expectedModel, modelLog.toString());
    assertEquals(expected, log.toString());
  }

  @Test
  public void testCreateCalendar() {
    input = new StringReader(
        "create calendar --name testCalendar --timezone Australia/Sydney\n"
    );
    controller = getController(input);
    controller.go();

    String expectedModel = "Input: addCalendar() testCalendar, Australia/Sydney\n";
    assertEquals(expectedModel, modelLog.toString());
  }

  @Test
  public void testEditCalendarName() {
    input = new StringReader(
        "edit calendar --name testCalendar --property name newTestName\n"
    );
    controller = getController(input);
    controller.go();

    String expectedModel = "Input: renameCalendar() testCalendar, newTestName\n";
    assertEquals(expectedModel, modelLog.toString());
  }

  @Test
  public void testEditCalendarTimezone() {
    input = new StringReader(
        "edit calendar --name testCalendar --property timezone America/New_York\n"
    );
    controller = getController(input);
    controller.go();

    String expectedModel = "Input: changeTimeZone() testCalendar, America/New_York\n";
    assertEquals(expectedModel, modelLog.toString());
  }

  @Test
  public void testCreateCalendarInvalidTimeZone() {
    input = new StringReader(
        "create calendar --name testCalendar --timezone EST\n"
    );
    controller = getController(input);
    controller.go();

    String expectedModel = "Input: displayErrorMessage() Error: Improper command syntax -- "
        + "Invalid time zone format\n";
    assertEquals(expectedModel, log.toString());
  }

  @Test
  public void testEditCalendarInvalidTimeZone() {
    input = new StringReader(
        "edit calendar --name testCalendar --property timezone New_York\n"
    );
    controller = getController(input);
    controller.go();

    String expectedModel = "Input: displayErrorMessage() Error: Improper command syntax -- "
        + "Invalid time zone format\n";
    assertEquals(expectedModel, log.toString());
  }

  @Test
  public void testCalendarMultiWordName() {
    input = new StringReader(
        "create calendar --name \"Test Calendar\" --timezone Australia/Sydney\n"
    );
    controller = getController(input);
    controller.go();

    String expectedModel = "Input: addCalendar() Test Calendar, Australia/Sydney\n";
    assertEquals(expectedModel, modelLog.toString());
  }

  @Test
  public void testUseCalendar() {
    input = new StringReader(
        "use calendar --name testCalendar\n"
    );
    controller = getController(input);
    controller.go();

    String expectedModel = "Input: setActive() testCalendar\n";
    assertEquals(expectedModel, modelLog.toString());
  }

  @Test
  public void testCopyEvent() {
    input = new StringReader(
        "copy event <subject> on 2026-01-01T12:00 --target testCalendar to 2026-01-03T08:00\n"
    );
    controller = getController(input);
    controller.go();

    String expectedModel = "Input: copyEvent() <subject>, 2026-01-01T12:00, testCalendar, "
        + "2026-01-03T08:00\n";
    assertEquals(expectedModel, modelLog.toString());
  }

  @Test
  public void testCopyEventInvalidDateTime() {
    input = new StringReader(
        "copy event <subject> on 2027 --target testCalendar to 2026-01-03T08:00\n"
    );
    controller = getController(input);
    controller.go();

    String expectedModel = "Input: displayErrorMessage() Error: Improper date/time format\n";
    assertEquals(expectedModel, log.toString());
  }

  @Test
  public void testCopyEventsOnDay() {
    input = new StringReader(
        "copy events on 2026-01-01 --target testCalendar to 2026-03-05\n"
    );
    controller = getController(input);
    controller.go();

    String expectedModel = "Input: copyEventsOn() 2026-01-01, testCalendar, 2026-03-05\n";
    assertEquals(expectedModel, modelLog.toString());
  }

  @Test
  public void testCopyEventsOnDayInvalidDate() {
    input = new StringReader(
        "copy events on 2026-01-01 --target testCalendar to tomorrow\n"
    );
    controller = getController(input);
    controller.go();

    String expectedModel = "Input: displayErrorMessage() Error: Improper date/time format\n";
    assertEquals(expectedModel, log.toString());
  }

  @Test
  public void testCopyEventsInterval() {
    input = new StringReader(
        "copy events between 2026-01-01 and 2026-02-01 --target testCalendar to 2026-03-05\n"
    );
    controller = getController(input);
    controller.go();

    String expectedModel = "Input: copyEventsBetween() 2026-01-01, 2026-02-01, testCalendar, "
        + "2026-03-05\n";
    assertEquals(expectedModel, modelLog.toString());
  }

  @Test
  public void testCopyEventsIntervalInvalidDate() {
    input = new StringReader(
        "copy events between 2026-01-01 and 2027 --target testCalendar to 2026-03-05\n"
    );
    controller = getController(input);
    controller.go();

    String expectedModel = "Input: displayErrorMessage() Error: Improper date/time format\n";
    assertEquals(expectedModel, log.toString());
  }

  @Test
  public void testInvalidTimezoneCommands() {
    StringReader[] invalidInputs = {
        new StringReader("copy events from 2026-01-01 --target testCalendar to 2026-01-01\n"),
        new StringReader("create calendar name testCalendar --timezone Australia/Sydney\n"),
        new StringReader("create calendar --name testCalendar timezone Australia/Sydney\n"),
        new StringReader("create calendar --name testCalendar --timezone New_York\n"),
        new StringReader("create calendar --name testCalendar --timezone England/London\n"),
        new StringReader("edit --name testCalendar --property name newTestName\n"),
        new StringReader("edit calendar --name testCalendar property name newTestName\n"),
        new StringReader("copy events on 2026-01-01 target testCalendar to 2026-03-05\n"),
        new StringReader("copy events between 2026-01-01 to 2026-02-01 --target testCalendar "
            + "to 2026-03-05\n"),
        new StringReader("use --name testCalendar\n"),
        new StringReader("use calendar --name\n"),
        new StringReader("export cal calendar.txt\n"),
        new StringReader("edit calendar --name testCalendar --property start 2026-01-01"),
        new StringReader("copy events on 2026-01-01 --target testCalendar to\n"),
        new StringReader("copy reminders on 2026-01-01 --target testCalendar to 2026-01-02\n")
    };

    String[] expected = {
        "Input: displayErrorMessage() Error: Improper command syntax -- expected one of "
            + "['on', 'between'] after 'copy events'\n",
        "Input: displayErrorMessage() Error: Improper command syntax -- expected '--name'\n",
        "Input: displayErrorMessage() Error: Improper command syntax -- expected '--timezone'\n",
        "Input: displayErrorMessage() Error: Improper command syntax -- Invalid time zone format\n",
        "Input: displayErrorMessage() Error: Improper command syntax -- Invalid time zone format\n",
        "Input: displayErrorMessage() Error: Improper command syntax -- expected one of "
            + "['calendar', 'event', 'events', 'series'] after 'edit'\n",
        "Input: displayErrorMessage() Error: Improper command syntax -- expected '--property'\n",
        "Input: displayErrorMessage() Error: Improper command syntax -- expected '--target'\n",
        "Input: displayErrorMessage() Error: Improper command syntax -- expected 'and'\n",
        "Input: displayErrorMessage() Error: Improper command syntax -- expected 'calendar'\n",
        "Input: displayErrorMessage() Error: Improper command syntax -- command is incomplete\n",
        "Input: export() calendar.txt\n"
            + "Input: displayErrorMessage() Error: Cannot export to file of type 'txt'\n",
        "Input: displayErrorMessage() Error: Improper command syntax -- expected one of "
            + "['name', 'timezone'] after '--property'\n",
        "Input: displayErrorMessage() Error: Improper command syntax -- command is incomplete\n",
        "Input: displayErrorMessage() Error: Improper command syntax -- expected one of "
            + "['event', 'events'] after 'copy'\n"
    };

    for (int i = 0; i < expected.length; i++) {
      controller = getController(invalidInputs[i]);
      controller.go();

      assertEquals(expected[i], log.toString());
      log.delete(0, log.length());
    }
  }

  @Override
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
        "Input: displayErrorMessage() Error: Improper command syntax -- expected one of "
            + "['calendar', 'event'] after 'create'\n",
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
        "Input: displayErrorMessage() Error: Improper command syntax -- expected one of "
            + "['calendar', 'event', 'events', 'series'] after 'edit'\n"
    };

    for (int i = 0; i < expected.length; i++) {
      controller = getController(invalidInputs[i]);
      controller.go();

      assertEquals(expected[i], log.toString());
      log.delete(0, log.length());
    }
  }
}
