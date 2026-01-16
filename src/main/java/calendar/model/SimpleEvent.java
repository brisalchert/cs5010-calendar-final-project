package calendar.model;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Objects;

/**
 * Class representing a simple event that implements the {@link Event} interface. SimpleEvents
 * require a subject and a starting date and time to be instantiated. If no ending date/time is
 * provided, the event defaults to an "all day event" with a starting time of 8:00 am and an ending
 * time of 5:00 pm. The other fields of the event such as description, location, and status are
 * optional.
 *
 * <p>SimpleEvent instances cannot be instantiated directly, and must instead be created using a
 * {@link SimpleEventBuilder} obtained through the static method in this class. The builder allows
 * customizing the fields for an event before building and returning an immutable SimpleEvent
 * object.</p>
 *
 * <p>Events are uniquely identified by their subject, starting date, and starting time. Therefore,
 * events that have identical values for these arguments are considered equal.</p>
 *
 * <p>An event overlaps a particular date and time if any part of the event's time interval
 * contains the given date and time. An event conflicts with another event if their time intervals
 * overlap partially or completely.</p>
 */
public class SimpleEvent implements Event {
  private final String subject;
  private final LocalDateTime start;
  private final LocalDateTime end;
  private final String description;
  private final String location;
  private final String status;

  /**
   * Returns a new SimpleEventBuilder to use for customizing and instantiating an immutable
   * SimpleEvent instance.
   *
   * @return a new SimpleEventBuilder
   */
  public static SimpleEventBuilder getSimpleEventBuilder() {
    return new SimpleEventBuilder();
  }

  private SimpleEvent(
      String subject,
      LocalDateTime start,
      LocalDateTime end,
      String description,
      String location,
      String status
  ) {
    this.subject = subject;
    this.start = start;
    this.end = end;
    this.description = description;
    this.location = location;
    this.status = status;
  }

  @Override
  public String getSubject() {
    return this.subject;
  }

  @Override
  public LocalDateTime getStartDateTime() {
    return this.start;
  }

  @Override
  public LocalDateTime getEndDateTime() {
    return this.end;
  }

  @Override
  public String getDescription() {
    return this.description;
  }

  @Override
  public String getLocation() {
    return this.location;
  }

  @Override
  public String getStatus() {
    return this.status;
  }

  @Override
  public boolean overlaps(LocalDateTime dateTime) {
    return overlapsHelper(dateTime);
  }

  @Override
  public boolean conflictsWith(Event other) {
    return overlapsHelper(other.getStartDateTime()) || overlapsHelper(other.getEndDateTime());
  }

  @Override
  public Event copy() {
    return SimpleEvent.getSimpleEventBuilder()
        .subject(subject)
        .start(start)
        .end(end)
        .description(description)
        .location(location)
        .status(status)
        .build();
  }

  @Override
  public boolean equals(Object other) {
    if (this == other) {
      return true;
    }

    if (!(other instanceof Event)) {
      return false;
    }

    Event otherEvent = (Event) other;

    return this.getSubject().equals(otherEvent.getSubject())
        && this.getStartDateTime().equals(otherEvent.getStartDateTime())
        && this.getEndDateTime().equals(otherEvent.getEndDateTime());
  }

  @Override
  public int hashCode() {
    return Objects.hash(this.getSubject(), this.getStartDateTime(), this.getEndDateTime());
  }

  @Override
  public String toString() {
    return "SimpleEvent [subject=" + subject
        + ", start=" + start
        + ", end=" + end
        + ", description=" + description
        + ", location=" + location
        + ", status=" + status + "]";
  }

  private boolean overlapsHelper(LocalDateTime dateTime) {
    if (dateTime.equals(this.start) || dateTime.equals(this.end)) {
      return true;
    }

    return dateTime.isAfter(this.start) && dateTime.isBefore(this.end);
  }

  /**
   * Inner builder class used to customize and build a new immutable SimpleEvent object.
   */
  public static class SimpleEventBuilder extends AbstractEventBuilder {
    private SimpleEventBuilder() {
      super();
    }

    @Override
    public SimpleEvent build() {
      Objects.requireNonNull(start);

      if (end == null) {
        start = LocalDateTime.of(start.toLocalDate(), LocalTime.of(8, 0));
        end = LocalDateTime.of(start.toLocalDate(), LocalTime.of(17, 0));
      }

      return new SimpleEvent(subject, start, end, description, location, status);
    }

    @Override
    protected AbstractEventBuilder returnBuilder() {
      return this;
    }
  }
}
