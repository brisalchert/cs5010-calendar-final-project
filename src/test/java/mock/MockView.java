package mock;

import calendar.controller.CalendarController;
import calendar.model.Event;
import calendar.view.CalendarView;
import java.nio.file.Path;
import java.time.LocalDateTime;

/**
 * This class represents a mock MVC view for use in performing integration tests on the
 * {@link CalendarController} in isolation.
 */
public class MockView implements CalendarView {
  protected final StringBuilder log;

  /**
   * Constructs a new MockView with the given log.
   *
   * @param log the log for verifying input passed from the controller
   */
  public MockView(StringBuilder log) {
    this.log = log;
  }

  @Override
  public void displayEventOnDay(Event event) {
    log.append("Input: displayEventOnDay() ")
        .append(event)
        .append("\n");
  }

  @Override
  public void displayEventInInterval(Event event) {
    log.append("Input: displayEventInInterval() ")
        .append(event)
        .append("\n");
  }

  @Override
  public void displayStatus(LocalDateTime dateTime, String status) {
    log.append("Input: displayStatus() ")
        .append(dateTime)
        .append(", ")
        .append(status)
        .append("\n");
  }

  @Override
  public void displayErrorMessage(String message) {
    log.append("Input: displayErrorMessage() ")
        .append(message)
        .append("\n");
  }

  @Override
  public void displayFilePath(Path path) {
    log.append("Input: displayFilePath() ")
        .append(Path.of(path.getParent().getFileName().toString(), path.getFileName().toString()))
        .append("\n");
  }
}
