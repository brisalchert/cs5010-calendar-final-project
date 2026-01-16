package calendar.controller.commands;

import calendar.model.Calendar;
import calendar.model.Event;
import java.time.LocalDate;
import java.util.Scanner;

/**
 * This abstract class implements {@link CalendarCommand} and collects the common behaviors for
 * all commands that create events within a single calendar.
 */
public abstract class AbstractCreateEventCommand implements CalendarCommand {
  protected final Scanner scanner;
  protected final CommandUtility commandUtility;

  /**
   * Constructs a new AbstractCreateEventCommand with the given scanner for accessing input.
   *
   * @param scanner the scanner with the input
   */
  protected AbstractCreateEventCommand(Scanner scanner) {
    this.scanner = scanner;
    this.commandUtility = new CommandUtility();
  }

  /**
   * Processes the given event object and adds it to the given {@link Calendar} model. If the event
   * specifies a series of events, the series is created according to the specifications obtained
   * from the input scanner. Throws an {@link InvalidCommandException} if the syntax of the input
   * is invalid.
   *
   * @param scanner the scanner with the input
   * @param event the event to add to the calendar
   * @param model the single-calendar model
   * @throws InvalidCommandException if the syntax of the input is invalid
   */
  protected void processEventDetails(Scanner scanner, Event event, Calendar model)
      throws InvalidCommandException {
    if (!scanner.hasNext("repeats")) {
      model.createEvent(event);
    } else {
      commandUtility.validateCommandSyntax(scanner, "repeats");
      String weekdays = scanner.next();
      String repeatSpecifier = scanner.next();

      if (repeatSpecifier.equals("for")) {
        int numTimes = scanner.nextInt();
        model.createSeries(event, weekdays, numTimes);
      } else if (repeatSpecifier.equals("until")) {
        LocalDate until = LocalDate.parse(scanner.next());
        model.createSeries(event, weekdays, until);
      } else {
        throw new InvalidCommandException(
            "Error: Improper command syntax after 'repeats' -- expected 'for' or 'until'"
        );
      }
    }
  }
}
