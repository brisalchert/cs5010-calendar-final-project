package calendar.model;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZonedDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TimeZone;

/**
 * This class implements the {@link CalendarModel} interface and represents an MVC model for a
 * calendar application supporting multiple calendars with potentially different time zones.
 * Calendars in this model must have a unique name and can be renamed to any currently unused name.
 * When copying events from one calendar to another, the dates and times of the events are
 * converted into the new calendar's time zone.
 */
public class TimeZoneCalendarModel implements CalendarModel {
  private final Map<String, TimeZoneCalendar> calendarMap;
  private TimeZoneCalendar activeCalendar;

  /**
   * Constructs a new TimeZoneCalendarModel with an initially empty calendar map and no active
   * calendar.
   */
  public TimeZoneCalendarModel() {
    this.calendarMap = new HashMap<>();
    this.activeCalendar = null;
  }

  @Override
  public void setActive(String calendarName) throws IllegalArgumentException {
    if (!calendarExists(calendarName)) {
      throw new IllegalArgumentException(
          "Calendar with name '" + calendarName + "' does not exist"
      );
    }

    this.activeCalendar = calendarMap.get(calendarName);
  }

  @Override
  public TimeZoneCalendar getActiveCalendar() {
    return this.activeCalendar;
  }

  @Override
  public void addCalendar(String calendarName, TimeZone timeZone) throws IllegalArgumentException {
    if (calendarExists(calendarName)) {
      throw new IllegalArgumentException(
          "Calendar with name '" + calendarName + "' already exists"
      );
    }

    calendarMap.put(calendarName, new TimeZoneCalendarImpl(calendarName, timeZone));
  }

  @Override
  public void renameCalendar(String oldName, String newName) throws IllegalArgumentException {
    if (!calendarExists(oldName)) {
      throw new IllegalArgumentException("Calendar with name '" + oldName + "' does not exist");
    }

    if (calendarExists(newName)) {
      throw new IllegalArgumentException("Calendar with name '" + newName + "' already exists");
    }

    TimeZoneCalendar calendar = calendarMap.remove(oldName);
    calendar.setName(newName);
    calendarMap.put(newName, calendar);
  }

  @Override
  public void changeTimeZone(String calendarName, TimeZone timeZone)
      throws IllegalArgumentException {
    if (!calendarExists(calendarName)) {
      throw new IllegalArgumentException(
          "Calendar with name '" + calendarName + "' does not exist"
      );
    }

    calendarMap.get(calendarName).setTimeZone(timeZone);
  }

  @Override
  public void copyEvent(String subject, LocalDateTime from, String destName, LocalDateTime to)
      throws IllegalArgumentException {
    if (!calendarExists(destName)) {
      throw new IllegalArgumentException("Calendar with name '" + destName + "' does not exist");
    }

    TimeZoneCalendar destCalendar = calendarMap.get(destName);
    Event target = getTargetEvent(subject, from);

    if (target == null) {
      throw new IllegalArgumentException("Event with subject '" + subject + "' does not exist");
    }

    Duration diff = Duration.between(target.getStartDateTime(), target.getEndDateTime());

    Event destEvent = SimpleEvent.getSimpleEventBuilder()
        .subject(target.getSubject())
        .start(to)
        .end(to.plus(diff))
        .build();

    destCalendar.createEvent(destEvent);
  }

  private Event getTargetEvent(String subject, LocalDateTime from) {
    List<Event> eventsOnDay = activeCalendar.getEvents(from.toLocalDate());

    Event target = null;
    for (Event event : eventsOnDay) {
      if (subject.equals(event.getSubject()) && from.equals(event.getStartDateTime())) {
        target = event;
      }
    }

    return target;
  }

  @Override
  public int copyEventsOn(LocalDate from, String destName, LocalDate to)
      throws IllegalArgumentException {

    if (!calendarExists(destName)) {
      throw new IllegalArgumentException("Calendar with name '" + destName + "' does not exist");
    }

    TimeZoneCalendar destCalendar = calendarMap.get(destName);
    List<Event> eventsOnDay = activeCalendar.getEvents(from);

    return copyHelper(eventsOnDay, from, destCalendar, to);
  }

  @Override
  public int copyEventsBetween(LocalDate start, LocalDate end, String destName, LocalDate to)
      throws IllegalArgumentException {
    if (end.isBefore(start)) {
      throw new IllegalArgumentException("End date of interval cannot be before the start date");
    }

    if (!calendarExists(destName)) {
      throw new IllegalArgumentException("Calendar with name '" + destName + "' does not exist");
    }

    TimeZoneCalendar destCalendar = calendarMap.get(destName);
    LocalDateTime startDateTime = start.atStartOfDay();
    LocalDateTime endDateTime = end.plusDays(1).atStartOfDay().minusSeconds(1);
    List<Event> eventsOnDay = activeCalendar.getEvents(startDateTime, endDateTime);

    return copyHelper(eventsOnDay, start, destCalendar, to);
  }

  private int copyHelper(List<Event> eventList, LocalDate from,
                         TimeZoneCalendar dest, LocalDate to) {
    List<Event> convertedEvents = convertEventTimes(eventList, from, dest, to);

    for (Event event : convertedEvents) {
      if (dest.eventExists(event)) {
        throw new IllegalArgumentException(
            "Cannot perform copy -- operation creates duplicate event"
        );
      }
    }

    for (Event event : convertedEvents) {
      dest.createEvent(event);
    }

    return convertedEvents.size();
  }

  private List<Event> convertEventTimes(List<Event> eventList, LocalDate from,
                                        TimeZoneCalendar dest, LocalDate to) {
    List<Event> resultList = new ArrayList<>();

    for (Event event : eventList) {
      Duration difference = getDateTimeDifference(event, dest, from, to);

      Event newEvent = SimpleEvent.getSimpleEventBuilder()
          .subject(event.getSubject())
          .start(event.getStartDateTime().plus(difference))
          .end(event.getEndDateTime().plus(difference))
          .build();

      resultList.add(newEvent);
    }

    return resultList;
  }

  private boolean calendarExists(String calendarName) {
    return calendarMap.containsKey(calendarName);
  }

  private Duration getDateTimeDifference(Event event, TimeZoneCalendar dest,
                                         LocalDate from, LocalDate to) {
    ZonedDateTime fromZonedDateTime = event.getStartDateTime()
        .atZone(activeCalendar.getTimeZone().toZoneId());
    ZonedDateTime toZonedDateTime = event.getStartDateTime()
        .atZone(dest.getTimeZone().toZoneId());

    Duration timeZoneDiff = Duration.between(toZonedDateTime, fromZonedDateTime);
    long daysBetween = ChronoUnit.DAYS.between(from, to);

    return timeZoneDiff.plusDays(daysBetween);
  }
}
