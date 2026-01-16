package calendar.controller;

import calendar.model.Calendar;
import calendar.view.CalendarView;

/**
 * This interface represents the behaviors offered by a synchronous MVC controller for a calendar
 * application. The controller uses a model that uses the {@link Calendar} interface and takes
 * input from any source that implements the {@link Readable} interface and provides output from
 * the model to an instance of{@link CalendarView}.
 *
 * <p>(list of acceptable commands)</p>
 */
public interface CalendarController {
  /**
   * Initializes this synchronous controller to start taking input from the user.
   */
  void go();
}
