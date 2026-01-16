package calendar.view;

import calendar.controller.Features;
import calendar.model.Event;
import calendar.view.components.DayView;
import calendar.view.components.MonthView;
import java.awt.BasicStroke;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.time.LocalDate;
import java.time.Month;
import java.time.Year;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TimeZone;
import java.util.function.BiConsumer;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.border.BevelBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.SoftBevelBorder;
import javax.swing.border.StrokeBorder;

/**
 * This class implements {@link CalendarGraphicsView} and extends {@link JFrame} to provide a
 * GUI for the calendar application that the user can interact with in an event-driven nature.
 * The user interface allows the user to make requests to update calendars and events as well
 * as view event details in numerous ways.
 */
public class CalendarGuiView extends JFrame implements CalendarGraphicsView {
  private final DefaultListModel<String> calendarNames;
  private final Map<String, TimeZone> timeZoneMap;
  private JList<String> calendarList;
  private JLabel currentTimeZoneLabel;
  private final MonthView monthViewPanel;
  private final DayView dayViewPanel;
  private final JPanel cardPanel;
  private final CardLayout cardLayout;
  private JLabel yearLabel;
  private JLabel monthLabel;
  private JTextField editNameField;
  private JComboBox<String> editTimezoneComboBox;
  private static final String MONTH_VIEW_CARD = "MONTH_VIEW";
  private static final String DAY_VIEW_CARD = "DAY_VIEW";
  private JButton prevMonthButton;
  private JButton nextMonthButton;
  private JButton prevYearButton;
  private JButton nextYearButton;
  private BiConsumer<String, TimeZone> createCalendar;
  private BiConsumer<String, String> renameCalendar;
  private BiConsumer<String, TimeZone> changeCalendarTimeZone;

  /**
   * Constructs a new CalendarGuiView, setting up all the necessary Java Swing components.
   */
  public CalendarGuiView() {
    super();
    GridBagLayout gridBagLayout = new GridBagLayout();
    this.setLayout(gridBagLayout);
    this.setTitle("Calendar GUI");
    calendarNames = new DefaultListModel<>();
    timeZoneMap = new HashMap<>();

    JPanel mainPanel = new JPanel();
    mainPanel.setLayout(new GridBagLayout());
    mainPanel.setBackground(Color.LIGHT_GRAY);
    mainPanel.setBorder(new StrokeBorder(new BasicStroke(), Color.BLACK));

    JPanel navBarFlowPanel = createNavBarFlowPanel();
    JPanel navBarPanel = new JPanel();
    navBarPanel.setLayout(new BoxLayout(navBarPanel, BoxLayout.Y_AXIS));
    navBarPanel.setBackground(Color.GRAY);
    navBarPanel.setBorder(new SoftBevelBorder(BevelBorder.LOWERED));
    navBarPanel.add(Box.createVerticalGlue());
    navBarPanel.add(navBarFlowPanel);

    cardLayout = new CardLayout();
    cardPanel = new JPanel(cardLayout);

    monthViewPanel = new MonthView(this::showDayView);
    dayViewPanel = new DayView(this::showMonthView);

    cardPanel.add(monthViewPanel, MONTH_VIEW_CARD);
    cardPanel.add(dayViewPanel, DAY_VIEW_CARD);

    JPanel calendarListPanel = createCalendarListPanel();

    mainPanel.add(navBarPanel, getNavBarPanelConstraints());
    mainPanel.add(cardPanel, getCardPanelConstraints());
    this.add(calendarListPanel, getListPanelConstraints());
    this.add(mainPanel, getMainPanelConstraints());

    setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    setLocation(200, 100);
    setSize(1200, 800);
    setVisible(true);
  }

  @Override
  public void displayEventsCompact(List<Event> events) {
    updateMonthView(events);
  }

  @Override
  public void displayEventsTimeline(List<Event> events) {

  }

