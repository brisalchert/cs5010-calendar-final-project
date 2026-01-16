package calendar.controller.commands;

import calendar.model.CalendarModel;
import calendar.view.CalendarView;
import java.util.Scanner;
import java.util.TimeZone;

/**
 * This class implements {@link CalendarModelCommand} and represents a command for creating a new
 * calendar within a {@link CalendarModel}.
 */
public class CreateCalendar implements CalendarModelCommand {
  private final Scanner scanner;
  private final CommandUtility commandUtility;

  /**
   * Constructs a new CreateCalendar command with the given scanner for accessing input.
   *
   * @param scanner the scanner with the input
   */
  public CreateCalendar(Scanner scanner) {
    this.scanner = scanner;
    this.commandUtility = new CommandUtility();
  }

  @Override
  public void execute(CalendarModel model, CalendarView view) throws InvalidCommandException {
    commandUtility.validateCommandSyntax(scanner, "--name");
    String name = commandUtility.getNextEventDetail(scanner);
    commandUtility.validateCommandSyntax(scanner, "--timezone");
    TimeZone timeZone = commandUtility.getNextTimeZone(scanner);

    model.addCalendar(name, timeZone);
  }
}
