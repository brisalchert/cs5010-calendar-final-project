package calendar.view.components;

import calendar.controller.EventDetails;
import calendar.model.Event;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.IntConsumer;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;

/**
 * This class is responsible for creating an individual cell
 * in the grid created by the {@link MonthView} class.
 * On an interaction it takes the user to the day view for
 * the corresponding day of month.
 */
public class CalendarCell extends JPanel {
  private int dayOfMonth;
  private final JLabel dateLabel;
  private final List<Event> eventList;
  private final IntConsumer onDayClicked;
  private BiConsumer<Event, EventDetails> editConsumer;

  /**
   * Constructor for the {@link CalendarCell} class which creates the
   * cell and defines the events occurring on a user interaction.
   *
   * @param onDayClicked callback to invoke when a day cell is clicked
   */
  public CalendarCell(IntConsumer onDayClicked) {
    super();

    eventList = new ArrayList<>();
    this.onDayClicked = onDayClicked;
    this.setBackground(Color.lightGray);
    this.setBorder(BorderFactory.createLineBorder(Color.GRAY));
    this.setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
    this.dateLabel = new JLabel();
    this.add(createDatePanel());
    addVerticalFiller();
  }

  /**
   * Sets the day of month corresponding to the calendar cell in the
   * grid view of {@link MonthView}.
   *
   * @param dayOfMonth day of the month to be set
   */
  public void setDayOfMonth(int dayOfMonth) {
    this.dayOfMonth = dayOfMonth;
    dateLabel.setText(String.valueOf(dayOfMonth));
  }

  /**
   * Sets the dat of month for this cell to an empty string.
   */
  public void setEmpty() {
    dateLabel.setText(" ");
  }

  /**
   * Gets the day of month corresponding to the calendar cell in the
   * grid view of {@link MonthView}.
   *
   * @return day of the month to be retrieved
   */
  public int getDayOfMonth() {
    return dayOfMonth;
  }

  /**
   * Adds the given event to this calendar cell.
   *
   * @param event the details of the event
   */
  public void addEvent(Event event) {
    eventList.add(event);
    redrawEvents();
  }

  /**
   * Removes all events from the list stored in this calendar cell.
   */
  public void removeAllEvents() {
    eventList.clear();
    redrawEvents();
  }

  /**
   * Sets the consumer to apply when submitting edits to events.
   *
   * @param editConsumer the edit consumer
   */
  public void setEditConsumer(BiConsumer<Event, EventDetails> editConsumer) {
    this.editConsumer = editConsumer;
  }

  /**
   * Sets the mouse listener for this calendar cell.
   *
   * @param listener the mouse listener
   */
  public void setMouseListener(MouseListener listener) {
    MouseListener[] listeners = this.getMouseListeners();
    for (MouseListener ml : listeners) {
      this.removeMouseListener(ml);
    }

    this.addMouseListener(listener);
  }

  private JPanel createDatePanel() {
    JPanel datePanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
    datePanel.setOpaque(false);
    datePanel.add(dateLabel);
    datePanel.addMouseListener(getMouseAdapter());
    return datePanel;
  }

  private void addVerticalFiller() {
    Box.Filler glue = (Box.Filler) Box.createVerticalGlue();
    glue.changeShape(
        glue.getMinimumSize(),
        new Dimension(0, Short.MAX_VALUE),
        glue.getMaximumSize()
    );
    this.add(glue);
  }

  private MouseAdapter getMouseAdapter() {
    return new MouseAdapter() {
      public void mouseClicked(MouseEvent e) {
        if (dayOfMonth > 0 && onDayClicked != null) {
          onDayClicked.accept(dayOfMonth);
        }
      }
    };
  }

  private void redrawEvents() {
    this.removeAll();
    this.add(createDatePanel());

    for (Event event : eventList) {
      EventBox box = new EventBox(event, editConsumer);
      this.add(box);
    }

    addVerticalFiller();
    this.revalidate();
    this.repaint();
  }
}
