package calendar.controller.commands;

import calendar.model.Calendar;
import calendar.model.Event;
import calendar.view.CalendarView;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Scanner;

/**
 * This class implements {@link CalendarCommand} and represents a command for printing events
 * on a particular date or within an interval of time from a calendar.
 */
public class Print implements CalendarCommand {
  private final Scanner scanner;
  private final CommandUtility commandUtility;

  /**
   * Constructs a new Print command with the given scanner for accessing input.
   *
   * @param scanner the scanner with the input
   */
  public Print(Scanner scanner) {
    this.scanner = scanner;
    this.commandUtility = new CommandUtility();
  }

  @Override
  public void execute(Calendar model, CalendarView view) throws InvalidCommandException {
    try {
      commandUtility.validateCommandSyntax(scanner, "events");
      String printType = scanner.next();

      if (printType.equals("on")) {
        printEventsOnDay(scanner, model, view);
      } else if (printType.equals("from")) {
        printEventsInInterval(scanner, model, view);
      } else {
        throw new InvalidCommandException(
            "Error: Improper command syntax -- expected 'from' or 'on' after 'print events'"
        );
      }
    } catch (NoSuchElementException e) {
      throw new InvalidCommandException("Error: Improper command syntax -- command is incomplete");
    } catch (DateTimeParseException e) {
      throw new InvalidCommandException("Error: Improper date/time format");
    }
  }

  private void printEventsOnDay(Scanner scanner, Calendar model, CalendarView view) {
    LocalDate date = LocalDate.parse(scanner.next());
    List<Event> eventList = model.getEvents(date);

    for (Event event : eventList) {
      view.displayEventOnDay(event.copy());
    }
  }

  private void printEventsInInterval(Scanner scanner, Calendar model, CalendarView view)
      throws InvalidCommandException {
    LocalDateTime start = LocalDateTime.parse(scanner.next());
    commandUtility.validateCommandSyntax(scanner, "to");
    LocalDateTime end = LocalDateTime.parse(scanner.next());

    if (end.isBefore(start)) {
      throw new InvalidCommandException("Error: End date/time cannot be before start date/time");
    }

    List<Event> eventList = model.getEvents(start, end);

    for (Event event : eventList) {
      view.displayEventInInterval(event.copy());
    }
  }
}
