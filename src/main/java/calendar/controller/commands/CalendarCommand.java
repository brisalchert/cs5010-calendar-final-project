package calendar.controller.commands;

import calendar.model.Calendar;
import calendar.view.CalendarView;

/**
 * This interface represents a high-level command for user interactions with a single-calendar
 * model. Each command executes a particular set of operations within the controller.
 */
public interface CalendarCommand {
  /**
   * Executes this command using the given {@link Calendar} model. Throws an
   * {@link InvalidCommandException} if the input provided for the command is invalid.
   *
   * @param model the calendar to use as the model
   * @param view the view to pass model output to
   * @throws InvalidCommandException if the command input is invalid
   */
  void execute(Calendar model, CalendarView view) throws InvalidCommandException;
}
