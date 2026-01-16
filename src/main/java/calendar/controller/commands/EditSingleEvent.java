package calendar.controller.commands;

import calendar.model.Calendar;
import calendar.model.Event;
import calendar.model.EventProperty;
import calendar.model.SimpleEvent;
import calendar.view.CalendarView;
import java.time.LocalDateTime;
import java.util.Scanner;

/**
 * This class implements {@link CalendarCommand} and represents a command for editing a single
 * event within a calendar.
 */
public class EditSingleEvent implements CalendarCommand {
  private final Scanner scanner;
  private final CommandUtility commandUtility;

  /**
   * Constructs a new EditSingleEvent command with the given scanner for accessing input.
   *
   * @param scanner the scanner with the input
   */
  public EditSingleEvent(Scanner scanner) {
    this.scanner = scanner;
    this.commandUtility = new CommandUtility();
  }

  @Override
  public void execute(Calendar model, CalendarView view) throws InvalidCommandException {
    final EventProperty property = commandUtility.getNextEventProperty(scanner);
    final String subject = commandUtility.getNextEventDetail(scanner);

    commandUtility.validateCommandSyntax(scanner, "from");
    LocalDateTime start = LocalDateTime.parse(scanner.next());

    commandUtility.validateCommandSyntax(scanner, "to");
    LocalDateTime end = LocalDateTime.parse(scanner.next());

    commandUtility.validateCommandSyntax(scanner, "with");
    String value = commandUtility.getNextEventDetail(scanner);

    Event event = SimpleEvent.getSimpleEventBuilder()
        .subject(subject)
        .start(start)
        .end(end)
        .build();

    model.editEvent(property, event, value);
  }
}
