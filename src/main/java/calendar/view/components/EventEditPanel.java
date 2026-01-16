package calendar.view.components;

import calendar.controller.EditType;
import calendar.controller.EventDetails;
import calendar.model.Event;
import calendar.model.SimpleEvent;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.event.ActionListener;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import javax.swing.border.EmptyBorder;

/**
 * This class represents a {@link JPanel} with selectors for editing event details in a calendar.
 * The public methods provide the ability to extract the event details of the selectors or set them
 * to default values with a given {@link EventDetails} object.
 */
public class EventEditPanel extends JPanel {
  private final boolean create;
  private final List<JPanel> componentPanels;
  private JTextField eventSubjectField;
  private final DateTimePicker startDatePicker;
  private final DateTimePicker endDatePicker;
  private JCheckBox allDayCheckBox;
  private JCheckBox repeatsCheckBox;
  private JComboBox<String> repeatsComboBox;
  private JSpinner timesSpinner;
  private JLabel timesLabel;
  private DateTimePicker untilDatePicker;
  private JCheckBox[] weekdayCheckBoxes;
  private JTextField locationField;
  private JTextArea descriptionTextArea;
  private JComboBox<String> statusComboBox;
  private JComboBox<String> calendarComboBox;
  private JButton submitButton;
  private JButton cancelButton;
  private boolean repeatsUntil;
  private JComboBox<String> editTypeComboBox;

  /**
   * Constructs a new EventEditPanel with the given list of calendar names.
   *
   * @param calendarNames the list of calendar names
   */
  public EventEditPanel(List<String> calendarNames, LocalDate initial, boolean create) {
    super();
    this.create = create;

    JPanel editPanel = new JPanel();
    editPanel.setBackground(Color.LIGHT_GRAY);
    editPanel.setLayout(new GridBagLayout());

    startDatePicker = new DateTimePicker(initial, !create);
    endDatePicker = new DateTimePicker(initial, !create);
    repeatsUntil = false;

    componentPanels = new ArrayList<>();
    addComponentPanels(calendarNames);

    GridBagConstraints constraints = new GridBagConstraints();
    constraints.fill = GridBagConstraints.HORIZONTAL;
    constraints.weightx = 1.0;
    constraints.gridx = 0;

    for (int i = 0; i < componentPanels.size(); i++) {
      constraints.gridy = i;
      editPanel.add(componentPanels.get(i), constraints);
    }

    JPanel wrapperPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
    wrapperPanel.add(editPanel);

    this.add(wrapperPanel);
  }

  /**
   * Returns an EventDetails parameter object with details corresponding to this selections in
   * this panel's components.
   *
   * @return the event details
   */
  public EventDetails getEventDetails() {
    Event event = SimpleEvent.getSimpleEventBuilder()
        .subject(eventSubjectField.getText())
        .start(startDatePicker.getDateTime())
        .end(endDatePicker.getDateTime())
        .location(locationField.getText())
        .description(descriptionTextArea.getText())
        .status((String) statusComboBox.getSelectedItem())
        .build();

    EventDetails.EventDetailsBuilder builder = EventDetails.getBuilder()
        .event(event)
        .allDay(allDayCheckBox.isSelected())
        .weekdays(getWeekdays())
        .calendarName((String) calendarComboBox.getSelectedItem());

    if (create) {
      if (repeatsCheckBox.isSelected()) {
        if (repeatsUntil) {
          builder = builder.untilDate(untilDatePicker.getDateTime().toLocalDate());
        } else {
          builder = builder.numRepeats((int) timesSpinner.getValue());
        }
      }
    } else {
      builder = builder.editType(getEditType());
    }

    return builder.build();
  }

  /**
   * Returns the type of edit for this edit panel, or null if the panel is being used to create a
   * new event.
   *
   * @return the edit type (or null if creating a new event)
   */
  public EditType getEditType() {
    if (!create) {
      return  EditType.valueOf((String) editTypeComboBox.getSelectedItem());
    }

    return null;
  }

  /**
   * Sets the selections for this panel's components to match the details of the provided
   * Event object.
   *
   * @param event the event to set the panel's selectors for
   */
  public void setEvent(Event event) {
    setSubject(event.getSubject());
    setStartDateTime(event.getStartDateTime());
    setEndDateTime(event.getEndDateTime());
    allDayCheckBox.setSelected(false);
    setDescription(event.getDescription());
    setLocation(event.getLocation());
    setStatus(event.getStatus());
  }

  /**
   * Adds the given action listener to the submit button of this panel.
   *
   * @param submitButtonListener the action listener to add
   */
  public void addSubmitButtonListener(ActionListener submitButtonListener) {
    submitButton.addActionListener(submitButtonListener);
  }

