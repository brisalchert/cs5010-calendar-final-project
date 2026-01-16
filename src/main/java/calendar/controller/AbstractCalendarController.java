package calendar.controller;

import java.util.Scanner;

/**
 * This abstract class implements {@link CalendarController} and collects the common behaviors
 * of all calendar app MVC controllers.
 */
public abstract class AbstractCalendarController implements CalendarController {
  protected Readable in;

  /**
   * Constructs a new AbstractCalendarController with the given readable input and view.
   *
   * @param in the input for the controller
   */
  protected AbstractCalendarController(Readable in) {
    this.in = in;
  }

  @Override
  public void go() {
    Scanner scanner = new Scanner(in);

    while (scanner.hasNext()) {
      String input = scanner.next();

      if (input.equals("exit")) {
        break;
      }

      processCommand(scanner, input);
    }
  }

  /**
   * Processes the command identified by {@code input}, using the given scanner to obtain the
   * remaining command syntax.
   *
   * @param scanner the scanner with the input
   * @param input the command type as a string
   */
  protected abstract void processCommand(Scanner scanner, String input);
}
