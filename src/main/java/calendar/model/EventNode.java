package calendar.model;

/**
 * This class represents an event node in a series of events, which is used
 * by the {@link SimpleCalendar} class for keeping a list
 * of events as values for each calendar day in a hashmap.
 *
 * <p>Each node has a link to its next node and previous node
 * in the series of events, and contains the event the node
 * is supposed to represent.</p>
 */
public class EventNode {
  protected Event event;
  protected EventNode next;
  protected EventNode prev;

  /**
   * Constructor for the node which takes in {@link Event}
   * object as an input and constructs a node containing the
   * event and setting the links to previous and next nodes
   * as null.
   */
  public EventNode(Event event) {
    this.event = event;
    this.next = null;
    this.prev = null;
  }

  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (!(o instanceof EventNode)) {
      return false;
    }
    EventNode that = (EventNode) o;
    return this.event.equals(that.event);
  }

  @Override
  public int hashCode() {
    return event.hashCode();
  }
}
