package calendar.view.components;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;

/**
 * This class is responsible for creating the day view in the calendar
 * where the user can view all the events on a particular day.
 */
public class DayView extends JPanel {

  private final int hoursInDay = 24;
  private final JLabel dayLabel;

  /**
   * Constructor for the {@link DayView} panel. Creates a panel
   * with the hours of day and a back button to return to the
   * {@link MonthView} panel.
   */
  public DayView(Runnable onBackClicked) {

    this.setLayout(new BorderLayout());

    dayLabel = new JLabel("Day View");
    dayLabel.setHorizontalAlignment(JLabel.CENTER);
    dayLabel.setFont(dayLabel.getFont().deriveFont(18f));
    JPanel headerPanel = new JPanel(new BorderLayout());
    headerPanel.setPreferredSize(new Dimension(0, 40));
    headerPanel.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Color.BLACK));
    headerPanel.add(dayLabel, BorderLayout.CENTER);
    this.add(headerPanel, BorderLayout.NORTH);

    JPanel hoursPanel = new JPanel();
    hoursPanel.setBackground(Color.lightGray);
    hoursPanel.setPreferredSize(new Dimension(50, hoursInDay * 100));
    hoursPanel.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, Color.BLACK));
    hoursPanel.setLayout(new BoxLayout(hoursPanel, BoxLayout.Y_AXIS));

    for (int hour = 0; hour < hoursInDay; hour++) {
      JLabel hourLabel = new JLabel(String.format("%02d:00", hour));
      hourLabel.setHorizontalAlignment(JLabel.CENTER);
      hourLabel.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Color.LIGHT_GRAY));
      hourLabel.setPreferredSize(new Dimension(50, 100));
      hourLabel.setMinimumSize(new Dimension(50, 100));
      hourLabel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 100));
      hourLabel.setAlignmentX(CENTER_ALIGNMENT);
      hoursPanel.add(hourLabel);
    }

    JPanel contentPanel = new JPanel(new BorderLayout());
    contentPanel.add(hoursPanel, BorderLayout.WEST);

    JScrollPane scrollPane = new JScrollPane(contentPanel);
    scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);
    this.add(scrollPane, BorderLayout.CENTER);

    JPanel backButtonPanel = new JPanel();
    backButtonPanel.setPreferredSize(new Dimension(0, 50));
    backButtonPanel.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, Color.BLACK));

    JButton backButton = new JButton("Back");
    backButton.addActionListener(e -> {
      if (onBackClicked != null) {
        onBackClicked.run();
      }
    });
    backButtonPanel.add(backButton);
    this.add(backButtonPanel, BorderLayout.SOUTH);
  }

  /**
   * Sets the day being displayed in this view.
   *
   * @param dayOfMonth the day of the month to display
   */
  public void setDay(int dayOfMonth) {
    dayLabel.setText("Day " + dayOfMonth);
  }
}
