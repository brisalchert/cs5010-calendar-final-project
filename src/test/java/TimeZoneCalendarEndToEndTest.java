import static org.junit.Assert.assertEquals;
import static org.junit.Assert.fail;

import calendar.model.AbstractEventBuilder;
import calendar.model.Event;
import calendar.model.SimpleEvent;
import calendar.model.TimeZoneCalendarModel;
import java.io.ByteArrayInputStream;
import java.io.FileReader;
import java.io.IOException;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Scanner;
import java.util.TimeZone;
import org.junit.Test;

/**
 * This class extends {@link CalendarEndToEndTest} and represents the tests for a calendar
 * application using a {@link TimeZoneCalendarModel} as its model.
 */
public class TimeZoneCalendarEndToEndTest extends CalendarEndToEndTest {
  @Override
  protected void runMain(String[] args) {
    TimeZoneCalendarRunner.main(args);
  }

  @Override
  public void setUp() {
    super.setUp();

    input += "create calendar --name testCalendar --timezone America/New_York\n"
        + "use calendar --name testCalendar\n";
  }

  @Test
  public void testExportIcal() {
    input += "create event \"Study Session\" from 2026-03-16T12:00 to "
        + "2026-03-16T18:00 repeats MTWRF for 5 times\n"
        + "create event Seminar on 2026-01-04\n"
        + "create event Meeting from 2026-01-04T08:00 to 2026-01-04T10:00\n"
        + "edit event description Seminar from 2026-01-04T08:00 to 2026-01-04T17:00 "
        + "with \"new description\"\n"
        + "edit event location Seminar from 2026-01-04T08:00 to 2026-01-04T17:00 "
        + "with \"new location\"\n"
        + "edit event status Seminar from 2026-01-04T08:00 to 2026-01-04T17:00 "
        + "with \"private\"\n"
        + "export cal google-calendar.ical\n"
        + "exit\n";
    ByteArrayInputStream in = new ByteArrayInputStream(input.getBytes());
    System.setIn(in);
    runMain(new String[] {"--mode", "interactive"});

    int fileNameIndex = out.toString().indexOf(Path.of("res").toString());
    String output = out.toString().substring(0, 21) + out.toString().substring(fileNameIndex);

    Path resultPath = Path.of("res", "google-calendar.ics");
    String expected = "Calendar exported to " + resultPath
        + lineSeparator + lineSeparator;
    assertEquals("", expected, output);

    List<String> lines = getResultLines(resultPath);
    List<String> expectedLines = getExportIcalExpectedResult();
    assertEquals(expectedLines, lines);
  }

  @Test
  public void testCreateCalendarInvalidName() {
    input += "create calendar --name testCalendar --timezone America/New_York\n";
    ByteArrayInputStream in = new ByteArrayInputStream(input.getBytes());
    System.setIn(in);
    runMain(new String[] {});

    String expected = "Error: Calendar with name 'testCalendar' already exists"
        + lineSeparator + lineSeparator;
    assertEquals(expected, out.toString());
  }

  @Test
  public void testUseCalendarInvalidName() {
    input += "use calendar --name diffCalendar\n";
    ByteArrayInputStream in = new ByteArrayInputStream(input.getBytes());
    System.setIn(in);
    runMain(new String[] {});

    String expected = "Error: Calendar with name 'diffCalendar' does not exist"
        + lineSeparator + lineSeparator;
    assertEquals(expected, out.toString());
  }

  @Test
  public void testCopyEventInvalidCalendarName() {
    input += "create event Seminar on 2026-01-04\n"
        + "copy event Seminar on 2026-01-04T08:00 --target diffCalendar to 2026-01-04T08:00";
    ByteArrayInputStream in = new ByteArrayInputStream(input.getBytes());
    System.setIn(in);
    runMain(new String[] {});

    String expected = "Error: Calendar with name 'diffCalendar' does not exist"
        + lineSeparator + lineSeparator;
    assertEquals(expected, out.toString());
  }

  @Test
  public void testCopyEventInvalidSubject() {
    input += "create calendar --name diffCalendar --timezone America/New_York\n"
        + "create event Seminar on 2026-01-04\n"
        + "copy event Meeting on 2026-01-04T08:00 --target diffCalendar to 2026-01-04T08:00";
    ByteArrayInputStream in = new ByteArrayInputStream(input.getBytes());
    System.setIn(in);
    runMain(new String[] {});

    String expected = "Error: Event with subject 'Meeting' does not exist"
        + lineSeparator + lineSeparator;
    assertEquals(expected, out.toString());
  }

  @Test
  public void testCopyEventsOnDayInvalidCalendarName() {
    input += "create event Seminar on 2026-01-04\n"
        + "copy events on 2026-01-04 --target diffCalendar to 2026-01-04";
    ByteArrayInputStream in = new ByteArrayInputStream(input.getBytes());
    System.setIn(in);
    runMain(new String[] {});

    String expected = "Error: Calendar with name 'diffCalendar' does not exist"
        + lineSeparator + lineSeparator;
    assertEquals(expected, out.toString());
  }

