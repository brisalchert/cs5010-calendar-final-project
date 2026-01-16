package calendar.view.components;

import calendar.controller.EventDetails;
import java.time.LocalDate;
import java.util.List;
import java.util.function.Consumer;
import javax.swing.JOptionPane;

/**
 * This class extends {@link AbstractEventDialog} and acts as a wrapper JDialog for an
 * {@link EventEditPanel}, which sets up the panel for creating an event (rather than editing an
 * existing one).
 */
public class EventCreateDialog extends AbstractEventDialog {
  private final EventEditPanel createPanel;
  private final Consumer<EventDetails> createConsumer;

  /**
   * Constructs a new EventCreateDialog with the given list of calendar names, initial date, and
   * consumer for applying event details to the creation of a new event.
   *
   * @param calendarNames the list of calendar names
   * @param date the date to initialize the creation dialog for
   * @param createConsumer the creation consumer
   */
  public EventCreateDialog(List<String> calendarNames, LocalDate date,
                           Consumer<EventDetails> createConsumer) {
    super();

    createPanel = new EventEditPanel(
        calendarNames, date, true
    );
    this.createConsumer = createConsumer;

    setUpFrame(createPanel);
  }

  @Override
  protected void submit() {
    try {
      EventDetails createDetails = createPanel.getEventDetails();
      createConsumer.accept(createDetails);
      this.dispose();
    } catch (IllegalArgumentException error) {
      JOptionPane.showMessageDialog(
          null, error.getMessage(), "Error", JOptionPane.ERROR_MESSAGE
      );
    }
  }
}
