package calendar.controller.commands;

import calendar.model.Calendar;
import calendar.model.Event;
import calendar.view.CalendarView;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Scanner;

/**
 * This class implements {@link CalendarCommand} and represents a command for exporting a
 * calendar to a .csv file that can be loaded into Google Calendar.
 */
public class Export implements CalendarCommand {
  protected final Scanner scanner;
  protected final CommandUtility commandUtility;

  /**
   * Constructs a new Export command with the given scanner for accessing input.
   *
   * @param scanner the scanner with the input
   */
  public Export(Scanner scanner) {
    this.scanner = scanner;
    this.commandUtility = new CommandUtility();
  }

  @Override
  public void execute(Calendar model, CalendarView view) throws InvalidCommandException {
    try {
      commandUtility.validateCommandSyntax(scanner, "cal");
      String fileName = scanner.next();
      List<Event> allEvents = model.export(fileName);
      Path exportPath = Path.of("res", fileName);
      writeToCsvFile(exportPath, allEvents);

      Path absolutePath = Path.of(exportPath.toUri()).toAbsolutePath();
      view.displayFilePath(absolutePath);
    } catch (NoSuchElementException e) {
      throw new InvalidCommandException("Error: Improper command syntax -- command is incomplete");
    } catch (InvalidPathException e) {
      throw new InvalidCommandException("Error: File name is invalid");
    } catch (IOException e) {
      throw new InvalidCommandException("Error: I/O error while writing to file");
    } catch (IllegalArgumentException e) {
      throw new InvalidCommandException("Error: " + e.getMessage());
    }
  }

  /**
   * Writes the given list of events to the .csv file location at the given path.
   *
   * @param filepath the file path of the .csv file
   * @param events the list of events to export
   * @throws IOException if an error occurs while trying to access or write to the file
   */
  protected void writeToCsvFile(Path filepath, List<Event> events) throws IOException {
    try (FileWriter fw = new FileWriter(filepath.toFile())) {
      fw.write(
          "Subject, Start Date, Start Time, End Date, End Time, "
              + "All Day Event, Description, Location, Private\n"
      );

      for (Event event : events) {
        addEventToCsvResult(event, fw);
      }
    }
  }

  private void addEventToCsvResult(Event event, FileWriter fw) throws IOException {
    DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("hh:mm a");
    DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("MM/dd/yyyy");
    boolean allDay = (event.getStartDateTime().toLocalTime() == LocalTime.of(8, 0)
        && event.getEndDateTime().toLocalTime() == LocalTime.of(17, 0));
    boolean privateEvent = (event.getStatus().equals("Private"));

    fw.write(event.getSubject() + ", ");
    fw.write(event.getStartDateTime().toLocalDate().format(dateFormatter) + ", ");
    fw.write(event.getStartDateTime().toLocalTime().format(timeFormatter) + ", ");
    fw.write(event.getEndDateTime().toLocalDate().format(dateFormatter) + ", ");
    fw.write(event.getEndDateTime().toLocalTime().format(timeFormatter) + ", ");
    fw.write(allDay + ", ");
    fw.write(event.getDescription() + ", ");
    fw.write(event.getLocation() + ", ");
    fw.write(privateEvent + "\n");
  }


}