  /**
   * Adds the given action listener to the cancel button of this panel.
   *
   * @param cancelButtonListener the action listener to add
   */
  public void addCancelButtonListener(ActionListener cancelButtonListener) {
    cancelButton.addActionListener(cancelButtonListener);
  }

  private void setSubject(String text) {
    eventSubjectField.setText(text);
  }

  private void setStartDateTime(LocalDateTime startDateTime) {
    startDatePicker.setDateTime(startDateTime);
  }

  private void setEndDateTime(LocalDateTime endDateTime) {
    endDatePicker.setDateTime(endDateTime);
  }

  private void setDescription(String description) {
    descriptionTextArea.setText(description);
  }

  private void setLocation(String location) {
    locationField.setText(location);
  }

  private void setStatus(String status) {
    statusComboBox.setSelectedItem(status);
  }

  private String getWeekdays() {
    if (!create) {
      return null;
    }

    String validWeekdays = "MTWRFSU";

    StringBuilder builder = new StringBuilder();
    for (int i = 0; i < weekdayCheckBoxes.length; i++) {
      if (weekdayCheckBoxes[i].isSelected()) {
        builder.append(validWeekdays.charAt(i));
      }
    }

    if (builder.toString().isEmpty()) {
      return null;
    }

    return builder.toString();
  }

  private JPanel createSubjectPanel() {
    JLabel subjectLabel = new JLabel("Subject:");
    subjectLabel.setFont(new Font(Font.MONOSPACED, Font.BOLD, 18));
    eventSubjectField = new JTextField(40);

    JPanel subjectPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
    subjectPanel.add(subjectLabel);
    subjectPanel.add(eventSubjectField);

    return subjectPanel;
  }

  private JPanel createDateTimePanel(String labelText, DateTimePicker datePicker) {
    JLabel label = new JLabel(labelText);
    label.setFont(new Font(Font.MONOSPACED, Font.BOLD, 16));

    JPanel datePanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
    datePanel.add(label);
    datePanel.add(datePicker);

    return datePanel;
  }

  private JPanel createAllDayPanel() {
    allDayCheckBox = new JCheckBox("All Day");
    allDayCheckBox.setFont(new Font(Font.MONOSPACED, Font.BOLD, 16));
    allDayCheckBox.setSelected(create);
    allDayCheckBox.addActionListener(e -> {
      startDatePicker.setTimePickerVisible(!allDayCheckBox.isSelected());
      endDatePicker.setTimePickerVisible(!allDayCheckBox.isSelected());
    });
    allDayCheckBox.setVisible(create);

    JPanel allDayPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
    allDayPanel.add(allDayCheckBox);

    return allDayPanel;
  }

  private JPanel createRepeatsCheckboxPanel() {
    repeatsCheckBox = new JCheckBox("Repeats");
    repeatsCheckBox.setFont(new Font(Font.MONOSPACED, Font.BOLD, 16));

    JPanel repeatsCheckBoxPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
    repeatsCheckBoxPanel.add(repeatsCheckBox);

    repeatsCheckBoxPanel.setVisible(create);

    return repeatsCheckBoxPanel;
  }

  private JPanel createRepeatsPanel() {
    repeatsComboBox = new JComboBox<>();
    repeatsComboBox.addItem("For");
    repeatsComboBox.addItem("Until");
    timesSpinner = new JSpinner(new SpinnerNumberModel(1, 1, null, 1));
    timesLabel = new JLabel("times");
    timesLabel.setFont(new Font(Font.MONOSPACED, Font.BOLD, 16));
    untilDatePicker = new DateTimePicker(LocalDate.now(), !create);
    untilDatePicker.setVisible(false);
    repeatsComboBox.addActionListener(e -> setRepeatSelection());

    JPanel repeatsWeekdaysPanel = createRepeatsWeekdaysPanel();
    JPanel repeatsEndPanel = createRepeatsEndPanel();

    JPanel repeatsPanel = new JPanel(new GridLayout(2, 1));
    repeatsPanel.add(repeatsWeekdaysPanel);
    repeatsPanel.add(repeatsEndPanel);
    repeatsPanel.setBorder(new EmptyBorder(0, 40, 0, 0));
    repeatsPanel.setVisible(false);

    repeatsCheckBox.addActionListener(
        e -> repeatsPanel.setVisible(repeatsCheckBox.isSelected())
    );

    return repeatsPanel;
  }

