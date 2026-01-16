package calendar.view.components;

import java.awt.FlowLayout;
import java.awt.Font;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Month;
import java.time.Year;
import java.util.Objects;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.SpinnerNumberModel;

/**
 * This class represents a DateTimePicker custom Swing component that uses a {@link JPanel} as its
 * highest-level container. This component allows users to select any date and time (in 15 minute
 * intervals) from the years 1970 to 2100.
 */
public class DateTimePicker extends JPanel {
  private final JComboBox<String> monthComboBox;
  private final JComboBox<Integer> dayComboBox;
  private final JSpinner yearSpinner;
  private final JLabel atLabel;
  private final JSpinner hourSpinner;
  private final JLabel timeSeparator;
  private final JSpinner minuteSpinner;

  /**
   * Constructs a new DateTimePicker JPanel with all of its internal components.
   *
   * @param initial the initial date to set the picker selectors to
   * @param timeVisible true if the time selectors are initially visible, false otherwise
   */
  public DateTimePicker(LocalDate initial, boolean timeVisible) {
    super();

    monthComboBox = new JComboBox<>();

    for (Month month : Month.values()) {
      monthComboBox.addItem(month.toString());
    }
    monthComboBox.addActionListener(e -> setAvailableDays());

    yearSpinner = new JSpinner(new SpinnerNumberModel(
        LocalDate.now().getYear(),
        1970,
        2100,
        1
    ));
    yearSpinner.addChangeListener(e -> setAvailableDays());
    JSpinner.NumberEditor yearEditor = new JSpinner.NumberEditor(yearSpinner, "#");
    yearSpinner.setEditor(yearEditor);

    dayComboBox = new JComboBox<>();

    atLabel = new JLabel("at");
    atLabel.setFont(new Font(Font.MONOSPACED, Font.BOLD, 16));

    hourSpinner = new JSpinner(new SpinnerNumberModel(
        8,
        0,
        23,
        1
    ));
    JSpinner.NumberEditor hourEditor = new JSpinner.NumberEditor(hourSpinner, "00");
    hourEditor.getTextField().setEditable(false);
    hourSpinner.setEditor(hourEditor);

    timeSeparator = new JLabel(":");
    timeSeparator.setFont(new Font(Font.MONOSPACED, Font.BOLD, 16));

    minuteSpinner = new JSpinner(new SpinnerNumberModel(
        0,
        0,
        45,
        15
    ));
    JSpinner.NumberEditor minuteEditor = new JSpinner.NumberEditor(minuteSpinner, "00");
    minuteEditor.getTextField().setEditable(false);
    minuteSpinner.setEditor(minuteEditor);

    setTimePickerVisible(timeVisible);
    yearSpinner.setValue(initial.getYear());
    monthComboBox.setSelectedIndex(initial.getMonthValue() - 1);
    dayComboBox.setSelectedIndex(initial.getDayOfMonth() - 1);

    this.setLayout(new FlowLayout(FlowLayout.LEFT));
    this.add(monthComboBox);
    this.add(dayComboBox);
    this.add(yearSpinner);
    this.add(atLabel);
    this.add(hourSpinner);
    this.add(timeSeparator);
    this.add(minuteSpinner);
  }

  /**
   * Sets the visibility of the time picker fields of this DateTimePicker.
   *
   * @param visible true if the time picker fields should be visible, false otherwise
   */
  public void setTimePickerVisible(boolean visible) {
    hourSpinner.setVisible(visible);
    atLabel.setVisible(visible);
    minuteSpinner.setVisible(visible);
    timeSeparator.setVisible(visible);
  }

  /**
   * Returns the LocalDateTime represented by the fields of this DateTimePicker.
   *
   * @return the date and time selected by the picker
   */
  public LocalDateTime getDateTime() {
    return LocalDateTime.of(
        getSelectedYear().getValue(),
        getSelectedMonth(),
        getSelectedDay(),
        getSelectedHour(),
        getSelectedMinute()
    );
  }

  private int getSelectedDay() {
    return dayComboBox.getSelectedIndex() + 1;
  }

  private Month getSelectedMonth() {
    return Month.valueOf((String) monthComboBox.getSelectedItem());
  }

  private Year getSelectedYear() {
    return Year.of((int) yearSpinner.getValue());
  }

  private int getSelectedHour() {
    return (int) hourSpinner.getValue();
  }

  private int getSelectedMinute() {
    return (int) minuteSpinner.getValue();
  }

  /**
   * Sets the date and time of this DateTimePicker to match the given LocalDateTime.
   *
   * @param dateTime the date and time to set the picker's selectors to.
   */
  public void setDateTime(LocalDateTime dateTime) {
    yearSpinner.setValue(dateTime.getYear());
    monthComboBox.setSelectedItem(dateTime.getMonth().toString());
    dayComboBox.setSelectedItem(dateTime.getDayOfMonth());
    hourSpinner.setValue(dateTime.getHour());
    minuteSpinner.setValue(dateTime.getMinute());
  }

  private void setAvailableDays() {
    int selectedDayIndex = dayComboBox.getSelectedIndex();
    Month selectedMonth = Objects.requireNonNull(
        Month.valueOf((String) monthComboBox.getSelectedItem())
    );
    Year selectedYear = Year.of((int) yearSpinner.getValue());

    dayComboBox.removeAllItems();

    for (int i = 1; i <= selectedMonth.length(selectedYear.isLeap()); i++) {
      dayComboBox.addItem(i);
    }

    if (selectedDayIndex != -1) {
      dayComboBox.setSelectedIndex(Math.min(selectedDayIndex, dayComboBox.getItemCount() - 1));
    }
  }
}
