package calendar.controller;

import calendar.controller.commands.CalendarModelCommand;
import calendar.controller.commands.Copy;
import calendar.controller.commands.Create;
import calendar.controller.commands.EditCalendar;
import calendar.controller.commands.ExportTimeZone;
import calendar.controller.commands.InvalidCommandException;
import calendar.controller.commands.Print;
import calendar.controller.commands.Show;
import calendar.controller.commands.Use;
import calendar.model.CalendarModel;
import calendar.view.TimeZoneCalendarView;
import java.util.HashMap;
import java.util.Map;
import java.util.Scanner;
import java.util.function.Function;

/**
 * This class extends {@link AbstractCalendarController} and represents a synchronous
 * controller for a calendar application using an instance of {@link CalendarModel} as its model.
 * The controller supports commands for managing multiple calendars with potentially different
 * time zones.
 */
public class TimeZoneCalendarController extends AbstractCalendarController {
  private final CalendarModel model;
  private final TimeZoneCalendarView view;
  private final Map<String, Function<Scanner, CalendarModelCommand>> modelCommands
      = new HashMap<>() {{
          put("create", Create::new);
          put("edit", EditCalendar::new);
          put("use", Use::new);
          put("copy", Copy::new);
          put("print", s -> (model, view)
              -> new Print(s).execute(model.getActiveCalendar(), view));
          put("show", s -> (model, view)
              -> new Show(s).execute(model.getActiveCalendar(), view));
          put("export", ExportTimeZone::new);
        }};

  /**
   * Constructs a new TimeZoneCalendarController with the given input, model, and view.
   *
   * @param in    the input for the user to enter commands
   * @param model the model for managing the state of the calendar application
   * @param view  the view for presenting application information to the user
   */
  public TimeZoneCalendarController(Readable in, CalendarModel model, TimeZoneCalendarView view) {
    super(in);

    this.model = model;
    this.view = view;
  }

  @Override
  protected void processCommand(Scanner scanner, String input) {
    try {
      Function<Scanner, CalendarModelCommand> init = modelCommands.get(input);

      if (init == null) {
        throw new InvalidCommandException("Error: Unrecognized command entered");
      }

      CalendarModelCommand command = init.apply(scanner);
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
