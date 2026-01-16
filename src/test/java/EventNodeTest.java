import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;

import calendar.model.Event;
import calendar.model.EventNode;
import calendar.model.SimpleEvent;
import java.time.LocalDateTime;
import org.junit.Before;
import org.junit.Test;

/**
 * This class represents the tests for the {@link EventNode} class, ensuring its equality and
 * hashcode methods work properly.
 */
public class EventNodeTest {
  private EventNode eventNode1;
  private EventNode eventNode2;
  private EventNode eventNode3;

  /**
   * Set up several event nodes before each test.
   */
  @Before
  public void setUp() {
    Event event1 = SimpleEvent.getSimpleEventBuilder()
        .subject("subject1")
        .start(LocalDateTime.of(2026, 3, 15, 8, 0))
        .end(LocalDateTime.of(2026, 3, 15, 12, 0))
        .build();

    Event event2 = SimpleEvent.getSimpleEventBuilder()
        .subject("subject1")
        .start(LocalDateTime.of(2026, 3, 15, 10, 0))
        .end(LocalDateTime.of(2026, 3, 16, 12, 0))
        .build();

    Event event3 = SimpleEvent.getSimpleEventBuilder()
        .subject("subject1")
        .start(LocalDateTime.of(2026, 3, 15, 8, 0))
        .end(LocalDateTime.of(2026, 3, 15, 12, 0))
        .description("description")
        .build();

    eventNode1 = new EventNode(event1);
    eventNode2 = new EventNode(event2);
    eventNode3 = new EventNode(event3);
  }

  @Test
  public void testEventNodesEqual() {
    assertEquals(eventNode1, eventNode3);
    assertNotEquals(eventNode1, eventNode2);
    assertNotEquals(eventNode2, eventNode3);
    assertEquals(eventNode1, eventNode3);
    assertNotEquals(eventNode1, new Object());
    assertEquals(eventNode1, eventNode1);
  }

  @Test
  public void testEventNodeHashCodesEqual() {
    assertEquals(eventNode1.hashCode(), eventNode3.hashCode());
    assertNotEquals(eventNode1.hashCode(), eventNode2.hashCode());
    assertNotEquals(eventNode2.hashCode(), eventNode3.hashCode());
  }
}