  @Override
  public void addFeatures(Features features) {
    monthViewPanel.setEditConsumer(
        (event, details) -> features.editEvent(event, details.event, details.editType)
    );
    monthViewPanel.setCreateConsumer(features::createEvent);
    updateMonthView(Collections.emptyList());

    features.createCalendar("Default", TimeZone.getTimeZone("America/New_York"));
    features.selectCalendar("Default");
    setTimeZoneLabel(TimeZone.getTimeZone("America/New_York"));

    prevMonthButton.addActionListener(e -> {
      decrementMonth();
      features.displayMonth(getYearMonth());
    });
    nextMonthButton.addActionListener(e -> {
      incrementMonth();
      features.displayMonth(getYearMonth());
    });
    prevYearButton.addActionListener(e -> {
      decrementYear();
      features.displayMonth(getYearMonth());
    });
    nextYearButton.addActionListener(e -> {
      incrementYear();
      features.displayMonth(getYearMonth());
    });
    calendarList.addListSelectionListener(e -> {
      features.selectCalendar(calendarList.getSelectedValue());
      setTimeZoneLabel(timeZoneMap.get(calendarList.getSelectedValue()));
    });

    createCalendar = features::createCalendar;
    renameCalendar = features::renameCalendar;
    changeCalendarTimeZone = features::changeCalendarTimeZone;
  }

  @Override
  public void addCalendar(String calendarName, TimeZone timeZone) {
    calendarNames.addElement(calendarName);
    timeZoneMap.put(calendarName, timeZone);
    calendarList.setSelectedIndex(calendarNames.indexOf(calendarName));
  }

  @Override
  public void renameCalendar(String oldName, String newName) {
    TimeZone oldTimeZone = timeZoneMap.get(oldName);
    timeZoneMap.remove(oldName);
    calendarNames.set(calendarList.getSelectedIndex(), newName);
    timeZoneMap.put(newName, oldTimeZone);
  }

  @Override
  public void changeTimeZone(String calendarName, TimeZone timeZone) {
    timeZoneMap.put(calendarName, timeZone);
    calendarList.setSelectedIndex(calendarNames.indexOf(editNameField.getText()));
    setTimeZoneLabel(timeZoneMap.get(calendarName));
  }

  @Override
  public void displayErrorMessage(String message) {
    JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
  }

  private List<String> getCalendarNames() {
    List<String> nameList = new ArrayList<>();
    for (int i = 0; i < calendarNames.size(); i++) {
      nameList.add(calendarNames.get(i));
    }

    return nameList;
  }

