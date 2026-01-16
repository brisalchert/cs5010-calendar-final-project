package calendar.controller.commands;

import calendar.model.Calendar;
import calendar.model.Event;
import calendar.model.EventProperty;
import calendar.model.SimpleEvent;
import calendar.view.CalendarView;
import java.time.LocalDateTime;
import java.util.Scanner;

/**
 * This class implements {@link CalendarCommand} and represents a command for editing an
 * event and some or all events in its series within a calendar.
 */
public class EditSeries implements CalendarCommand {
  private final Scanner scanner;
  private final String editType;
  private final CommandUtility commandUtility;

  /**
   * Constructs a new EditSeries command with the given scanner for accessing input.
   *
   * @param scanner the scanner with the input
   */
  public EditSeries(Scanner scanner, String editType) {
    this.scanner = scanner;
    this.editType = editType;
    this.commandUtility = new CommandUtility();
  }


  @Override
  public void execute(Calendar model, CalendarView view) throws InvalidCommandException {
    final EventProperty property = commandUtility.getNextEventProperty(scanner);
    final String subject = commandUtility.getNextEventDetail(scanner);

    commandUtility.validateCommandSyntax(scanner, "from");
    LocalDateTime start = LocalDateTime.parse(scanner.next());

    commandUtility.validateCommandSyntax(scanner, "with");
    String value = commandUtility.getNextEventDetail(scanner);

    Event event = SimpleEvent.getSimpleEventBuilder()
        .subject(subject)
        .start(start)
        .end(start)
        .build();

    if (editType.equals("series")) {
      model.editSeries(property, event, value);
    } else {
      model.editEvents(property, event, value);
    }
  }
}
