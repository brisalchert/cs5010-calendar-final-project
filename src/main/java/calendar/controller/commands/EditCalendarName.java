package calendar.controller.commands;

import calendar.model.CalendarModel;
import calendar.view.CalendarView;
import java.util.Scanner;

/**
 * This class implements {@link CalendarModelCommand} and represents a command for editing the
 * name of a calendar within a {@link CalendarModel}.
 */
public class EditCalendarName implements CalendarModelCommand {
  private final Scanner scanner;
  private final String calendarName;
  private final CommandUtility commandUtility;

  /**
   * Constructs a new EditCalendarName command with the given scanner and name of the calendar
   * to rename.
   *
   * @param scanner the scanner with the input
   * @param calendarName the name of the existing calendar in the model
   */
  public EditCalendarName(Scanner scanner, String calendarName) {
    this.scanner = scanner;
    this.calendarName = calendarName;
    this.commandUtility = new CommandUtility();
  }

  @Override
  public void execute(CalendarModel model, CalendarView view) throws InvalidCommandException {
    String newName = commandUtility.getNextEventDetail(scanner);
    model.renameCalendar(calendarName, newName);
  }
}
