package calendar.controller.commands;

import calendar.model.CalendarModel;
import calendar.view.CalendarView;
import java.util.HashMap;
import java.util.Map;
import java.util.Scanner;
import java.util.function.Function;

/**
 * This class implements {@link CalendarModelCommand} and represents a command for copying events
 * on a day or in an interval of days from one calendar to another calendar or the same calendar.
 */
public class CopyEvents implements CalendarModelCommand {
  private final Scanner scanner;
  private final String copySpecifier;
  private final Map<String, Function<Scanner, CalendarModelCommand>> copyCommands
      = new HashMap<>() {{
          put("on", CopyEventsOn::new);
          put("between", CopyEventsBetween::new);
        }};

  /**
   * Constructs a new CopyEvents command with the given scanner for accessing input.
   *
   * @param scanner the scanner with the input
   */
  public CopyEvents(Scanner scanner, String copySpecifier) {
    this.scanner = scanner;
    this.copySpecifier = copySpecifier;
  }

  @Override
  public void execute(CalendarModel model, CalendarView view) throws InvalidCommandException {
    Function<Scanner, CalendarModelCommand> init = copyCommands.get(copySpecifier);

    if (init == null) {
      throw new InvalidCommandException(
          "Error: Improper command syntax -- expected one of "
              + "['on', 'between'] after 'copy events'"
      );
    }

    CalendarModelCommand command = init.apply(scanner);
    command.execute(model, view);
  }
}