  @Test
  public void testCopyEventsInIntervalInvalidCalendarName() {
    input += "create event Seminar on 2026-01-04\n"
        + "copy events between 2026-01-04 and 2026-01-05 --target diffCalendar to 2026-01-04";
    ByteArrayInputStream in = new ByteArrayInputStream(input.getBytes());
    System.setIn(in);
    runMain(new String[] {});

    String expected = "Error: Calendar with name 'diffCalendar' does not exist"
        + lineSeparator + lineSeparator;
    assertEquals(expected, out.toString());
  }

  @Test
  public void testRunCalendarCommandsNoActiveCalendar() {
    input = "create event Seminar on 2026-01-04\n"
        + "edit event description Seminar from 2026-01-04T08:00 to 2026-01-04T17:00 to N/A\n";
    ByteArrayInputStream in = new ByteArrayInputStream(input.getBytes());
    System.setIn(in);
    runMain(new String[] {});

    String expected = "Error: No active calendar set" + lineSeparator + lineSeparator
        + "Error: No active calendar set" + lineSeparator + lineSeparator;
    assertEquals(expected, out.toString());
  }

  @Test
  public void testPopulateCalendars() {
    input += "create event \"Study Session\" from 2026-03-17T18:00 to "
        + "2026-03-17T19:30 repeats MTWRF for 6 times\n"
        + "create calendar --name secondCal --timezone America/Los_Angeles\n"
        + "use calendar --name secondCal\n"
        + "create event Meeting on 2026-03-24\n"
        + "create event Seminar from 2026-03-25T10:00 to 2026-03-25T12:00\n"
        + "use calendar --name testCalendar\n"
        + "print events from 2026-03-17T00:00 to 2026-03-25T23:59\n"
        + "use calendar --name secondCal\n"
        + "print events from 2026-03-17T00:00 to 2026-03-25T23:59\n"
        + "exit\n";
    ByteArrayInputStream in = new ByteArrayInputStream(input.getBytes());
    System.setIn(in);
    runMain(new String[] {});

    String expected = "- \"Study Session\" starting on 2026-03-17 at 18:00, "
        + "ending on 2026-03-17 at 19:30" + lineSeparator
        + "- \"Study Session\" starting on 2026-03-18 at 18:00, "
        + "ending on 2026-03-18 at 19:30" + lineSeparator
        + "- \"Study Session\" starting on 2026-03-19 at 18:00, "
        + "ending on 2026-03-19 at 19:30" + lineSeparator
        + "- \"Study Session\" starting on 2026-03-20 at 18:00, "
        + "ending on 2026-03-20 at 19:30" + lineSeparator
        + "- \"Study Session\" starting on 2026-03-23 at 18:00, "
        + "ending on 2026-03-23 at 19:30" + lineSeparator
        + "- \"Study Session\" starting on 2026-03-24 at 18:00, "
        + "ending on 2026-03-24 at 19:30" + lineSeparator
        + "- \"Meeting\" starting on 2026-03-24 at 08:00, "
        + "ending on 2026-03-24 at 17:00" + lineSeparator
        + "- \"Seminar\" starting on 2026-03-25 at 10:00, "
        + "ending on 2026-03-25 at 12:00" + lineSeparator;
    assertEquals(expected, out.toString());
  }

  @Test
  public void testRenameCalendars() {
    input += "create calendar --name secondCal --timezone America/Los_Angeles\n"
        + "create calendar --name thirdCal --timezone Europe/London\n"
        + "edit calendar --name testCalendar --property name firstCal\n"
        + "edit calendar --name secondCal --property name anotherCal\n"
        + "edit calendar --name thirdCal --property name yetAnotherCal\n"
        + "use calendar --name testCalendar\n"
        + "use calendar --name secondCal\n"
        + "use calendar --name thirdCal\n"
        + "use calendar --name firstCal\n"
        + "use calendar --name anotherCal\n"
        + "use calendar --name yetAnotherCal\n"
        + "exit\n";
    ByteArrayInputStream in = new ByteArrayInputStream(input.getBytes());
    System.setIn(in);
    runMain(new String[] {});

    String expected = "Error: Calendar with name 'testCalendar' does not exist"
        + lineSeparator + lineSeparator
        + "Error: Calendar with name 'secondCal' does not exist"
        + lineSeparator + lineSeparator
        + "Error: Calendar with name 'thirdCal' does not exist"
        + lineSeparator + lineSeparator;
    assertEquals(expected, out.toString());
  }