  private JPanel createRepeatsWeekdaysPanel() {
    String[] weekdays = {
        "Mon",
        "Tue",
        "Wed",
        "Thu",
        "Fri",
        "Sat",
        "Sun"
    };
    weekdayCheckBoxes = new JCheckBox[weekdays.length];

    for (int i = 0; i < weekdays.length; i++) {
      JCheckBox checkBox = new JCheckBox(weekdays[i]);
      checkBox.setFont(new Font(Font.MONOSPACED, Font.BOLD, 16));
      weekdayCheckBoxes[i] = checkBox;
    }

    JPanel repeatsWeekdaysPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
    for (JCheckBox checkBox : weekdayCheckBoxes) {
      repeatsWeekdaysPanel.add(checkBox);
    }

    return repeatsWeekdaysPanel;
  }

  private JPanel createRepeatsEndPanel() {
    JPanel repeatsEndPanel = new JPanel(new  FlowLayout(FlowLayout.LEFT));
    repeatsEndPanel.add(repeatsComboBox);
    repeatsEndPanel.add(timesSpinner);
    repeatsEndPanel.add(timesLabel);
    repeatsEndPanel.add(untilDatePicker);

    return repeatsEndPanel;
  }

  private JPanel createLocationPanel() {
    JLabel locationLabel = new JLabel("Location:");
    locationLabel.setFont(new Font(Font.MONOSPACED, Font.BOLD, 16));
    locationField = new JTextField(40);

    JPanel locationPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
    locationPanel.add(locationLabel);
    locationPanel.add(locationField);

    return locationPanel;
  }

  private JPanel createDescriptionPanel() {
    JLabel descriptionLabel = new JLabel("Description:");
    descriptionLabel.setFont(new Font(Font.MONOSPACED, Font.BOLD, 16));
    descriptionTextArea = new JTextArea(5, 40);

    JPanel descriptionPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
    descriptionPanel.add(descriptionLabel);
    descriptionPanel.add(descriptionTextArea);

    return descriptionPanel;
  }

  private JPanel createStatusPanel() {
    JLabel statusLabel = new JLabel("Status:");
    statusLabel.setFont(new Font(Font.MONOSPACED, Font.BOLD, 16));
    statusComboBox = new JComboBox<>();
    statusComboBox.addItem("Public");
    statusComboBox.addItem("Private");

    JPanel statusPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
    statusPanel.add(statusLabel);
    statusPanel.add(statusComboBox);

    return statusPanel;
  }

  private JPanel createCalendarSelectPanel(List<String> calendarNames) {
    JLabel calendarLabel = new JLabel("Calendar:");
    calendarLabel.setFont(new Font(Font.MONOSPACED, Font.BOLD, 16));
    calendarComboBox = new JComboBox<>();
    for (String calendarName : calendarNames) {
      calendarComboBox.addItem(calendarName);
    }

    JPanel calendarSelectPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
    calendarSelectPanel.add(calendarLabel);
    calendarSelectPanel.add(calendarComboBox);

    calendarSelectPanel.setVisible(create);

    return calendarSelectPanel;
  }

  private JPanel createButtonPanel() {
    submitButton = new JButton("Submit");
    submitButton.setBackground(Color.GREEN);
    cancelButton = new JButton("Cancel");
    cancelButton.setBackground(Color.RED);

    JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
    buttonPanel.add(cancelButton);
    buttonPanel.add(submitButton);

    return buttonPanel;
  }

  private JPanel createEditTypePanel() {
    editTypeComboBox = new JComboBox<>();

    for (EditType editType : EditType.values()) {
      editTypeComboBox.addItem(editType.name());
    }

    JPanel editTypePanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
    editTypePanel.add(editTypeComboBox);

    editTypePanel.setVisible(!create);

    return editTypePanel;
  }

  private void addComponentPanels(List<String> calendarNames) {
    componentPanels.add(createSubjectPanel());
    componentPanels.add(createDateTimePanel("From:", startDatePicker));
    componentPanels.add(createDateTimePanel("To:", endDatePicker));
    componentPanels.add(createAllDayPanel());
    componentPanels.add(createRepeatsCheckboxPanel());
    componentPanels.add(createRepeatsPanel());
    componentPanels.add(createLocationPanel());
    componentPanels.add(createDescriptionPanel());
    componentPanels.add(createStatusPanel());
    componentPanels.add(createCalendarSelectPanel(calendarNames));
    componentPanels.add(createEditTypePanel());
    componentPanels.add(createButtonPanel());
  }

  private void setRepeatSelection() {
    if (repeatsComboBox.getSelectedIndex() == 0) {
      timesSpinner.setVisible(true);
      timesLabel.setVisible(true);
      untilDatePicker.setVisible(false);
      repeatsUntil = false;
    } else {
      timesSpinner.setVisible(false);
      timesLabel.setVisible(false);
      untilDatePicker.setVisible(true);
      repeatsUntil = true;
    }
  }
}
