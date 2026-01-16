package calendar.controller.commands;

import calendar.model.CalendarModel;
import calendar.view.CalendarView;
import java.util.NoSuchElementException;
import java.util.Scanner;

/**
 * This class implements {@link CalendarModelCommand} and represents a command for setting the
 * active calendar within a {@link CalendarModel}.
 */
public class Use implements CalendarModelCommand {
  private final Scanner scanner;
  private final CommandUtility commandUtility;

  /**
   * Constructs a new Use command with the given scanner for accessing input.
   *
   * @param scanner the scanner with the input
   */
  public Use(Scanner scanner) {
    this.scanner = scanner;
    this.commandUtility = new CommandUtility();
  }

  @Override
  public void execute(CalendarModel model, CalendarView view) throws InvalidCommandException {
    try {
      commandUtility.validateCommandSyntax(scanner, "calendar");
      commandUtility.validateCommandSyntax(scanner, "--name");
      String name = commandUtility.getNextEventDetail(scanner);

      model.setActive(name);
    } catch (NoSuchElementException e) {
      throw new InvalidCommandException("Error: Improper command syntax -- command is incomplete");
    } catch (IllegalArgumentException e) {
      throw new InvalidCommandException("Error: " + e.getMessage());
    }
  }
}
