package calendar.controller;

import calendar.model.AbstractEventBuilder;
import calendar.model.CalendarModel;
import calendar.model.Event;
import calendar.model.EventProperty;
import calendar.model.SimpleEvent;
import calendar.model.TimeZoneCalendar;
import calendar.view.CalendarGraphicsView;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.YearMonth;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TimeZone;
import java.util.function.BiFunction;
import java.util.function.Function;

/**
 * This class implements the {@link Features} interface and implements all the feature behaviors
 * of the calendar application associated with requests a user can make by interacting with a
 * {@link CalendarGraphicsView}. This class is an extension of the controller, handling all
 * necessary communication between the view and the model to update the model state and present
 * information to the user.
 */
public class FeaturesImpl implements Features {
  private final CalendarModel model;
  private final CalendarGraphicsView view;
  private final Map<EventProperty, Function<Event, String>> propertyGetters;
  private final Map<EventProperty, BiFunction<AbstractEventBuilder, String, AbstractEventBuilder>>
      editMap;

  /**
   * Constructs a new FeaturesImpl object with the given model and view.
   *
   * @param model the model for updating/accessing the state of the application
   * @param view the view for presenting information to the user
   */
  public FeaturesImpl(CalendarModel model, CalendarGraphicsView view) {
    this.model = model;
    this.view = view;

    this.propertyGetters = new HashMap<>();
    propertyGetters.put(EventProperty.SUBJECT, Event::getSubject);
    propertyGetters.put(EventProperty.START, (event) -> event.getStartDateTime().toString());
    propertyGetters.put(EventProperty.END, (event) -> event.getEndDateTime().toString());
    propertyGetters.put(EventProperty.DESCRIPTION, Event::getDescription);
    propertyGetters.put(EventProperty.LOCATION, Event::getLocation);
    propertyGetters.put(EventProperty.STATUS, Event::getStatus);

    editMap = AbstractEventBuilder.getEditMap();
  }

  @Override
  public void createCalendar(String calendarName, TimeZone timeZone) {
    try {
      model.addCalendar(calendarName, timeZone);
      view.addCalendar(calendarName, timeZone);
    } catch (IllegalArgumentException e) {
      view.displayErrorMessage(e.getMessage());
    }
  }

  @Override
  public void renameCalendar(String oldName, String newName) {
    try {
      model.renameCalendar(oldName, newName);
      view.renameCalendar(oldName, newName);
    } catch (IllegalArgumentException e) {
      view.displayErrorMessage(e.getMessage());
    }
  }

  @Override
  public void changeCalendarTimeZone(String calendarName, TimeZone timeZone) {
    try {
      model.changeTimeZone(calendarName, timeZone);
      view.changeTimeZone(calendarName, timeZone);
    } catch (IllegalArgumentException e) {
      view.displayErrorMessage(e.getMessage());
    }
  }

  @Override
  public void selectCalendar(String calendarName) {
    try {
      model.setActive(calendarName);
      displayMonth(YearMonth.now());
    } catch (IllegalArgumentException e) {
      view.displayErrorMessage(e.getMessage());
    }
  }

  @Override
  public void createEvent(EventDetails eventDetails) {
    try {
      String calendarName = eventDetails.calendarName;
      selectCalendar(calendarName);
      TimeZoneCalendar calendar = model.getActiveCalendar();
      if (eventDetails.numRepeats > 0) {
        calendar.createSeries(eventDetails.event, eventDetails.weekdays, eventDetails.numRepeats);
      } else if (eventDetails.untilDate != null) {
        calendar.createSeries(eventDetails.event, eventDetails.weekdays, eventDetails.untilDate);
      } else {
        calendar.createEvent(eventDetails.event);
      }

      LocalDate startDate = eventDetails.event.getStartDateTime().toLocalDate();
      YearMonth current = YearMonth.of(startDate.getYear(), startDate.getMonth());
      displayMonth(current);
    } catch (IllegalArgumentException e) {
      view.displayErrorMessage(e.getMessage());
    }
  }

  @Override
  public void editEvent(Event originalEvent, Event newEvent, EditType editType) {
    try {
      TimeZoneCalendar calendar = model.getActiveCalendar();

      for (EventProperty property : EventProperty.values()) {
        Function<Event, String> getter = propertyGetters.get(property);

        String originalValue = getter.apply(originalEvent);
        String newValue = getter.apply(newEvent);

        if (!originalValue.equals(newValue)) {
          if (editType == EditType.THIS_EVENT) {
            calendar.editEvent(property, originalEvent, newValue);
          } else if (editType == EditType.THIS_AND_SUBSEQUENT) {
            calendar.editEvents(property, originalEvent, newValue);
          } else {
            calendar.editSeries(property, originalEvent, newValue);
          }

          originalEvent = updateOriginalEvent(property, originalEvent, newValue);
        }
      }

      LocalDate startDate = originalEvent.getStartDateTime().toLocalDate();
      YearMonth current = YearMonth.of(startDate.getYear(), startDate.getMonth());
      displayMonth(current);
    } catch (IllegalArgumentException e) {
      view.displayErrorMessage(e.getMessage());
    }
  }

  @Override
  public void displayMonth(YearMonth yearMonth) {
    try {
      TimeZoneCalendar calendar = model.getActiveCalendar();
      LocalDateTime start = LocalDateTime.of(yearMonth.atDay(1), LocalTime.parse("00:00"));
      LocalDateTime end = LocalDateTime.of(yearMonth.atEndOfMonth(), LocalTime.parse("23:59"));
      List<Event> events = calendar.getEvents(start, end);
      view.displayEventsCompact(events);
    } catch (NullPointerException e) {
      view.displayErrorMessage("Cannot display month -- no active calendar set");
    }
  }

  private Event updateOriginalEvent(EventProperty property, Event original, String newValue) {
    AbstractEventBuilder eventBuilder = SimpleEvent.getSimpleEventBuilder()
        .subject(original.getSubject())
        .start(original.getStartDateTime())
        .end(original.getEndDateTime())
        .description(original.getDescription())
        .location(original.getLocation())
        .status(original.getStatus());

    BiFunction<AbstractEventBuilder, String, AbstractEventBuilder> func = editMap.get(property);

    eventBuilder = func.apply(eventBuilder, newValue);
    return eventBuilder.build();
  }
}
