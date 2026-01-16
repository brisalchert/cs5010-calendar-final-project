package calendar.controller.commands;

import calendar.model.CalendarModel;
import calendar.view.CalendarView;

/**
 * This interface represents a high-level command for user interactions with a {@link CalendarModel}
 * model. Each command executes a particular set of operations within the controller.
 */
public interface CalendarModelCommand {
  /**
   * Executes this command using the given {@link CalendarModel} model. Throws an
   * {@link InvalidCommandException} if the input provided for the command is invalid.
   *
   * @param model the model to execute the command on
   * @param view the view to pass model output to
   * @throws InvalidCommandException if the command input is invalid
   */
  void execute(CalendarModel model, CalendarView view) throws InvalidCommandException;
}
