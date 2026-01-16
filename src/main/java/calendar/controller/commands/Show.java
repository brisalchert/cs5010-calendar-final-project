package calendar.controller.commands;

import calendar.model.Calendar;
import calendar.view.CalendarView;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.NoSuchElementException;
import java.util.Scanner;

/**
 * This class implements {@link CalendarCommand} and represents a command for showing the
 * status of a calendar at a particular date and time.
 */
public class Show implements CalendarCommand {
  private final Scanner scanner;
  private final CommandUtility commandUtility;

  /**
   * Constructs a new Show command with the given scanner for accessing input.
   *
   * @param scanner the scanner with the input
   */
  public Show(Scanner scanner) {
    this.scanner = scanner;
    this.commandUtility = new CommandUtility();
  }

  @Override
  public void execute(Calendar model, CalendarView view) throws InvalidCommandException {
    try {
      commandUtility.validateCommandSyntax(scanner, "status");
      commandUtility.validateCommandSyntax(scanner, "on");
      LocalDateTime dateTime = LocalDateTime.parse(scanner.next());

      String status = model.getStatus(dateTime);
      view.displayStatus(dateTime, status);
    } catch (NoSuchElementException e) {
      throw new InvalidCommandException("Error: Improper command syntax -- command is incomplete");
    } catch (DateTimeParseException e) {
      throw new InvalidCommandException("Error: Improper date/time format");
    }
  }
}
