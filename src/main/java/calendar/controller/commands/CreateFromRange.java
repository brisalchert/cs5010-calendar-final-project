package calendar.controller.commands;

import calendar.model.Calendar;
import calendar.model.Event;
import calendar.model.SimpleEvent;
import calendar.view.CalendarView;
import java.time.LocalDateTime;
import java.util.Scanner;

/**
 * This class extends {@link AbstractCreateEventCommand} and represents a command for creating an
 * event or a series of events within a calendar using a provided start date/time and end date/time.
 */
public class CreateFromRange extends AbstractCreateEventCommand {
  private final String subject;

  /**
   * Constructs a new CreateFromRange command with the given scanner for accessing input and the
   * provided subject for the event(s) to create.
   *
   * @param scanner the scanner with the input
   * @param subject the subject of the new event(s)
   */
  public CreateFromRange(Scanner scanner, String subject) {
    super(scanner);

    this.subject = subject;
  }

  @Override
  public void execute(Calendar model, CalendarView view) throws InvalidCommandException {
    LocalDateTime start = LocalDateTime.parse(scanner.next());
    commandUtility.validateCommandSyntax(scanner, "to");
    LocalDateTime end = LocalDateTime.parse(scanner.next());

    if (end.isBefore(start)) {
      throw new InvalidCommandException("Error: End date/time cannot be before start date/time");
    }

    Event event = SimpleEvent.getSimpleEventBuilder()
        .subject(subject)
        .start(start)
        .end(end)
        .build();

    processEventDetails(scanner, event, model);
  }
}
