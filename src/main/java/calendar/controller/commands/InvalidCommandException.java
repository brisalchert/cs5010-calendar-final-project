package calendar.controller.commands;

/**
 * Checked exception to be thrown when an invalid command is entered from the input of the calendar
 * application to the receiving controller object.
 */
public class InvalidCommandException extends Exception {
  /**
   * Constructs a new InvalidCommandException with the given error message.
   *
   * @param message the error message
   */
  public InvalidCommandException(String message) {
    super(message);
  }
}
