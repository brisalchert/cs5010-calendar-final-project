import calendar.view.CalendarView;
import calendar.view.ConsoleView;

/**
 * This class represents the tests for the {@link ConsoleView} class and extends the
 * {@link ViewTest} abstract test class. Thus, it inherits each test common to all
 * implementations of {@link CalendarView '}.
 */
public class ConsoleViewTest extends ViewTest {
  @Override
  protected CalendarView getView() {
    return new ConsoleView();
  }
}
