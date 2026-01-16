package calendar.view.components;

import calendar.model.Event;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.event.ActionListener;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;

/**
 * This class represents a pop-up panel displaying simple event information for when a user clicks
 * on an event in the calendar. The user can navigate to the edit screen from this pop-up.
 */
public class EventInfo extends JPopupMenu {
  private final JButton editButton;

  /**
   * Creates a new EventInfo pop-up menu for the given event.
   *
   * @param event the event to display info for
   */
  public EventInfo(Event event) {
    super();
    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MMMM dd, yyyy 'at' hh:mm a");

    JPanel infoPanel = new JPanel();
    infoPanel.setLayout(new GridBagLayout());

    List<JLabel> labels = new ArrayList<>();

    JLabel subjectLabel = new JLabel(event.getSubject());
    labels.add(subjectLabel);
    JLabel startLabel = new JLabel("Starts: " + formatter.format(event.getStartDateTime()));
    labels.add(startLabel);
    JLabel endLabel = new JLabel("Ends: " + formatter.format(event.getEndDateTime()));
    labels.add(endLabel);

    if (event.getDescription() != null && !event.getDescription().isEmpty()) {
      JLabel descriptionLabel = new JLabel(event.getDescription());
      labels.add(descriptionLabel);
    }

    if (event.getLocation() != null && !event.getLocation().isEmpty()) {
      JLabel locationLabel = new JLabel("Location: " + event.getLocation());
      labels.add(locationLabel);
    }

    if (event.getStatus() != null && !event.getStatus().isEmpty()) {
      JLabel statusLabel = new JLabel("Status: " + event.getStatus());
      labels.add(statusLabel);
    }

    GridBagConstraints constraints = new GridBagConstraints();
    constraints.fill = GridBagConstraints.HORIZONTAL;
    constraints.gridx = 0;
    constraints.gridy = 0;

    editButton = new JButton("Edit");
    JButton closeButton = new JButton("Close");
    closeButton.addActionListener(e -> this.setVisible(false));
    JPanel buttonPanel = new JPanel();
    buttonPanel.setLayout(new FlowLayout(FlowLayout.RIGHT));
    buttonPanel.add(editButton);
    buttonPanel.add(closeButton);

    infoPanel.add(buttonPanel, constraints);
    constraints.gridy = 1;

    for (JLabel label : labels) {
      label.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 16));
      JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT));
      panel.add(label);
      infoPanel.add(panel, constraints);
      constraints.gridy++;
    }

    this.add(infoPanel);
  }

  /**
   * Sets the action listener for the edit button of this EventInfo object.
   *
   * @param actionListener the action listener for the edit button
   */
  public void setEditActionListener(ActionListener actionListener) {
    editButton.addActionListener(actionListener);
  }
}
