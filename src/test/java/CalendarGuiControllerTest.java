import static org.junit.Assert.assertEquals;

import calendar.controller.CalendarController;
import calendar.controller.CalendarGuiController;
import calendar.model.CalendarModel;
import calendar.model.TimeZoneCalendar;
import calendar.model.TimeZoneCalendarImpl;
import calendar.view.CalendarGraphicsView;
import java.util.TimeZone;
import mock.MockCalendarModel;
import mock.MockGraphicsView;
import org.junit.Before;
import org.junit.Test;

/**
 * This class represents the tests for {@link CalendarGuiController}, using a mock view and model
 * to ensure that it functions as expected in isolation.
 */
public class CalendarGuiControllerTest {
  private StringBuilder log;
  private CalendarModel model;
  private CalendarGraphicsView view;

  /**
   * Sets up the mock model and mock view before each test.
   */
  @Before
  public void setUp() {
    log = new StringBuilder();
    int uniqueInt = 48182;
    TimeZoneCalendar uniqueCalendar = new TimeZoneCalendarImpl(
        "testCalendar",
        TimeZone.getTimeZone("America/New_York")
    );

    model = new MockCalendarModel(log, uniqueInt, uniqueCalendar);
    view = new MockGraphicsView(log);
  }



  @Test
  public void testControllerGo() {
    CalendarController controller = new CalendarGuiController(model, view);
    controller.go();

    String expected = "Input: addFeatures()\n";
    assertEquals(expected, log.toString());
  }
}
