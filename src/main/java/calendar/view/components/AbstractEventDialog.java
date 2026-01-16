package calendar.view.components;

import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JScrollPane;

/**
 * This abstract class represents a wrapper for an {@link EventEditPanel} which collects the
 * behaviors common to all EventDialog wrappers, whether for creating or editing events.
 */
public abstract class AbstractEventDialog extends JDialog {
  /**
   * Constructs a new AbstractEventDialog.
   */
  protected AbstractEventDialog() {
    super();
  }

  /**
   * Sets up the dialog with the given EventEditPanel as its main component.
   *
   * @param panel the edit panel
   */
  protected void setUpFrame(EventEditPanel panel) {
    JScrollPane scrollPane = new JScrollPane(panel);
    this.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
    this.add(scrollPane);
    this.pack();
    this.setModal(true);
    this.setLocationRelativeTo(null);

    panel.addCancelButtonListener(cancel -> this.dispose());
    panel.addSubmitButtonListener(submit -> submit());
  }

  /**
   * Performs the action related to submitting the details in the EventDialog.
   */
  protected abstract void submit();
}