  private JPanel createNavBarFlowPanel() {
    JPanel navBarFlowPanel = new JPanel();
    navBarFlowPanel.setBackground(Color.GRAY);
    navBarFlowPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 20, 0));
    monthLabel = new JLabel(LocalDate.now().getMonth().toString());
    monthLabel.setFont(new Font(Font.MONOSPACED, Font.BOLD, 24));
    Dimension monthLabelSize = new Dimension(150, monthLabel.getPreferredSize().height);
    monthLabel.setPreferredSize(monthLabelSize);
    monthLabel.setHorizontalAlignment(SwingConstants.CENTER);
    yearLabel = new JLabel(String.valueOf(LocalDate.now().getYear()));
    yearLabel.setFont(new Font(Font.MONOSPACED, Font.BOLD, 24));

    prevMonthButton = new JButton("Prev");
    nextMonthButton = new JButton("Next");
    prevYearButton = new JButton("Prev");
    nextYearButton = new JButton("Next");

    currentTimeZoneLabel = new JLabel();
    currentTimeZoneLabel.setFont(new Font(Font.MONOSPACED, Font.BOLD, 24));

    navBarFlowPanel.add(prevMonthButton);
    navBarFlowPanel.add(monthLabel);
    navBarFlowPanel.add(nextMonthButton);
    navBarFlowPanel.add(prevYearButton);
    navBarFlowPanel.add(yearLabel);
    navBarFlowPanel.add(nextYearButton);
    navBarFlowPanel.add(currentTimeZoneLabel);

    return navBarFlowPanel;
  }

  private void updateMonthView(List<Event> eventList) {
    YearMonth yearMonth = YearMonth.of(
        Year.parse(yearLabel.getText()).getValue(),
        Month.valueOf(monthLabel.getText())
    );

    monthViewPanel.setYearMonth(yearMonth, eventList, getCalendarNames());
  }

  private void decrementMonth() {
    Month currentMonth = Month.valueOf(monthLabel.getText());

    if (currentMonth.equals(Month.JANUARY)) {
      decrementYear();
    }

    Month prevMonth = currentMonth.minus(1);
    monthLabel.setText(prevMonth.toString());
  }

  private void incrementMonth() {
    Month currentMonth = Month.valueOf(monthLabel.getText());

    if (currentMonth.equals(Month.DECEMBER)) {
      incrementYear();
    }

    Month nextMonth = currentMonth.plus(1);
    monthLabel.setText(nextMonth.toString());
  }

  private void decrementYear() {
    Year currentYear = Year.parse(yearLabel.getText());
    Year prevYear = currentYear.minusYears(1);
    yearLabel.setText(prevYear.toString());
  }

  private void incrementYear() {
    Year currentYear = Year.parse(yearLabel.getText());
    Year nextYear = currentYear.plusYears(1);
    yearLabel.setText(nextYear.toString());
  }

  private YearMonth getYearMonth() {
    Year currentYear = Year.parse(yearLabel.getText());
    Month currentMonth = Month.valueOf(monthLabel.getText());
    return YearMonth.of(currentYear.getValue(), currentMonth.getValue());
  }

  private JPanel createCalendarListPanel() {
    JPanel calendarListPanel = new JPanel();
    calendarListPanel.setLayout(new GridBagLayout());
    calendarListPanel.setBackground(Color.GRAY);
    calendarListPanel.setBorder(new StrokeBorder(new BasicStroke(), Color.BLACK));

    JButton createButton = new JButton("Create Calendar");
    createButton.addActionListener(e -> onCreateCalendarClicked());
    JButton editButton = new JButton("Edit Selected Calendar");
    editButton.addActionListener(e -> onEditCalendarClicked());

    GridBagConstraints createButtonConstraints = new GridBagConstraints();
    createButtonConstraints.gridx = 0;
    createButtonConstraints.gridy = 0;
    createButtonConstraints.insets = new Insets(10, 10, 5, 10);

    GridBagConstraints renameButtonConstraints = new GridBagConstraints();
    renameButtonConstraints.gridx = 0;
    renameButtonConstraints.gridy = 1;
    renameButtonConstraints.insets = new Insets(5, 10, 5, 10);

    GridBagConstraints calendarScrollPaneConstraints = new GridBagConstraints();
    calendarScrollPaneConstraints.fill = GridBagConstraints.BOTH;
    calendarScrollPaneConstraints.weightx = 1.0;
    calendarScrollPaneConstraints.weighty = 1.0;
    calendarScrollPaneConstraints.gridx = 0;
    calendarScrollPaneConstraints.gridy = 2;
    calendarScrollPaneConstraints.insets = new Insets(5, 10, 10, 10);

    JScrollPane calendarScrollPane = createCalendarScrollPane();
    calendarListPanel.add(createButton, createButtonConstraints);
    calendarListPanel.add(editButton, renameButtonConstraints);
    calendarListPanel.add(calendarScrollPane, calendarScrollPaneConstraints);

    return calendarListPanel;
  }

  private void onCreateCalendarClicked() {
    JPanel createCalendarPanel = createEditCalendarPanel(
        "",
        TimeZone.getTimeZone("America/New_York")
    );

    int result = JOptionPane.showConfirmDialog(
        this,
        createCalendarPanel,
        "Create Calendar",
        JOptionPane.OK_CANCEL_OPTION
    );

    if (result == JOptionPane.OK_OPTION) {
      createCalendar.accept(
          editNameField.getText(),
          TimeZone.getTimeZone((String) editTimezoneComboBox.getSelectedItem())
      );
    }
  }

  private void onEditCalendarClicked() {
    JPanel editCalendarPanel = createEditCalendarPanel(
        calendarList.getSelectedValue(),
        timeZoneMap.get(calendarList.getSelectedValue())
    );

    int result = JOptionPane.showConfirmDialog(
        this,
        editCalendarPanel,
        "Edit Calendar",
        JOptionPane.OK_CANCEL_OPTION
    );

    if (result == JOptionPane.OK_OPTION) {
      String oldName = calendarList.getSelectedValue();
      TimeZone oldTimeZone = timeZoneMap.get(calendarList.getSelectedValue());
      String newName = editNameField.getText();
      TimeZone newTimeZone = TimeZone.getTimeZone((String) editTimezoneComboBox.getSelectedItem());

      if (!oldName.equals(newName)) {
        renameCalendar.accept(oldName, newName);
      }

      if (!oldTimeZone.equals(newTimeZone)) {
        changeCalendarTimeZone.accept(calendarList.getSelectedValue(), newTimeZone);
      }
    }
  }

  private JPanel createEditCalendarPanel(String name, TimeZone timeZone) {
    JPanel editCalendarPanel = new JPanel();
    editCalendarPanel.setLayout(new GridBagLayout());

    JLabel nameLabel = new JLabel("Name:");
    editNameField = new JTextField(15);
    editNameField.setText(name);

    JPanel namePanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
    namePanel.add(nameLabel);
    namePanel.add(editNameField);

    JLabel timeZoneLabel = new JLabel("Time Zone:");
    String regex = "[a-zA-Z_0-9]+/[a-zA-Z_0-9]+";
    String[] timeZones = Arrays.stream(TimeZone.getAvailableIDs())
        .filter(e -> e.matches(regex))
        .toArray(String[]::new);
    editTimezoneComboBox = new JComboBox<>(timeZones);
    editTimezoneComboBox.setSelectedItem(timeZone.getID());

    JPanel timeZonePanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
    timeZonePanel.add(timeZoneLabel);
    timeZonePanel.add(editTimezoneComboBox);

    GridBagConstraints constraints = new GridBagConstraints();
    constraints.fill = GridBagConstraints.HORIZONTAL;
    constraints.gridx = 0;
    constraints.gridy = 0;

    editCalendarPanel.add(namePanel, constraints);
    constraints.gridy = 1;
    editCalendarPanel.add(timeZonePanel, constraints);

    return editCalendarPanel;
  }

  private JScrollPane createCalendarScrollPane() {
    calendarList = new JList<>(calendarNames);
    calendarList.setFixedCellHeight(25);
    calendarList.setFixedCellWidth(160);
    calendarList.setBackground(Color.LIGHT_GRAY);
    calendarList.setBorder(new EmptyBorder(10, 10, 10, 10));

    JScrollPane calendarScrollPane = new JScrollPane(calendarList);
    calendarScrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);

    return calendarScrollPane;
  }

  private void showDayView(int dayOfMonth) {
    dayViewPanel.setDay(dayOfMonth);
    cardLayout.show(cardPanel, DAY_VIEW_CARD);
  }

  private void showMonthView() {
    cardLayout.show(cardPanel, MONTH_VIEW_CARD);
  }

  private void setTimeZoneLabel(TimeZone timeZone) {
    String text = "TIME ZONE: " + timeZone.getID();
    currentTimeZoneLabel.setText(text);
  }

  private GridBagConstraints getListPanelConstraints() {
    GridBagConstraints calendarListPanelConstraints = new GridBagConstraints();
    calendarListPanelConstraints.fill = GridBagConstraints.BOTH;
    calendarListPanelConstraints.gridx = 0;
    calendarListPanelConstraints.gridy = 0;
    calendarListPanelConstraints.insets = new Insets(10, 10, 10, 5);

    return calendarListPanelConstraints;
  }

  private GridBagConstraints getCardPanelConstraints() {
    GridBagConstraints cardViewPanelConstraints = new GridBagConstraints();
    cardViewPanelConstraints.fill = GridBagConstraints.BOTH;
    cardViewPanelConstraints.weightx = 1.0;
    cardViewPanelConstraints.weighty = 0.85;
    cardViewPanelConstraints.gridx = 0;
    cardViewPanelConstraints.gridy = 1;
    cardViewPanelConstraints.insets = new Insets(5, 10, 10, 10);

    return cardViewPanelConstraints;
  }

  private GridBagConstraints getMainPanelConstraints() {
    GridBagConstraints mainPanelConstraints = new GridBagConstraints();
    mainPanelConstraints.fill = GridBagConstraints.BOTH;
    mainPanelConstraints.weighty = 1.0;
    mainPanelConstraints.weightx = 1.0;
    mainPanelConstraints.gridx = 1;
    mainPanelConstraints.gridy = 0;
    mainPanelConstraints.insets = new Insets(10, 5, 10, 10);

    return mainPanelConstraints;
  }

  private GridBagConstraints getNavBarPanelConstraints() {
    GridBagConstraints navBarPanelConstraints = new GridBagConstraints();
    navBarPanelConstraints.fill = GridBagConstraints.BOTH;
    navBarPanelConstraints.weightx = 1.0;
    navBarPanelConstraints.weighty = 0.15;
    navBarPanelConstraints.gridx = 0;
    navBarPanelConstraints.gridy = 0;
    navBarPanelConstraints.insets = new Insets(10, 10, 5, 10);

    return navBarPanelConstraints;
  }
}
