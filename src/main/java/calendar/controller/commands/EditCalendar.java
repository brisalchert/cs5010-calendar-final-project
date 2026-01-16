package calendar.controller.commands;

import calendar.model.Calendar;
import calendar.model.CalendarModel;
import calendar.view.CalendarView;
import java.time.format.DateTimeParseException;
import java.util.HashMap;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Scanner;
import java.util.function.BiFunction;

/**
 * This class implements {@link CalendarCommand} and represents a command for editing either
 * a property of a calendar or a property of a calendar's events.
 */
public class EditCalendar implements CalendarModelCommand {
  private final Scanner scanner;
  private final CommandUtility commandUtility;
  private final Map<String, BiFunction<Scanner, String, CalendarCommand>> calendarCommands
      = new HashMap<>() {{
          put("event", (scanner, string) -> new EditSingleEvent(scanner));
          put("events", EditSeries::new);
          put("series", EditSeries::new);
        }};
  private final Map<String, BiFunction<Scanner, String, CalendarModelCommand>> modelCommands
      = new HashMap<>() {{
          put("name", EditCalendarName::new);
          put("timezone", EditCalendarTimeZone::new);
        }};

  /**
   * Constructs a new EditCalendar command with the given scanner for accessing input.
   *
   * @param scanner the scanner with the input
   */
  public EditCalendar(Scanner scanner) {
    this.scanner = scanner;
    this.commandUtility = new CommandUtility();
  }

  @Override
  public void execute(CalendarModel model, CalendarView view) throws InvalidCommandException {
    try {
      String editTarget = scanner.next();

      if (editTarget.equals("calendar")) {
        executeModelCommand(model, view);
      } else {
        if (model.getActiveCalendar() == null) {
          throw new InvalidCommandException("Error: No active calendar set");
        }

        executeCalendarCommand(model.getActiveCalendar(), view, editTarget);
      }
    } catch (NoSuchElementException e) {
      throw new InvalidCommandException("Error: Improper command syntax -- command is incomplete");
    } catch (DateTimeParseException e) {
      throw new InvalidCommandException("Error: Improper date/time format");
    } catch (IllegalArgumentException e) {
      throw new InvalidCommandException("Error: " + e.getMessage());
    }
  }

  private void executeModelCommand(CalendarModel model, CalendarView view)
      throws InvalidCommandException {
    commandUtility.validateCommandSyntax(scanner, "--name");
    String name = commandUtility.getNextEventDetail(scanner);
    commandUtility.validateCommandSyntax(scanner, "--property");
    String property = scanner.next();

    BiFunction<Scanner, String, CalendarModelCommand> init = modelCommands.get(property);

    if (init == null) {
      throw new InvalidCommandException(
          "Error: Improper command syntax -- expected one of "
              + "['name', 'timezone'] after '--property'"
      );
    }

    CalendarModelCommand command = init.apply(scanner, name);
    command.execute(model, view);
  }

  private void executeCalendarCommand(Calendar calendar, CalendarView view, String editTarget)
      throws InvalidCommandException {
    BiFunction<Scanner, String, CalendarCommand> init = calendarCommands.get(editTarget);

    if (init == null) {
      throw new InvalidCommandException(
          "Error: Improper command syntax -- expected one of "
              + "['calendar', 'event', 'events', 'series'] after 'edit'"
      );
    }

    CalendarCommand command = init.apply(scanner, editTarget);
    command.execute(calendar, view);
  }
}
