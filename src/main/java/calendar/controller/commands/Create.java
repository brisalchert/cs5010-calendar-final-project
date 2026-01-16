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
 * This class implements {@link CalendarModelCommand} and represents a command for creating a new
 * calendar or new events within a {@link CalendarModel}.
 */
public class Create implements CalendarModelCommand {
  private final Scanner scanner;
  private final CommandUtility commandUtility;
  private final Map<String, BiFunction<Scanner, String, CalendarCommand>> calendarCommands
      = new HashMap<>() {{
          put("from", CreateFromRange::new);
          put("on", CreateOnDate::new);
        }};

  /**
   * Constructs a new Create command with the given scanner for accessing input.
   *
   * @param scanner the scanner with the input
   */
  public Create(Scanner scanner) {
    this.scanner = new Scanner(scanner.nextLine());
    this.commandUtility = new CommandUtility();
  }

  @Override
  public void execute(CalendarModel model, CalendarView view) throws InvalidCommandException {
    try {
      String createTarget = scanner.next();

      if (createTarget.equals("calendar")) {
        CalendarModelCommand command = new CreateCalendar(scanner);
        command.execute(model, view);
      } else {
        if (model.getActiveCalendar() == null) {
          throw new InvalidCommandException("Error: No active calendar set");
        }

        executeCalendarCommand(model.getActiveCalendar(), view, createTarget);
      }
    } catch (NoSuchElementException e) {
      throw new InvalidCommandException("Error: Improper command syntax -- command is incomplete");
    } catch (DateTimeParseException e) {
      throw new InvalidCommandException("Error: Improper date/time format");
    } catch (IllegalArgumentException e) {
      throw new InvalidCommandException("Error: " + e.getMessage());
    }
  }

  private void executeCalendarCommand(Calendar calendar, CalendarView view, String createTarget)
      throws InvalidCommandException {
    if (!createTarget.equals("event")) {
      throw new InvalidCommandException(
          "Error: Improper command syntax -- expected one of ['calendar', 'event'] "
              + "after 'create'"
      );
    }

    String subject = commandUtility.getNextEventDetail(scanner);
    String eventTypeSpecifier = scanner.next();
    BiFunction<Scanner, String, CalendarCommand> init = calendarCommands.get(eventTypeSpecifier);

    if (init == null) {
      throw new InvalidCommandException(
          "Error: Improper command syntax -- expected 'from' or 'on' "
              + "after 'create event' with subject: '" + subject + "'"
      );
    }

    CalendarCommand command = init.apply(scanner, subject);
    command.execute(calendar, view);
  }
}
