package calendar.controller;

import calendar.model.CalendarModel;
import calendar.view.CalendarGraphicsView;

/**
 * This class implements the {@link CalendarController} interface and represents an event-driven
 * controller for a calendar application with a GUI for interacting with the user. The controller
 * uses a Features object to remain decoupled from the view while providing event-driven
 * functionality for updating the model and the view.
 */
public class CalendarGuiController implements CalendarController {
  private final CalendarModel model;
  private final CalendarGraphicsView view;

  /**
   * Constructs a new CalendarGuiController object with the given model and view.
   *
   * @param model the model for updating/accessing the state of the application
   * @param view the view for presenting information to the user
   */
  public CalendarGuiController(CalendarModel model, CalendarGraphicsView view) {
    this.model = model;
    this.view = view;
  }

  @Override
  public void go() {
    view.addFeatures(new FeaturesImpl(model, view));
  }
}
