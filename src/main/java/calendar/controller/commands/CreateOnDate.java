package calendar.controller.commands;

import calendar.model.Calendar;
import calendar.model.Event;
import calendar.model.SimpleEvent;
import calendar.view.CalendarView;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Scanner;

/**
 * This class extends {@link AbstractCreateEventCommand} and represents a command for creating an
 * event or a series of events within a calendar using a provided date for the all-day event.
 */
public class CreateOnDate extends AbstractCreateEventCommand {
  private final String subject;

  /**
   * Constructs a new CreateOnDate command with the given scanner for accessing input and the
   * provided subject for the event(s) to create.
   *
   * @param scanner the scanner with the input
   * @param subject the subject of the new event(s)
   */
  public CreateOnDate(Scanner scanner, String subject) {
    super(scanner);

    this.subject = subject;
  }

  @Override
  public void execute(Calendar model, CalendarView view) throws InvalidCommandException {
    LocalDate startDate = LocalDate.parse(scanner.next());
    LocalDateTime start = LocalDateTime.of(startDate, LocalTime.of(8, 0));
    LocalDateTime end = LocalDateTime.of(startDate, LocalTime.of(17, 0));

    Event event = SimpleEvent.getSimpleEventBuilder()
        .subject(subject)
        .start(start)
        .end(end)
        .build();

    processEventDetails(scanner, event, model);
  }
}