  @Test
  public void testCopyEvents() {
    input += "create event \"Study Session\" from 2026-03-17T18:00 to "
        + "2026-03-17T19:30 repeats MTWRF for 6 times\n"
        + "create calendar --name secondCal --timezone America/Los_Angeles\n"
        + "use calendar --name secondCal\n"
        + "create event Meeting on 2026-03-24\n"
        + "create event Seminar from 2026-03-25T10:00 to 2026-03-25T12:00\n"
        + "copy event Meeting on 2026-03-24T08:00 --target testCalendar to 2026-03-23T08:00\n"
        + "copy events on 2026-03-25 --target testCalendar to 2026-03-26\n"
        + "use calendar --name testCalendar\n"
        + "print events from 2026-03-17T00:00 to 2026-03-26T23:59\n"
        + "exit\n";
    ByteArrayInputStream in = new ByteArrayInputStream(input.getBytes());
    System.setIn(in);
    runMain(new String[] {});

    String expected = "- \"Study Session\" starting on 2026-03-17 at 18:00, "
        + "ending on 2026-03-17 at 19:30" + lineSeparator
        + "- \"Study Session\" starting on 2026-03-18 at 18:00, "
        + "ending on 2026-03-18 at 19:30" + lineSeparator
        + "- \"Study Session\" starting on 2026-03-19 at 18:00, "
        + "ending on 2026-03-19 at 19:30" + lineSeparator
        + "- \"Study Session\" starting on 2026-03-20 at 18:00, "
        + "ending on 2026-03-20 at 19:30" + lineSeparator
        + "- \"Meeting\" starting on 2026-03-23 at 08:00, "
        + "ending on 2026-03-23 at 17:00" + lineSeparator
        + "- \"Study Session\" starting on 2026-03-23 at 18:00, "
        + "ending on 2026-03-23 at 19:30" + lineSeparator
        + "- \"Study Session\" starting on 2026-03-24 at 18:00, "
        + "ending on 2026-03-24 at 19:30" + lineSeparator
        + "- \"Seminar\" starting on 2026-03-26 at 13:00, "
        + "ending on 2026-03-26 at 15:00" + lineSeparator;
    assertEquals(expected, out.toString());
  }

  private List<String> getExportIcalExpectedResult() {
    List<String> expectedLines = new ArrayList<>();
    expectedLines.add("BEGIN:VCALENDAR");
    expectedLines.add("VERSION:2.0");
    expectedLines.add("PRODID:-//Northeastern//CalendarApp 1.0//EN");

    List<Event> events = getExportIcalEvents();
    for (Event event : events) {
      addEventToIcalResult(event, expectedLines, TimeZone.getTimeZone("America/New_York"));
    }

    expectedLines.add("END:VCALENDAR");

    return expectedLines;
  }

  private void addEventToIcalResult(Event event, List<String> expectedLines, TimeZone timeZone) {
    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMdd'T'HHmmss");
    expectedLines.add("BEGIN:VEVENT");
    expectedLines.add("SUMMARY:" + event.getSubject());
    expectedLines.add("DTSTART;TZID=" + timeZone.getID() + ":"
        + event.getStartDateTime().format(formatter));
    expectedLines.add("DTEND;TZID=" + timeZone.getID() + ":"
        + event.getEndDateTime().format(formatter));
    if (!event.getDescription().isEmpty()) {
      expectedLines.add("DESCRIPTION:" + event.getDescription());
    }
    if (!event.getLocation().isEmpty()) {
      expectedLines.add("LOCATION:" + event.getLocation());
    }
    if (!event.getStatus().isEmpty()) {
      expectedLines.add("CATEGORIES:" + event.getStatus());
    }
    expectedLines.add("END:VEVENT");
  }

  private List<Event> getExportIcalEvents() {
    List<Event> events = new ArrayList<>();
    AbstractEventBuilder eventBuilder = SimpleEvent.getSimpleEventBuilder()
        .subject("Study Session");

    for (int i = 0; i < 5; i++) {
      LocalDateTime start = LocalDateTime.parse("2026-03-16T12:00");
      LocalDateTime end = LocalDateTime.parse("2026-03-16T18:00");
      eventBuilder.start(start.plusDays(i));
      eventBuilder.end(end.plusDays(i));
      events.add(eventBuilder.build());
    }

    events.add(
        SimpleEvent.getSimpleEventBuilder()
            .subject("Seminar")
            .start(LocalDateTime.parse("2026-01-04T08:00"))
            .end(LocalDateTime.parse("2026-01-04T17:00"))
            .description("new description")
            .location("new location")
            .status("private")
            .build()
    );

    events.add(
        SimpleEvent.getSimpleEventBuilder()
            .subject("Meeting")
            .start(LocalDateTime.parse("2026-01-04T08:00"))
            .end(LocalDateTime.parse("2026-01-04T10:00"))
            .build()
    );

    events.sort(Comparator.comparing(Event::getStartDateTime).thenComparing(Event::getSubject));

    return events;
  }

  private List<String> getResultLines(Path resultPath) {
    List<String> lines = new ArrayList<>();

    try (FileReader fileReader = new FileReader(resultPath.toString())) {
      Scanner scanner = new Scanner(fileReader);

      while (scanner.hasNextLine()) {
        String line = scanner.nextLine();
        lines.add(line);
      }
    } catch (IOException e) {
      fail(e.getMessage());
    }

    return lines;
  }
}
