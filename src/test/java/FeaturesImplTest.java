import static org.junit.Assert.assertEquals;

import calendar.controller.EditType;
import calendar.controller.EventDetails;
import calendar.controller.Features;
import calendar.controller.FeaturesImpl;
import calendar.model.AbstractEventBuilder;
import calendar.model.CalendarModel;
import calendar.model.Event;
import calendar.model.EventProperty;
import calendar.model.SimpleEvent;
import calendar.model.TimeZoneCalendar;
import calendar.model.TimeZoneCalendarModel;
import calendar.view.CalendarGraphicsView;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TimeZone;
import mock.MockCalendarModel;
import mock.MockGraphicsView;
import mock.MockTimeZoneCalendar;
import org.junit.Before;
import org.junit.Test;

/**
 * This class represents the tests for {@link FeaturesImpl}, ensuring that the proper methods
 * in the provided mock view and mock model are called when feature methods are used.
 */
public class FeaturesImplTest {
  private StringBuilder log;
  private List<Event> uniqueEventList;
  private CalendarModel model;
  private CalendarGraphicsView view;
  private Features features;

  /**
   * Sets up the mock model and mock view before each test.
   */
  @Before
  public void setUp() {
    log = new StringBuilder();
    int uniqueInt = 85891;
    String uniqueString = "dj1w@u3erh2184^2";

    Event event = SimpleEvent.getSimpleEventBuilder()
        .subject("<subject>")
        .start(LocalDateTime.of(2026, 5, 12, 15, 0))
        .end(LocalDateTime.of(2026, 5, 12, 18, 0))
        .description("Interesting Description!")
        .build();

    uniqueEventList = new ArrayList<>();
    uniqueEventList.add(event);

    TimeZone uniqueTimeZone = TimeZone.getTimeZone("UTC");

    TimeZoneCalendar uniqueCalendar = new MockTimeZoneCalendar(
        log, uniqueString, uniqueEventList, uniqueTimeZone
    );

    model = new MockCalendarModel(log, uniqueInt, uniqueCalendar);
    view = new MockGraphicsView(log);
    features = new FeaturesImpl(model, view);
  }

  @Test
  public void testCreateCalendar() {
    String name = "test create name";
    TimeZone timeZone = TimeZone.getTimeZone("America/Los_Angeles");
    features.createCalendar(name, timeZone);

    String expected = "Input: addCalendar() test create name, America/Los_Angeles\n"
        + "Input: addCalendar() test create name, America/Los_Angeles\n";
    assertEquals(expected, log.toString());
  }

  @Test
  public void testCreateCalendarInvalid() {
    model = new TimeZoneCalendarModel();
    features = new FeaturesImpl(model, view);

    String name = "test";
    TimeZone timeZone = TimeZone.getTimeZone("America/New_York");
    model.addCalendar(name, timeZone);

    features.createCalendar(name, timeZone);

    String expected = "Input: displayErrorMessage() "
        + "Calendar with name '" + name + "' already exists\n";
    assertEquals(expected, log.toString());
  }

  @Test
  public void testRenameCalendar() {
    String oldName = "oldName";
    String newName = "newName";
    features.renameCalendar(oldName, newName);

    String expected = "Input: renameCalendar() oldName, newName\n"
        + "Input: renameCalendar() oldName, newName\n";
    assertEquals(expected, log.toString());
  }

  @Test
  public void testRenameCalendarInvalid() {
    model = new TimeZoneCalendarModel();
    features = new FeaturesImpl(model, view);
    features.renameCalendar("oldName", "newName");

    String expected = "Input: displayErrorMessage() "
        + "Calendar with name 'oldName' does not exist\n";
    assertEquals(expected, log.toString());
  }

  @Test
  public void testChangeCalendarTimeZone() {
    String name = "testName";
    TimeZone timeZone = TimeZone.getTimeZone("Europe/London");
    features.changeCalendarTimeZone(name, timeZone);

    String expected = "Input: changeTimeZone() testName, Europe/London\n"
        + "Input: changeTimeZone() testName, Europe/London\n";
    assertEquals(expected, log.toString());
  }

