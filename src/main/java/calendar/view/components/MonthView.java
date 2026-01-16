package calendar.view.components;

import calendar.controller.EventDetails;
import calendar.model.Event;
import java.awt.Color;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.IntConsumer;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;

/**
 * This class is responsible for creating the Month View for
 * a calendar which displays a particular month of a particular year.
 * The user can also view the events in the particular month
 * in the cells of the days of the month which are {@link CalendarCell} objects.
 */
public class MonthView extends JPanel {
  private final CalendarCell[][] grid;
  private final Map<Integer, CalendarCell> dateMap;
  private Consumer<EventDetails> createConsumer;

  /**
   * Constructor for the {@link MonthView} class which is responsible
   * for rendering the {@link CalendarCell} objects in a 6 x 7 grid.
   *
   * @param onDayClicked callback to invoke when a day cell is clicked
   */
  public MonthView(IntConsumer onDayClicked) {
    super();

    this.grid = new CalendarCell[6][7];
    dateMap = new HashMap<>();

    this.setLayout(new GridBagLayout());
    this.setBackground(Color.gray);

    GridBagConstraints constraints = new GridBagConstraints();
    constraints.fill = GridBagConstraints.HORIZONTAL;
    constraints.gridy = 0;
    constraints.anchor = GridBagConstraints.CENTER;

    String[] daysOfWeek = new String[] {
        "Sunday",
        "Monday",
        "Tuesday",
        "Wednesday",
        "Thursday",
        "Friday",
        "Saturday"
    };

    for (int i = 0; i < 7; i++) {
      constraints.gridx = i;
      JLabel label = new JLabel(daysOfWeek[i]);
      JPanel panel = new JPanel();
      panel.setBorder(new EmptyBorder(1, 1, 1, 1));
      panel.add(label);
      this.add(panel, constraints);
    }

    constraints.fill = GridBagConstraints.BOTH;
    constraints.weightx = 1.0;
    constraints.weighty = 1.0;

    for (int i = 0; i < 7; i++) {
      for (int j = 1; j < 7; j++) {
        constraints.gridx = i;
        constraints.gridy = j;
        CalendarCell calendarCell = new CalendarCell(onDayClicked);
        this.add(calendarCell, constraints);
        grid[j - 1][i] = calendarCell;
      }
    }
  }

  /**
   * Sets the current year and month of this MonthView, updating the dates for each cell according
   * to the associated weekdays of that month.
   *
   * @param yearMonth the {@link YearMonth} object with the provided year and month
   * @param events the events to display in the month
   * @param calendarNames the list of calendar names currently available
   */
  public void setYearMonth(YearMonth yearMonth, List<Event> events, List<String> calendarNames) {
    if (createConsumer == null) {
      throw new IllegalStateException("Month View is not properly initialized for event creation");
    }

    dateMap.clear();
    DayOfWeek first = yearMonth.atDay(1).getDayOfWeek();
    int weekdayIndex = first.getValue() % 7;
    int weekIndex = 0;

    for (int i = 0; i < weekdayIndex; i++) {
      grid[weekIndex][i].removeAllEvents();
      grid[weekIndex][i].setEmpty();
      grid[weekIndex][i].setMouseListener(null);
    }

    for (int i = 1; i <= yearMonth.lengthOfMonth(); i++) {
      grid[weekIndex][weekdayIndex].removeAllEvents();
      grid[weekIndex][weekdayIndex].setDayOfMonth(i);
      grid[weekIndex][weekdayIndex].setMouseListener(getMouseAdapter(calendarNames, yearMonth));
      dateMap.put(i, grid[weekIndex][weekdayIndex]);

      weekdayIndex++;

      if (weekdayIndex == 7) {
        weekdayIndex = 0;
        weekIndex++;
      }
    }

    while (weekIndex < 6 && weekdayIndex < 7) {
      grid[weekIndex][weekdayIndex].removeAllEvents();
      grid[weekIndex][weekdayIndex].setEmpty();
      grid[weekIndex][weekdayIndex].setMouseListener(null);

      weekdayIndex++;

      if (weekdayIndex == 7) {
        weekdayIndex = 0;
        weekIndex++;
      }
    }

    addAllEvents(events);
  }

  /**
   * Sets the consumer to apply when submitting edits to events.
   *
   * @param editConsumer the edit consumer
   */
  public void setEditConsumer(BiConsumer<Event, EventDetails> editConsumer) {
    for (CalendarCell[] calendarCells : grid) {
      for (CalendarCell calendarCell : calendarCells) {
        calendarCell.setEditConsumer(editConsumer);
      }
    }
  }

  /**
   * Sets the consumer to apply when submitting event details for new events.
   *
   * @param createConsumer the creation consumer
   */
  public void setCreateConsumer(Consumer<EventDetails> createConsumer) {
    this.createConsumer = createConsumer;
  }

  private void addAllEvents(List<Event> events) {
    for (Event event : events) {
      int date = event.getStartDateTime().getDayOfMonth();
      dateMap.get(date).addEvent(event);
    }

    this.revalidate();
    this.repaint();
  }

  private MouseAdapter getMouseAdapter(List<String> calendarNames, YearMonth yearMonth) {
    return new MouseAdapter() {
      @Override
      public void mouseClicked(MouseEvent e) {
        LocalDate date = yearMonth.atDay(((CalendarCell) e.getComponent()).getDayOfMonth());
        EventCreateDialog createDialog = new EventCreateDialog(
            calendarNames, date, createConsumer
        );
        createDialog.setVisible(true);
      }
    };
  }
}
