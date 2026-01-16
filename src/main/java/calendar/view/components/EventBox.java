package calendar.view.components;

import calendar.controller.EventDetails;
import calendar.model.Event;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.function.BiConsumer;
import javax.swing.JLabel;
import javax.swing.JPanel;

/**
 * This class creates the events to be displayed in {@link MonthView}
 * and {@link DayView}.
 */
public class EventBox extends JPanel {
  /**
   * Constructs a new EventBox with the given event.
   *
   * @param event the event linked to this EventBox
   */
  public EventBox(Event event, BiConsumer<Event, EventDetails> editDetailsConsumer) {
    super();

    this.setBackground(Color.pink);
    this.setLayout(new FlowLayout(FlowLayout.LEFT));
    JLabel titleLabel = new JLabel(event.getSubject());
    titleLabel.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
    this.add(titleLabel);

    addMouseListener(new MouseAdapter() {
      public void mouseClicked(MouseEvent e) {
        EventInfo info = new EventInfo(event);
        info.setEditActionListener(e1 -> {
          EventEditDialog editDialog = new EventEditDialog(event, editDetailsConsumer);
          editDialog.setVisible(true);
        });
        info.show(e.getComponent(), e.getX(), e.getY());
      }
    });
  }
}