  @Test
  public void testChangeCalendarTimeZoneInvalid() {
    model = new TimeZoneCalendarModel();
    features = new FeaturesImpl(model, view);
    features.changeCalendarTimeZone("null", TimeZone.getTimeZone("Europe/London"));

    String expected = "Input: displayErrorMessage() "
        + "Calendar with name 'null' does not exist\n";
    assertEquals(expected, log.toString());
  }

  @Test
  public void testSelectCalendar() {
    String name = "calendarName";
    features.selectCalendar(name);

    YearMonth yearMonth = YearMonth.now();
    LocalDateTime start = LocalDateTime.of(yearMonth.atDay(1), LocalTime.parse("00:00"));
    LocalDateTime end = LocalDateTime.of(yearMonth.atEndOfMonth(), LocalTime.parse("23:59"));
    String expected = "Input: setActive() calendarName\n"
        + "Input: getActiveCalendar()\n"
        + "Input: getEvents() " + start + ", " + end + "\n"
        + "Input: displayEventsCompact() " + uniqueEventList.get(0) + "\n";
    assertEquals(expected, log.toString());
  }

  @Test
  public void testSelectCalendarInvalid() {
    model = new TimeZoneCalendarModel();
    features = new FeaturesImpl(model, view);
    features.selectCalendar("calendarName");

    String expected = "Input: displayErrorMessage() "
        + "Calendar with name 'calendarName' does not exist\n";
    assertEquals(expected, log.toString());
  }

  @Test
  public void testCreateSingleEvent() {
    EventDetails details = EventDetails.getBuilder()
        .event(uniqueEventList.get(0))
        .calendarName("test name")
        .build();

    features.createEvent(details);

    LocalDate startDate = details.event.getStartDateTime().toLocalDate();
    YearMonth current = YearMonth.of(startDate.getYear(), startDate.getMonth());
    YearMonth now = YearMonth.now();
    LocalDateTime startEvent = LocalDateTime.of(current.atDay(1), LocalTime.parse("00:00"));
    LocalDateTime endEvent = LocalDateTime.of(current.atEndOfMonth(), LocalTime.parse("23:59"));
    LocalDateTime startNow = LocalDateTime.of(now.atDay(1), LocalTime.parse("00:00"));
    LocalDateTime endNow = LocalDateTime.of(now.atEndOfMonth(), LocalTime.parse("23:59"));
    String expected = "Input: setActive() test name\n"
        + "Input: getActiveCalendar()\n"
        + "Input: getEvents() " + startNow + ", " + endNow + "\n"
        + "Input: displayEventsCompact() " + uniqueEventList.get(0) + "\n"
        + "Input: getActiveCalendar()\n"
        + "Input: createEvent() " + uniqueEventList.get(0) + "\n"
        + "Input: getActiveCalendar()\n"
        + "Input: getEvents() " + startEvent + ", " + endEvent + "\n"
        + "Input: displayEventsCompact() " + uniqueEventList.get(0) + "\n";
    assertEquals(expected, log.toString());
  }

  @Test
  public void testCreateSeriesNumRepeats() {
    EventDetails details = EventDetails.getBuilder()
        .event(uniqueEventList.get(0))
        .calendarName("test name")
        .numRepeats(5)
        .weekdays("MWF")
        .build();

    features.createEvent(details);

    LocalDate startDate = details.event.getStartDateTime().toLocalDate();
    YearMonth current = YearMonth.of(startDate.getYear(), startDate.getMonth());
    YearMonth now = YearMonth.now();
    LocalDateTime startEvent = LocalDateTime.of(current.atDay(1), LocalTime.parse("00:00"));
    LocalDateTime endEvent = LocalDateTime.of(current.atEndOfMonth(), LocalTime.parse("23:59"));
    LocalDateTime startNow = LocalDateTime.of(now.atDay(1), LocalTime.parse("00:00"));
    LocalDateTime endNow = LocalDateTime.of(now.atEndOfMonth(), LocalTime.parse("23:59"));
    String expected = "Input: setActive() test name\n"
        + "Input: getActiveCalendar()\n"
        + "Input: getEvents() " + startNow + ", " + endNow + "\n"
        + "Input: displayEventsCompact() " + uniqueEventList.get(0) + "\n"
        + "Input: getActiveCalendar()\n"
        + "Input: createSeries() " + uniqueEventList.get(0) + ", "
        + details.weekdays + ", " + details.numRepeats + "\n"
        + "Input: getActiveCalendar()\n"
        + "Input: getEvents() " + startEvent + ", " + endEvent + "\n"
        + "Input: displayEventsCompact() " + uniqueEventList.get(0) + "\n";
    assertEquals(expected, log.toString());
  }

