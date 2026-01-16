import calendar.controller.CalendarController;
import calendar.controller.SimpleController;
import calendar.model.Calendar;
import calendar.view.CalendarView;
import mock.MockCalendar;
import mock.MockView;

/**
 * This class represents the tests for the {@link SimpleController} class and extends the
 * {@link ControllerTest} abstract test class. Thus, it inherits each test common to all
 * implementations of {@link CalendarController}.
 */
public class SimpleControllerTest extends ControllerTest {
  @Override
  protected CalendarController getController(Readable in) {
    Calendar mockCalendar = new MockCalendar(log, uniqueString, uniqueEventList);
    CalendarView view = new MockView(log);

    return new SimpleController(in, mockCalendar, view);
  }
}
