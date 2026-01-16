package mock;

import calendar.controller.CalendarController;
import calendar.controller.Features;
import calendar.model.Event;
import calendar.view.CalendarGraphicsView;
import java.util.List;
import java.util.TimeZone;

/**
 * This class represents a mock MVC view for use in performing integration tests on a
 * {@link CalendarController} using a GUI view in isolation.
 */
public class MockGraphicsView implements CalendarGraphicsView {
  private final StringBuilder log;

  /**
   * Constructs a new mock.MockView with the given log.
   *
   * @param log the log for verifying input passed from the controller
   */
  public MockGraphicsView(StringBuilder log) {
    this.log = log;
  }

  @Override
  public void displayEventsCompact(List<Event> events) {
    log.append("Input: displayEventsCompact() ");

    int index = 0;

    while (index < events.size()) {
      log.append(events.get(index));

      if (index + 1 < events.size()) {
        log.append(", ");
      }

      index++;
    }

    log.append("\n");
  }

  @Override
  public void displayEventsTimeline(List<Event> events) {
    log.append("Input: displayEventsTimeline() ");

    int index = 0;

    while (index < events.size()) {
      log.append(events.get(index));

      if (index + 1 < events.size()) {
        log.append(", ");
      }

      index++;
    }

    log.append("\n");
  }

  @Override
  public void addFeatures(Features features) {
    log.append("Input: addFeatures()\n");
  }

  @Override
  public void addCalendar(String calendarName, TimeZone timeZone) {
    log.append("Input: addCalendar() ")
        .append(calendarName)
        .append(", ")
        .append(timeZone.getID())
        .append("\n");
  }

  @Override
  public void renameCalendar(String oldName, String newName) {
    log.append("Input: renameCalendar() ")
        .append(oldName)
        .append(", ")
        .append(newName)
        .append("\n");
  }

  @Override
  public void changeTimeZone(String calendarName, TimeZone timeZone) {
    log.append("Input: changeTimeZone() ")
        .append(calendarName)
        .append(", ")
        .append(timeZone.getID())
        .append("\n");
  }

  @Override
  public void displayErrorMessage(String message) {
    log.append("Input: displayErrorMessage() ")
        .append(message)
        .append("\n");
  }
}
