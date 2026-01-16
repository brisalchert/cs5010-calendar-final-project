package calendar.controller.commands;

import calendar.model.CalendarModel;
import calendar.view.CalendarView;
import java.util.Scanner;
import java.util.TimeZone;

/**
 * This class implements {@link CalendarModelCommand} and represents a command for editing the
 * time zone of a calendar within a {@link CalendarModel}.
 */
public class EditCalendarTimeZone implements CalendarModelCommand {
  private final Scanner scanner;
  private final String calendarName;
  private final CommandUtility commandUtility;

  /**
   * Constructs a new EditCalendarTimeZone command with the given scanner and name of the calendar
   * to change the time zone of.
   *
   * @param scanner the scanner with the input
   * @param calendarName the name of the calendar to change the time zone of
   */
  public EditCalendarTimeZone(Scanner scanner, String calendarName) {
    this.scanner = scanner;
    this.calendarName = calendarName;
    this.commandUtility = new CommandUtility();
  }

  @Override
  public void execute(CalendarModel model, CalendarView view) throws InvalidCommandException {
    TimeZone timeZone = commandUtility.getNextTimeZone(scanner);
    model.changeTimeZone(calendarName, timeZone);
  }
}