  @Test
  public void testCreateSeriesRepeatsUntil() {
    EventDetails details = EventDetails.getBuilder()
        .event(uniqueEventList.get(0))
        .calendarName("test name")
        .untilDate(LocalDate.now().plusDays(10))
        .weekdays("MWF")
        .build();

    features.createEvent(details);

    LocalDate startDate = details.event.getStartDateTime().toLocalDate();
    YearMonth current = YearMonth.of(startDate.getYear(), startDate.getMonth());
    YearMonth now = YearMonth.now();
    LocalDateTime startEvent = LocalDateTime.of(current.atDay(1), LocalTime.parse("00:00"));
    LocalDateTime endEvent = LocalDateTime.of(current.atEndOfMonth(), LocalTime.parse("23:59"));
    LocalDateTime startNow = LocalDateTime.of(now.atDay(1), LocalTime.parse("00:00"));
    LocalDateTime endNow = LocalDateTime.of(now.atEndOfMonth(), LocalTime.parse("23:59"));
    String expected = "Input: setActive() test name\n"
        + "Input: getActiveCalendar()\n"
        + "Input: getEvents() " + startNow + ", " + endNow + "\n"
        + "Input: displayEventsCompact() " + uniqueEventList.get(0) + "\n"
        + "Input: getActiveCalendar()\n"
        + "Input: createSeries() " + uniqueEventList.get(0) + ", "
        + details.weekdays + ", " + details.untilDate + "\n"
        + "Input: getActiveCalendar()\n"
        + "Input: getEvents() " + startEvent + ", " + endEvent + "\n"
        + "Input: displayEventsCompact() " + uniqueEventList.get(0) + "\n";
    assertEquals(expected, log.toString());
  }

  @Test
  public void testCreateEventInvalid() {
    model = new TimeZoneCalendarModel();
    features = new FeaturesImpl(model, view);

    model.addCalendar("Test", TimeZone.getTimeZone("America/Los_Angeles"));
    model.setActive("Test");
    model.getActiveCalendar().createEvent(uniqueEventList.get(0));

    EventDetails details = EventDetails.getBuilder()
        .event(uniqueEventList.get(0))
        .calendarName("Test")
        .untilDate(LocalDate.now().plusDays(10))
        .weekdays("MWF")
        .build();
    features.createEvent(details);

    String expected = "Input: displayEventsCompact() \n"
        + "Input: displayErrorMessage() "
        + "Cannot add duplicate event to calendar\n";
    assertEquals(expected, log.toString());
  }

  @Test
  public void testEditSingleEvent() {
    testEdit(EditType.THIS_EVENT);
  }

  @Test
  public void testEditThisAndSubsequentEvents() {
    testEdit(EditType.THIS_AND_SUBSEQUENT);
  }

  @Test
  public void testEditSeries() {
    testEdit(EditType.WHOLE_SERIES);
  }

  @Test
  public void testEditInvalid() {
    model = new TimeZoneCalendarModel();
    features = new FeaturesImpl(model, view);

    model.addCalendar("Test", TimeZone.getTimeZone("America/Los_Angeles"));
    model.setActive("Test");

    Event event = SimpleEvent.getSimpleEventBuilder()
        .subject("New Subject")
        .start(uniqueEventList.get(0).getStartDateTime())
        .end(uniqueEventList.get(0).getEndDateTime())
        .description(uniqueEventList.get(0).getDescription())
        .location(uniqueEventList.get(0).getLocation())
        .status(uniqueEventList.get(0).getStatus())
        .build();

    features.editEvent(uniqueEventList.get(0), event, EditType.THIS_EVENT);

    String expected = "Input: displayErrorMessage() "
        + "Event to edit does not exist\n";
    assertEquals(expected, log.toString());
  }

