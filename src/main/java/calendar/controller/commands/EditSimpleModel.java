package calendar.controller.commands;

import calendar.model.Calendar;
import calendar.view.CalendarView;
import java.time.format.DateTimeParseException;
import java.util.HashMap;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Scanner;
import java.util.function.BiFunction;

/**
 * This class implements {@link CalendarCommand} and represents a command for editing an
 * event or a series of events within a calendar.
 */
public class EditSimpleModel implements CalendarCommand {
  private final Scanner scanner;
  private final Map<String, BiFunction<Scanner, String, CalendarCommand>> commands
      = new HashMap<>() {{
          put("event", (scanner, string) -> new EditSingleEvent(scanner));
          put("events", EditSeries::new);
          put("series", EditSeries::new);
        }};

  /**
   * Constructs a new EditCalendarEvents command with the given scanner for accessing input.
   *
   * @param scanner the scanner with the input
   */
  public EditSimpleModel(Scanner scanner) {
    this.scanner = scanner;
  }

  @Override
  public void execute(Calendar model, CalendarView view) throws InvalidCommandException {
    try {
      String editType = scanner.next();
      BiFunction<Scanner, String, CalendarCommand> init = commands.get(editType);

      if (init == null) {
        throw new InvalidCommandException(
            "Error: Improper command syntax -- expected one of "
                + "['event', 'events', 'series'] after 'edit'"
        );
      }

      CalendarCommand command = init.apply(scanner, editType);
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
