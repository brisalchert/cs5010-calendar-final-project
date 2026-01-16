package calendar.model;

import java.time.LocalDateTime;

/**
 * This interface represents an event as it appears in a calendar. Events are required to have a
 * subject as well as a start date and time. They may also have an end date and time, a
 * description, a location (physical or online), and a publicity status (public or private).
 *
 * <p>Events are uniquely identified by their subject and start date/time. This means that two
 * events that have equivalent values for these fields are considered identical.</p>
 *
 * <p>If an event does not have a specified end date/time, it is assumed to be an "all day event"
 * lasting from 8:00 am to 5:00 pm. An event is allowed to span multiple days.</p>
 */
public interface Event {
  /**
   * Returns a string corresponding to the subject of this event.
   *
   * @return the subject of the event
   */
  String getSubject();

  /**
   * Returns a LocalDateTime object corresponding to the starting date and time of this event.
   *
   * @return the starting {@link LocalDateTime} of the event
   */
  LocalDateTime getStartDateTime();

  /**
   * Returns a LocalDateTime object corresponding to the ending date and time of this event.
   *
   * @return the ending {@link LocalDateTime} of the event
   */
  LocalDateTime getEndDateTime();

  /**
   * Returns a string corresponding to the long description of this event, or an empty string
   * if there is no description.
   *
   * @return the description of the event, or an empty string if there is none
   */
  String getDescription();

  /**
   * Returns a string corresponding to the location of this event, or an empty string if there is
   * no location.
   *
   * @return the location of the event, or an empty string if there is none
   */
  String getLocation();

  /**
   * Returns a string corresponding to the publicity status of this event, or an empty string if
   * there is no status.
   *
   * @return the publicity status of the event, or an empty string if there is none
   */
  String getStatus();

  /**
   * Returns a boolean corresponding to whether the given date and time overlaps with this event.
   *
   * @param dateTime the date and time to check for an overlap with
   * @return true if the given date and time falls within this event's duration, false otherwise
   */
  boolean overlaps(LocalDateTime dateTime);

  /**
   * Returns a boolean corresponding to whether the given event conflicts with this event. Events
   * are considered conflicting if their date and time intervals overlap partly or completely.
   *
   * @param other the other event to check for a conflict with
   * @return true if the events conflict, false otherwise
   */
  boolean conflictsWith(Event other);

  /**
   * Constructs and returns a copy of this event object with identical event details.
   *
   * @return the copy of the event
   */
  Event copy();
}
