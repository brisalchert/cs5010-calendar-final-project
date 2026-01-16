package calendar.controller.commands;

import calendar.model.CalendarModel;
import calendar.view.CalendarView;
import java.time.LocalDate;
import java.util.Scanner;

/**
 * This class implements {@link CalendarModelCommand} and represents a command for copying events
 * in an interval of days from one calendar to another calendar or the same calendar.
 */
public class CopyEventsBetween implements CalendarModelCommand {
  private final Scanner scanner;
  private final CommandUtility commandUtility;

  /**
   * Constructs a new CopyEventsBetween command with the given scanner for accessing input.
   *
   * @param scanner the scanner with the input
   */
  public CopyEventsBetween(Scanner scanner) {
    this.scanner = scanner;
    this.commandUtility = new CommandUtility();
  }

  @Override
  public void execute(CalendarModel model, CalendarView view) throws InvalidCommandException {
    final LocalDate fromStartDate = LocalDate.parse(scanner.next());
    commandUtility.validateCommandSyntax(scanner, "and");
    LocalDate fromEndDate = LocalDate.parse(scanner.next());
    commandUtility.validateCommandSyntax(scanner, "--target");
    String target = commandUtility.getNextEventDetail(scanner);
    commandUtility.validateCommandSyntax(scanner, "to");
    LocalDate toDate = LocalDate.parse(scanner.next());

    model.copyEventsBetween(fromStartDate, fromEndDate, target, toDate);
  }
}
