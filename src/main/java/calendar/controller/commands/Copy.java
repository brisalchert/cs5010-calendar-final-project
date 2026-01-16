package calendar.controller.commands;

import calendar.model.CalendarModel;
import calendar.view.CalendarView;
import java.time.format.DateTimeParseException;
import java.util.HashMap;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Scanner;
import java.util.function.BiFunction;

/**
 * This class implements {@link CalendarModelCommand} and represents a command for copying one or
 * multiple events from one calendar to another calendar or the same calendar.
 */
public class Copy implements CalendarModelCommand {
  private final Scanner scanner;
  private final CommandUtility commandUtility;
  private final Map<String, BiFunction<Scanner, String, CalendarModelCommand>> commands
      = new HashMap<>() {{
          put("event", CopySingleEvent::new);
          put("events", CopyEvents::new);
        }};

  /**
   * Constructs a new Copy command with the given scanner for accessing input.
   *
   * @param scanner the scanner with the input
   */
  public Copy(Scanner scanner) {
    this.scanner = scanner;
    this.commandUtility = new CommandUtility();
  }

  @Override
  public void execute(CalendarModel model, CalendarView view) throws InvalidCommandException {
    try {
      String copyType = scanner.next();
      BiFunction<Scanner, String, CalendarModelCommand> init = commands.get(copyType);

      if (init == null) {
        throw new InvalidCommandException(
            "Error: Improper command syntax -- expected one of "
                + "['event', 'events'] after 'copy'"
        );
      }

      String copySpecifier = commandUtility.getNextEventDetail(scanner);
      CalendarModelCommand command = init.apply(scanner, copySpecifier);
      command.execute(model, view);
    } catch (NoSuchElementException e) {
      throw new InvalidCommandException("Error: Improper command syntax -- command is incomplete");
    } catch (DateTimeParseException e) {
      throw new InvalidCommandException("Error: Improper date/time format");
    } catch (IllegalArgumentException e) {
      throw new InvalidCommandException("Error: " + e.getMessage());
    }
  }
}
