package calendar.view.components;

import calendar.controller.EventDetails;
import calendar.model.Event;
import java.util.Collections;
import java.util.function.BiConsumer;
import javax.swing.JOptionPane;

/**
 * This class extends {@link AbstractEventDialog} and acts as a wrapper JDialog for an
 * {@link EventEditPanel}, which sets up the panel for editing an event (rather than creating a
 * new one).
 */
public class EventEditDialog extends AbstractEventDialog {
  private final EventEditPanel editPanel;
  private final Event event;
  private final BiConsumer<Event, EventDetails> editConsumer;

  /**
   * Constructs a new EventEditDialog with the given event and the given consumer for applying event
   * edits.
   *
   * @param event the event to edit
   * @param editConsumer the consumer to apply upon submitting edits
   */
  public EventEditDialog(Event event, BiConsumer<Event, EventDetails> editConsumer) {
    super();

    editPanel = new EventEditPanel(
        Collections.emptyList(), event.getStartDateTime().toLocalDate(), false
    );
    editPanel.setEvent(event);
    this.event = event;
    this.editConsumer = editConsumer;

    setUpFrame(editPanel);
  }

  @Override
  protected void submit() {
    try {
      EventDetails editDetails = editPanel.getEventDetails();
      editConsumer.accept(event, editDetails);
      this.dispose();
    } catch (IllegalArgumentException error) {
      JOptionPane.showMessageDialog(
          null, error.getMessage(), "Error", JOptionPane.ERROR_MESSAGE
      );
    }
  }
}
