package mock;

import calendar.controller.CalendarController;
import calendar.model.CalendarModel;
import calendar.model.TimeZoneCalendar;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.TimeZone;

/**
 * This class represents a mock calendar object for use in performing integration tests on the
 * {@link CalendarController} in isolation.
 */
public class MockCalendarModel implements CalendarModel {
  private final StringBuilder log;
  private final int uniqueInt;
  private final TimeZoneCalendar uniqueCalendar;

  /**
   * Constructs a new MockCalendarModel with the given log, unique integer, and unique calendar.
   *
   * @param log the log for verifying input passed from the controller
   * @param uniqueInt the unique integer for verifying integer outputs from the model
   * @param uniqueCalendar the unique calendar for verifying calendar outputs from the model
   */
  public MockCalendarModel(
      StringBuilder log,
      int uniqueInt,
      TimeZoneCalendar uniqueCalendar
  ) {
    this.log = log;
    this.uniqueInt = uniqueInt;
    this.uniqueCalendar = uniqueCalendar;
  }

  @Override
  public void setActive(String calendarName) throws IllegalArgumentException {
    log.append("Input: setActive() ")
        .append(calendarName)
        .append("\n");
  }

  @Override
  public TimeZoneCalendar getActiveCalendar() {
    log.append("Input: getActiveCalendar()\n");

    return uniqueCalendar;
  }

  @Override
  public void addCalendar(String calendarName, TimeZone timeZone) throws IllegalArgumentException {
    log.append("Input: addCalendar() ")
        .append(calendarName)
        .append(", ")
        .append(timeZone.getID())
        .append("\n");
  }

  @Override
  public void renameCalendar(String oldName, String newName) throws IllegalArgumentException {
    log.append("Input: renameCalendar() ")
        .append(oldName)
        .append(", ")
        .append(newName)
        .append("\n");
  }

  @Override
  public void changeTimeZone(String calendarName, TimeZone timeZone)
      throws IllegalArgumentException {
    log.append("Input: changeTimeZone() ")
        .append(calendarName)
        .append(", ")
        .append(timeZone.getID())
        .append("\n");
  }

  @Override
  public void copyEvent(String subject, LocalDateTime from, String destName, LocalDateTime to)
      throws IllegalArgumentException {
    log.append("Input: copyEvent() ")
        .append(subject)
        .append(", ")
        .append(from)
        .append(", ")
        .append(destName)
        .append(", ")
        .append(to)
        .append("\n");
  }

  @Override
  public int copyEventsOn(LocalDate from, String destName, LocalDate to)
      throws IllegalArgumentException {
    log.append("Input: copyEventsOn() ")
        .append(from)
        .append(", ")
        .append(destName)
        .append(", ")
        .append(to)
        .append("\n");

    return uniqueInt;
  }

  @Override
  public int copyEventsBetween(LocalDate start, LocalDate end, String destName, LocalDate to)
      throws IllegalArgumentException {
    log.append("Input: copyEventsBetween() ")
        .append(start)
        .append(", ")
        .append(end)
        .append(", ")
        .append(destName)
        .append(", ")
        .append(to)
        .append("\n");

    return uniqueInt;
  }
}
