package calendar.view;

import calendar.model.Event;
import java.nio.file.Path;
import java.time.LocalDateTime;

/**
 * This class represents a view for the calendar application that implements {@link CalendarView}
 * and displays information directly to the console ({@code System.out}).
 */
public class ConsoleView implements CalendarView {
  @Override
  public void displayEventOnDay(Event event) {
    String result = "- \"" + event.getSubject()
        + "\" starting at " + event.getStartDateTime().toLocalTime()
        + ", ending at " + event.getEndDateTime().toLocalTime();

    if (!event.getLocation().isEmpty()) {
      result += ", at location: \"" + event.getLocation() + "\"";
    }

    System.out.println(result);
  }

  @Override
  public void displayEventInInterval(Event event) {
    String result = "- \"" + event.getSubject()
        + "\" starting on " + event.getStartDateTime().toLocalDate()
        + " at " + event.getStartDateTime().toLocalTime()
        + ", ending on " + event.getEndDateTime().toLocalDate()
        + " at " + event.getEndDateTime().toLocalTime();

    if (!event.getLocation().isEmpty()) {
      result += ", at location: \"" + event.getLocation() + "\"";
    }

    System.out.println(result);
  }

  @Override
  public void displayStatus(LocalDateTime dateTime, String status) {
    System.out.printf("Status for this calendar at %s is \"%s\"\n", dateTime.toString(), status);
    System.out.println();
  }

  @Override
  public void displayErrorMessage(String message) {
    System.out.println(message);
    System.out.println();
  }

  @Override
  public void displayFilePath(Path path) {
    System.out.println("Calendar exported to " + path);
    System.out.println();
  }
}
