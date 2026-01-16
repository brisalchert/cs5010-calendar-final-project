import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import calendar.controller.EditType;
import calendar.controller.EventDetails;
import calendar.model.SimpleEvent;
import java.time.LocalDate;
import java.time.LocalDateTime;
import org.junit.Test;

/**
 * This class represents the tests for the {@link EventDetails} class, covering behaviors not
 * tested comprehensively by tests for associated classes.
 */
public class EventDetailsTest {
  @Test
  public void testEventDetailsBuilder() {
    EventDetails details = EventDetails.getBuilder()
        .event(
            SimpleEvent.getSimpleEventBuilder()
                .subject("Subject")
                .start(LocalDateTime.parse("2026-01-01T10:00"))
                .end(LocalDateTime.parse("2026-01-01T12:00"))
                .build()
        )
        .allDay(true)
        .editType(EditType.WHOLE_SERIES)
        .calendarName("testCalendar")
        .weekdays("MWF")
        .untilDate(LocalDate.parse("2026-01-10"))
        .build();

    assertEquals("Subject", details.event.getSubject());
    assertEquals(LocalDateTime.parse("2026-01-01T08:00"), details.event.getStartDateTime());
    assertEquals(LocalDateTime.parse("2026-01-01T17:00"), details.event.getEndDateTime());
    assertTrue(details.allDay);
    assertEquals(EditType.WHOLE_SERIES, details.editType);
    assertEquals("testCalendar", details.calendarName);
    assertEquals("MWF", details.weekdays);
    assertEquals(LocalDate.parse("2026-01-10"), details.untilDate);
  }

  @Test(expected = IllegalArgumentException.class)
  public void testEventDetailsSubjectInvalid() {
    EventDetails.getBuilder()
        .event(
            SimpleEvent.getSimpleEventBuilder()
                .subject("")
                .start(LocalDateTime.parse("2026-01-01T10:00"))
                .end(LocalDateTime.parse("2026-01-01T12:00"))
                .build()
        )
        .allDay(true)
        .editType(EditType.WHOLE_SERIES)
        .calendarName("testCalendar")
        .weekdays("MWF")
        .untilDate(LocalDate.parse("2026-01-10"))
        .build();
  }

  @Test(expected = IllegalArgumentException.class)
  public void testEventDetailsWeekdaysNoRepeatSpecifier() {
    EventDetails.getBuilder()
        .event(
            SimpleEvent.getSimpleEventBuilder()
                .subject("Subject")
                .start(LocalDateTime.parse("2026-01-01T10:00"))
                .end(LocalDateTime.parse("2026-01-01T12:00"))
                .build()
        )
        .allDay(true)
        .editType(EditType.WHOLE_SERIES)
        .calendarName("testCalendar")
        .weekdays("MWF")
        .build();
  }

  @Test(expected = IllegalArgumentException.class)
  public void testEventDetailsBothRepeatSpecifiers() {
    EventDetails.getBuilder()
        .event(
            SimpleEvent.getSimpleEventBuilder()
                .subject("Subject")
                .start(LocalDateTime.parse("2026-01-01T10:00"))
                .end(LocalDateTime.parse("2026-01-01T12:00"))
                .build()
        )
        .allDay(true)
        .editType(EditType.WHOLE_SERIES)
        .calendarName("testCalendar")
        .weekdays("MWF")
        .untilDate(LocalDate.parse("2026-01-10"))
        .numRepeats(5)
        .build();
  }

  @Test(expected = IllegalArgumentException.class)
  public void testEventDetailsNumRepeatsNoWeekdays() {
    EventDetails.getBuilder()
        .event(
            SimpleEvent.getSimpleEventBuilder()
                .subject("Subject")
                .start(LocalDateTime.parse("2026-01-01T10:00"))
                .end(LocalDateTime.parse("2026-01-01T12:00"))
                .build()
        )
        .allDay(true)
        .editType(EditType.WHOLE_SERIES)
        .calendarName("testCalendar")
        .numRepeats(5)
        .build();
  }

  @Test(expected = IllegalArgumentException.class)
  public void testEventDetailsUntilNoWeekdays() {
    EventDetails.getBuilder()
        .event(
            SimpleEvent.getSimpleEventBuilder()
                .subject("Subject")
                .start(LocalDateTime.parse("2026-01-01T10:00"))
                .end(LocalDateTime.parse("2026-01-01T12:00"))
                .build()
        )
        .allDay(true)
        .editType(EditType.WHOLE_SERIES)
        .calendarName("testCalendar")
        .untilDate(LocalDate.parse("2026-01-10"))
        .build();
  }

  @Test(expected = IllegalArgumentException.class)
  public void testEventDetailsWeekdaysEmpty() {
    EventDetails.getBuilder()
        .event(
            SimpleEvent.getSimpleEventBuilder()
                .subject("Subject")
                .start(LocalDateTime.parse("2026-01-01T10:00"))
                .end(LocalDateTime.parse("2026-01-01T12:00"))
                .build()
        )
        .allDay(true)
        .editType(EditType.WHOLE_SERIES)
        .calendarName("testCalendar")
        .weekdays("")
        .untilDate(LocalDate.parse("2026-01-10"))
        .build();
  }
}
