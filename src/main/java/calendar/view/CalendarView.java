package calendar.view;

import calendar.model.Event;
import java.nio.file.Path;
import java.time.LocalDateTime;

/**
 * This interface represents the behaviors offered by an MVC view that displays relevant calendar
 * information.
 */
public interface CalendarView {
  /**
   * Formats and displays the details of the given event to the user. The details shown include
   * the subject of the event, its starting time, its ending time, and its location (if any).
   *
   * @param event the event to display
   */
  void displayEventOnDay(Event event);

  /**
   * Formats and displays the details of the given event to the user. The details shown include
   * the subject of the event, its starting date and time, its ending date and time, and its
   * location (if any).
   *
   * @param event the event to display
   */
  void displayEventInInterval(Event event);

  /**
   * Displays the provided status of this calendar for the given date and time.
   *
   * @param dateTime the date and time corresponding to the displayed status
   * @param status the status of the calendar at the specified date and time
   */
  void displayStatus(LocalDateTime dateTime, String status);

  /**
   * Displays the given error message to the user.
   *
   * @param message the error message
   */
  void displayErrorMessage(String message);

  /**
   * Displays the given absolute file path to the user.
   *
   * @param path the path to display
   */
  void displayFilePath(Path path);
}
