package calendar.controller.commands;

import calendar.model.EventProperty;
import java.util.NoSuchElementException;
import java.util.Scanner;
import java.util.TimeZone;

/**
 * This class contains utility behaviors commonly used by commands, regardless of the type of
 * model the controller works with or the type of command. Command classes can instantiate an
 * instance of this utility class to use its features.
 */
public class CommandUtility {
  /**
   * Validates that the syntax of the input command is valid by checking for a specific specifier
   * word that is expected to be present. Throws an {@link InvalidCommandException} if the word is
   * not present in the command.
   *
   * @param scanner the scanner with the input
   * @param word the expected specifier according to the syntax of the command
   * @throws InvalidCommandException if the specifier word is not present
   */
  public void validateCommandSyntax(Scanner scanner, String word)
      throws InvalidCommandException {
    if (!scanner.next().equals(word)) {
      throw new InvalidCommandException(
          "Error: Improper command syntax -- expected '" + word + "'"
      );
    }
  }

  /**
   * Gets the next detail of an event from the provided scanner object. The scanner is assumed to
   * be in a state such that the next element is the beginning of the detail. If the detail
   * starts with a double quote character, it is extracted as the entire string within double
   * quotes. Throws a {@link NoSuchElementException} if an invalid input causes the scanner to
   * become exhausted early.
   *
   * @param scanner the scanner with the input
   * @return the parsed event detail as a string
   * @throws NoSuchElementException if an invalid input causes the scanner to throw an exception
   */
  public String getNextEventDetail(Scanner scanner) throws NoSuchElementException {
    StringBuilder subject = new StringBuilder();
    subject.append(scanner.next());

    if (subject.toString().startsWith("\"") && subject.toString().endsWith("\"")) {
      return subject.substring(1, subject.length() - 1);
    }

    if (subject.toString().startsWith("\"")) {
      scanner.useDelimiter("\"");
      subject.append(scanner.next());
      scanner.reset();
      scanner.next();
      return subject.toString().replace("\"", "");
    }

    return subject.toString();
  }

  /**
   * Gets the next event property from the provided scanner object. The scanner is assumed to be in
   * a state such that the next element is the event property. If the event property does not match
   * an existing property in the {@link EventProperty} enum, this method will throw an
   * {@link InvalidCommandException}. Throws a {@link NoSuchElementException} if an invalid input
   * causes the scanner to become exhausted early.
   *
   * @param scanner the scanner with the input
   * @return the parsed event property as an EventProperty object
   * @throws NoSuchElementException if an invalid input causes the scanner to throw an exception
   * @throws InvalidCommandException if the event property is invalid
   */
  public EventProperty getNextEventProperty(Scanner scanner)
      throws NoSuchElementException, InvalidCommandException {
    EventProperty property;

    try {
      property = EventProperty.valueOf(scanner.next().toUpperCase());
    } catch (IllegalArgumentException e) {
      throw new InvalidCommandException("Error: Invalid event property");
    }

    return property;
  }

  /**
   * Gets the next time zone from the provided scanner object. The scanner is assumed to be in a
   * state such that the next element is the timezone. If the time zone string does not match
   * one of the available time zone IDs from the {@link TimeZone} class, this method will throw
   * an {@link InvalidCommandException}. Throws a {@link NoSuchElementException} if an invalid
   * input causes the scanner to become exhausted early.
   *
   * @param scanner the scanner with the input
   * @return the parsed time zone as a TimeZone
   * @throws NoSuchElementException if an invalid input causes the scanner to throw an exception
   * @throws InvalidCommandException if the time zone format is invalid
   */
  public TimeZone getNextTimeZone(Scanner scanner)
      throws NoSuchElementException, InvalidCommandException {
    String timeZoneString = scanner.next();
    String regex = "[a-zA-Z_0-9]+/[a-zA-Z_0-9]+";
    boolean validTimeZone = false;

    for (String valid : TimeZone.getAvailableIDs()) {
      if (timeZoneString.equals(valid) && timeZoneString.matches(regex)) {
        validTimeZone = true;
        break;
      }
    }

    if (!validTimeZone) {
      throw new InvalidCommandException(
          "Error: Improper command syntax -- Invalid time zone format"
      );
    }

    return TimeZone.getTimeZone(timeZoneString);
  }
}
