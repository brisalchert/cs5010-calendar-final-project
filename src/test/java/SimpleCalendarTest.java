import calendar.model.Calendar;
import calendar.model.SimpleCalendar;

/**
 * This class extends {@link CalendarTest} and represents the tests for the {@link SimpleCalendar}
 * class.
 */
public class SimpleCalendarTest extends CalendarTest {

  @Override
  protected Calendar getCalendar(String name) {
    return new SimpleCalendar(name);
  }
}
