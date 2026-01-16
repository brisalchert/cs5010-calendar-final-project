package mock;

import calendar.controller.CalendarController;
import calendar.model.Calendar;
import calendar.model.Event;
import calendar.model.EventProperty;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * This class represents a mock calendar object for use in performing integration tests on the
 * {@link CalendarController} in isolation.
 */
public class MockCalendar implements Calendar {
  protected final StringBuilder log;
  protected final String uniqueString;
  protected final List<Event> uniqueEventList;

  /**
   * Constructs a new MockCalendar object with the given log, unique string, and unique event list.
   *
   * @param log the log for verifying input passed from the controller
   * @param uniqueString the unique string for verifying string output from the model
   * @param uniqueEventList the unique list of events for verifying event outputs from the model
   */
  public MockCalendar(StringBuilder log, String uniqueString, List<Event> uniqueEventList) {
    this.log = log;
    this.uniqueString = uniqueString;
    this.uniqueEventList = uniqueEventList;
  }

  @Override
  public String getName() {
    log.append("Input: getName()\n");

    return uniqueString;
  }

  @Override
  public void setName(String name) {
    log.append("Input: setName() ")
        .append(name)
        .append("\n");
  }

  @Override
  public void createEvent(Event event) throws IllegalArgumentException {
    log.append("Input: createEvent() ")
        .append(event)
        .append("\n");
  }

  @Override
  public void createSeries(Event firstEvent, String weekdays, int numEvents)
      throws IllegalArgumentException {
    log.append("Input: createSeries() ")
        .append(firstEvent)
        .append(", ")
        .append(weekdays)
        .append(", ")
        .append(numEvents)
        .append("\n");
  }

  @Override
  public void createSeries(Event firstEvent, String weekdays, LocalDate endDate)
      throws IllegalArgumentException {
    log.append("Input: createSeries() ")
        .append(firstEvent)
        .append(", ")
        .append(weekdays)
        .append(", ")
        .append(endDate)
        .append("\n");
  }

  @Override
  public void editEvent(EventProperty property, Event event, String value)
      throws IllegalArgumentException {
    log.append("Input: editEvent() ")
        .append(property)
        .append(", ")
        .append(event)
        .append(", ")
        .append(value)
        .append("\n");
  }

  @Override
  public void editEvents(EventProperty property, Event event, String value)
      throws IllegalArgumentException {
    log.append("Input: editEvents() ")
        .append(property)
        .append(", ")
        .append(event)
        .append(", ")
        .append(value)
        .append("\n");
  }

  @Override
  public void editSeries(EventProperty property, Event event, String value)
      throws IllegalArgumentException {
    log.append("Input: editSeries() ")
        .append(property)
        .append(", ")
        .append(event)
        .append(", ")
        .append(value)
        .append("\n");
  }

  @Override
  public List<Event> getEvents(LocalDate date) {
    log.append("Input: getEvents() ")
        .append(date)
        .append("\n");

    return uniqueEventList;
  }

  @Override
  public List<Event> getEvents(LocalDateTime start, LocalDateTime end) {
    log.append("Input: getEvents() ")
        .append(start)
        .append(", ")
        .append(end)
        .append("\n");

    return uniqueEventList;
  }

  @Override
  public List<Event> export(String fileName) {
    log.append("Input: export() ")
        .append(fileName)
        .append("\n");

    return uniqueEventList;
  }

  @Override
  public String getStatus(LocalDateTime dateTime) {
    log.append("Input: getStatus() ")
        .append(dateTime)
        .append("\n");

    return uniqueString;
  }

  @Override
  public boolean eventExists(Event event) {
    log.append("Input: eventExists() ")
        .append(event)
        .append("\n");

    return true;
  }
}
