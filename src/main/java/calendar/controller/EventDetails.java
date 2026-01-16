package calendar.controller;

import calendar.model.Event;
import calendar.model.SimpleEvent;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Objects;

/**
 * This class represents a parameter object used to pass information from selectors and text inputs
 * in the view to the controller, which can use this object to extract the necessary details for
 * processing user requests related to calendar events.
 */
public class EventDetails {
  public final Event event;
  public final boolean allDay;
  public final String weekdays;
  public final int numRepeats;
  public final LocalDate untilDate;
  public final String calendarName;
  public final EditType editType;

  /**
   * Returns a new EventDetailsBuilder used to customize the fields of an EventDetails object
   * before building it as an immutable object.
   *
   * @return the builder instance
   */
  public static EventDetailsBuilder getBuilder() {
    return new EventDetailsBuilder();
  }

  private EventDetails(
      Event event,
      boolean allDay,
      String weekdays,
      int numRepeats,
      LocalDate untilDate,
      String calendarName,
      EditType editType
  ) throws IllegalArgumentException {
    Objects.requireNonNull(event);

    if (event.getSubject().isEmpty()) {
      throw new IllegalArgumentException("Event subject cannot be empty");
    }

    if (weekdays != null) {
      if ((numRepeats <= 0 && untilDate == null) || (numRepeats > 0 && untilDate != null)) {
        throw new IllegalArgumentException("Event repeat specifications invalid");
      }
    } else if (numRepeats > 0 || untilDate != null) {
      throw new IllegalArgumentException("Event repeat specifications invalid");
    }

    if (weekdays != null && weekdays.isEmpty()) {
      throw new IllegalArgumentException("Weekdays must either be null or non-empty");
    }

    if (allDay) {
      LocalTime newStart = LocalTime.parse("08:00");
      LocalTime newEnd = LocalTime.parse("17:00");

      event = SimpleEvent.getSimpleEventBuilder()
          .subject(event.getSubject())
          .start(LocalDateTime.of(event.getStartDateTime().toLocalDate(), newStart))
          .end(LocalDateTime.of(event.getEndDateTime().toLocalDate(), newEnd))
          .description(event.getDescription())
          .location(event.getLocation())
          .status(event.getStatus())
          .build();
    }

    this.event = event;
    this.allDay = allDay;
    this.weekdays = weekdays;
    this.numRepeats = numRepeats;
    this.untilDate = untilDate;
    this.calendarName = calendarName;
    this.editType = editType;
  }

  /**
   * This class acts as a builder for an EventDetails object, allowing creation of immutable
   * instances while retaining customizability.
   */
  public static class EventDetailsBuilder {
    private Event event;
    private boolean allDay;
    private String weekdays;
    private int numRepeats;
    private LocalDate untilDate;
    private String calendarName;
    private EditType editType;

    private EventDetailsBuilder() {
      this.event = null;
      this.allDay = false;
      this.weekdays = null;
      this.numRepeats = 0;
      this.untilDate = null;
      this.calendarName = null;
      this.editType = null;
    }

    /**
     * Sets the event instance for this builder.
     *
     * @param event the event to include in the event details
     * @return the builder instance
     */
    public EventDetailsBuilder event(Event event) {
      this.event = event;
      return this;
    }

    /**
     * Sets the "all day" status of this event for this builder.
     *
     * @param allDay the "all day" status of the event
     * @return the builder instance
     */
    public EventDetailsBuilder allDay(boolean allDay) {
      this.allDay = allDay;
      return this;
    }

    /**
     * Sets the weekdays string for the event details of this builder.
     *
     * @param weekdays the string of weekdays for the repeating event
     * @return the builder instance
     */
    public EventDetailsBuilder weekdays(String weekdays) {
      this.weekdays = weekdays;
      return this;
    }

    /**
     * Sets the number of times to repeat the event of this builder.
     *
     * @param numRepeats the total number of event occurrences
     * @return the builder instance
     */
    public EventDetailsBuilder numRepeats(int numRepeats) {
      this.numRepeats = numRepeats;
      return this;
    }

    /**
     * Sets the date on which to stop repeating the event (inclusive) for this builder.
     *
     * @param untilDate the (inclusive) date on which to stop repeating the event
     * @return the builder instance
     */
    public EventDetailsBuilder untilDate(LocalDate untilDate) {
      this.untilDate = untilDate;
      return this;
    }

    /**
     * Sets the name of the calendar to which the event for this builder belongs.
     *
     * @param calendarName the name of the calendar
     * @return the builder instance
     */
    public EventDetailsBuilder calendarName(String calendarName) {
      this.calendarName = calendarName;
      return this;
    }

    /**
     * Sets the edit type for editions to the event for which this builder belongs.
     *
     * @param editType the edit type
     * @return the builder instance
     */
    public EventDetailsBuilder editType(EditType editType) {
      this.editType = editType;
      return this;
    }

    /**
     * Builds and returns an immutable EventDetails instance from the details supplied by this
     * builder object.
     *
     * @return the immutable EventDetails instance
     */
    public EventDetails build() {
      return new EventDetails(
          event,
          allDay,
          weekdays,
          numRepeats,
          untilDate,
          calendarName,
          editType
      );
    }
  }
}
