/**
 * This class extends {@link CalendarEndToEndTest} and represents the tests for a calendar
 * application using a GUI view.
 */
public class CalendarGuiEndToEndTest extends CalendarEndToEndTest {
  @Override
  protected void runMain(String[] args) {
    CalendarRunner.main(args);
  }

  @Override
  public void setUp() {
    super.setUp();

    input += "create calendar --name testCalendar --timezone America/New_York\n"
        + "use calendar --name testCalendar\n";
  }

  @Override
  public void testNoArguments() {
  }
}
