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
 * This class extends {@link AbstractCreateEventCommand} and represents a command for creating an
 * event or a series of events within a calendar.
 */
public class CreateSimpleModel extends AbstractCreateEventCommand {
  private final Map<String, BiFunction<Scanner, String, CalendarCommand>> commands
      = new HashMap<>() {{
          put("from", CreateFromRange::new);
          put("on", CreateOnDate::new);
        }};

  /**
   * Constructs a new Create command with the given scanner for accessing input.
   *
   * @param scanner the scanner with the input
   */
  public CreateSimpleModel(Scanner scanner) {
    super(new Scanner(scanner.nextLine()));
  }

  @Override
  public void execute(Calendar model, CalendarView view) throws InvalidCommandException {
    try {
      commandUtility.validateCommandSyntax(scanner, "event");
      String subject = commandUtility.getNextEventDetail(scanner);
      String eventTypeSpecifier = scanner.next();

      BiFunction<Scanner, String, CalendarCommand> init =
          commands.getOrDefault(eventTypeSpecifier, null);

      if (init == null) {
        throw new InvalidCommandException(
            "Error: Improper command syntax -- expected 'from' or 'on' "
                + "after 'create event' with subject: '" + subject + "'"
        );
      }

      CalendarCommand command = init.apply(scanner, subject);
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
