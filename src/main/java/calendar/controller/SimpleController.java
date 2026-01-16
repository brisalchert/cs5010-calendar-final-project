package calendar.controller;

import calendar.controller.commands.CalendarCommand;
import calendar.controller.commands.CreateSimpleModel;
import calendar.controller.commands.EditSimpleModel;
import calendar.controller.commands.Export;
import calendar.controller.commands.InvalidCommandException;
import calendar.controller.commands.Print;
import calendar.controller.commands.Show;
import calendar.model.Calendar;
import calendar.view.CalendarView;
import java.util.HashMap;
import java.util.Map;
import java.util.Scanner;
import java.util.function.Function;

/**
 * This class extends {@link AbstractCalendarController} and represents a synchronous controller
 * for a calendar application supporting a single calendar. User input should adhere to the command
 * syntax outlined in the README for the application as well as the specifications in the
 * model interface.
 */
public class SimpleController extends AbstractCalendarController {
  private final Calendar model;
  private final CalendarView view;
  private final Map<String, Function<Scanner, CalendarCommand>> commands
      = new HashMap<>() {{
          put("create", CreateSimpleModel::new);
          put("edit", EditSimpleModel::new);
          put("print", Print::new);
          put("show", Show::new);
          put("export", Export::new);
        }};

  /**
   * Constructs a SimpleController object with the given input, model, and view.
   *
   * @param in the input for the user to enter commands
   * @param model the model for managing the state of the calendar
   * @param view the view for presenting the calendar to the user
   */
  public SimpleController(Readable in, Calendar model, CalendarView view) {
    super(in);

    this.model = model;
    this.view = view;
  }

  @Override
  protected void processCommand(Scanner scanner, String input) {
    try {
      Function<Scanner, CalendarCommand> init = commands.get(input);

      if (init == null) {
        throw new InvalidCommandException("Error: Unrecognized command entered");
      }

      CalendarCommand command = init.apply(scanner);
      command.execute(model, view);
    } catch (InvalidCommandException e) {
      processError(e);
    }

    if (!input.equals("create") && scanner.hasNextLine()) {
      scanner.nextLine();
    }
  }

  private void processError(InvalidCommandException error) {
    view.displayErrorMessage(error.getMessage());
  }
}
