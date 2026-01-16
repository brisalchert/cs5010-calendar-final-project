package calendar.model;

/**
 * Enum for representing the status of a calendar's schedule at a given date and time.
 */
public enum Status {
  BUSY("Busy"),
  AVAILABLE("Available");

  private final String description;


  public String getDescription() {
    return description;
  }

  Status(String description) {
    this.description = description;
  }
}
