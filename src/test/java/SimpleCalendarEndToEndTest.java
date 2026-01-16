/**
 * This class extends {@link CalendarEndToEndTest} and represents the tests for the calendar
 * application that uses a single calendar as its model.
 */
public class SimpleCalendarEndToEndTest extends CalendarEndToEndTest {

  @Override
  protected void runMain(String[] args) {
    SimpleCalendarRunner.main(args);
  }
}
