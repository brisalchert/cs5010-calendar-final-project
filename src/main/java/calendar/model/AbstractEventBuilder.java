package calendar.model;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.function.BiFunction;

/**
 * This class represents an abstract builder for {@link Event} objects, allowing them to be
 * customized while retaining immutability once initialized.
 */
public abstract class AbstractEventBuilder {
  protected String subject;
  protected LocalDateTime start;
  protected LocalDateTime end;
  protected String description;
  protected String location;
  protected String status;

  /**
   * Constructs a new event builder object with default values for each field.
   */
  protected AbstractEventBuilder() {
    this.subject = "";
    this.start = null;
    this.end = null;
    this.description = "";
    this.location = "";
    this.status = "";
  }

  /**
   * Sets the subject field for this event builder.
   *
   * @param subject the subject string for the event being built
   * @return the builder instance
   */
  public AbstractEventBuilder subject(String subject) {
    this.subject = subject;
    return returnBuilder();
  }

  /**
   * Sets the start date/time field for this event builder.
   *
   * @param start the LocalDateTime for the start of the event being built
   * @return the builder instance
   */
  public AbstractEventBuilder start(LocalDateTime start) {
    this.start = start;
    return returnBuilder();
  }

  /**
   * Sets the end date/time field for this event builder.
   *
   * @param end the LocalDateTime for the end of the event being built
   * @return the builder instance
   */
  public AbstractEventBuilder end(LocalDateTime end) {
    this.end = end;
    return returnBuilder();
  }

  /**
   * Sets the description field for this event builder.
   *
   * @param description the description string for the event being built
   * @return the builder instance
   */
  public AbstractEventBuilder description(String description) {
    this.description = description;
    return returnBuilder();
  }

  /**
   * Sets the location field for this event builder.
   *
   * @param location the location string for the event being built
   * @return the builder instance
   */
  public AbstractEventBuilder location(String location) {
    this.location = location;
    return returnBuilder();
  }

  /**
   * Sets the status field for this event builder.
   *
   * @param status the status string for the event being built
   * @return the builder instance
   */
  public AbstractEventBuilder status(String status) {
    this.status = status;
    return returnBuilder();
  }

  /**
   * Constructs and returns a new event object using the fields set for this builder.
   *
   * @return the newly-constructed event
   */
  public abstract Event build();

  /**
   * Returns the instance of this event builder.
   *
   * @return the instance of the builder
   */
  protected abstract AbstractEventBuilder returnBuilder();

  /**
   * Returns a map of {@link EventProperty} to an AbstractEventBuilder function that allows for
   * dynamic property edition mapping.
   *
   * @return the edit map
   */
  public static Map<EventProperty,
      BiFunction<AbstractEventBuilder, String, AbstractEventBuilder>> getEditMap() {
    Map<EventProperty, BiFunction<AbstractEventBuilder, String, AbstractEventBuilder>> editMap
        = new HashMap<>();

    editMap.put(EventProperty.SUBJECT, AbstractEventBuilder::subject);
    editMap.put(
        EventProperty.START,
        (builder, value) -> builder.start(LocalDateTime.parse(value))
    );
    editMap.put(
        EventProperty.END,
        (builder, value) -> builder.end(LocalDateTime.parse(value))
    );
    editMap.put(EventProperty.DESCRIPTION, AbstractEventBuilder::description);
    editMap.put(EventProperty.LOCATION, AbstractEventBuilder::location);
    editMap.put(EventProperty.STATUS, AbstractEventBuilder::status);

    return editMap;
  }
}
