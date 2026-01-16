package calendar.controller.commands;

import calendar.model.CalendarModel;
import calendar.view.CalendarView;
import java.time.LocalDateTime;
import java.util.Scanner;

/**
 * This class implements {@link CalendarModelCommand} and represents a command for copying a single
 * event from one calendar to another calendar or the same calendar.
 */
public class CopySingleEvent implements CalendarModelCommand {
  private final Scanner scanner;
  private final String subject;
  private final CommandUtility commandUtility;

  /**
   * Constructs a new CopySingleEvent command with the given scanner for accessing input.
   *
   * @param scanner the scanner with the input
   */
  public CopySingleEvent(Scanner scanner, String subject) {
    this.scanner = scanner;
    this.subject = subject;
    this.commandUtility = new CommandUtility();
  }

  @Override
  public void execute(CalendarModel model, CalendarView view) throws InvalidCommandException {
    commandUtility.validateCommandSyntax(scanner, "on");
    LocalDateTime fromStart = LocalDateTime.parse(scanner.next());
    commandUtility.validateCommandSyntax(scanner, "--target");
    String target = commandUtility.getNextEventDetail(scanner);
    commandUtility.validateCommandSyntax(scanner, "to");
    LocalDateTime toStart = LocalDateTime.parse(scanner.next());

    model.copyEvent(subject, fromStart, target, toStart);
  }
}