  @Test
  public void testDisplayMonth() {
    YearMonth yearMonth = YearMonth.now();
    features.displayMonth(yearMonth);

    LocalDateTime start = LocalDateTime.of(yearMonth.atDay(1), LocalTime.parse("00:00"));
    LocalDateTime end = LocalDateTime.of(yearMonth.atEndOfMonth(), LocalTime.parse("23:59"));
    String expected = "Input: getActiveCalendar()\n"
        + "Input: getEvents() " + start + ", " + end + "\n"
        + "Input: displayEventsCompact() " + uniqueEventList.get(0) + "\n";
    assertEquals(expected, log.toString());
  }

  @Test
  public void testDisplayMonthInvalid() {
    model = new TimeZoneCalendarModel();
    features = new FeaturesImpl(model, view);
    features.displayMonth(YearMonth.now());

    String expected = "Input: displayErrorMessage() "
        + "Cannot display month -- no active calendar set\n";
    assertEquals(expected, log.toString());
  }

  private void testEdit(EditType editType) {
    Event event = SimpleEvent.getSimpleEventBuilder()
        .subject("New Subject")
        .start(LocalDateTime.parse("2026-05-12T16:00"))
        .end(LocalDateTime.parse("2026-05-12T19:00"))
        .description(uniqueEventList.get(0).getDescription())
        .location(uniqueEventList.get(0).getLocation())
        .status(uniqueEventList.get(0).getStatus())
        .build();

    features.editEvent(uniqueEventList.get(0), event, editType);

    String expected = getExpectedEdit(editType);
    assertEquals(expected, log.toString());
  }

  private String getExpectedEdit(EditType editType) {
    Map<EditType, String> editTypeMap = new HashMap<>();
    editTypeMap.put(EditType.THIS_EVENT, "Input: editEvent() ");
    editTypeMap.put(EditType.THIS_AND_SUBSEQUENT, "Input: editEvents() ");
    editTypeMap.put(EditType.WHOLE_SERIES, "Input: editSeries() ");

    AbstractEventBuilder editBuilder = SimpleEvent.getSimpleEventBuilder()
        .subject(uniqueEventList.get(0).getSubject())
        .start(uniqueEventList.get(0).getStartDateTime())
        .end(uniqueEventList.get(0).getEndDateTime())
        .description(uniqueEventList.get(0).getDescription())
        .location(uniqueEventList.get(0).getLocation())
        .status(uniqueEventList.get(0).getStatus());

    LocalDate startDate = uniqueEventList.get(0).getStartDateTime().toLocalDate();
    YearMonth current = YearMonth.of(startDate.getYear(), startDate.getMonth());
    LocalDateTime startEvent = LocalDateTime.of(current.atDay(1), LocalTime.parse("00:00"));
    LocalDateTime endEvent = LocalDateTime.of(current.atEndOfMonth(), LocalTime.parse("23:59"));
    return "Input: getActiveCalendar()\n"
        + editTypeMap.get(editType) + EventProperty.SUBJECT + ", "
        + editBuilder.build() + ", New Subject\n"
        + editTypeMap.get(editType) + EventProperty.START + ", "
        + editBuilder.subject("New Subject").build() + ", 2026-05-12T16:00\n"
        + editTypeMap.get(editType) + EventProperty.END + ", "
        + editBuilder.start(LocalDateTime.parse("2026-05-12T16:00")).build()
        + ", 2026-05-12T19:00\n"
        + "Input: getActiveCalendar()\n"
        + "Input: getEvents() " + startEvent + ", " + endEvent + "\n"
        + "Input: displayEventsCompact() " + uniqueEventList.get(0) + "\n";
  }
}
