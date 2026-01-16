package calendar.controller.commands;

import calendar.model.CalendarModel;
import calendar.model.Event;
import calendar.model.TimeZoneCalendar;
import calendar.view.CalendarView;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Scanner;
import java.util.TimeZone;

/**
 * This class implements {@link CalendarModelCommand} and represents a command for exporting a
 * calendar to a .csv or .ics file that can be loaded into Google Calendar.
 */
public class ExportTimeZone extends Export implements CalendarModelCommand {
  /**
   * Constructs a new Export command with the given scanner for accessing input.
   *
   * @param scanner the scanner with the input
   */
  public ExportTimeZone(Scanner scanner) {
    super(scanner);
  }

  @Override
  public void execute(CalendarModel model, CalendarView view) throws InvalidCommandException {
    try {
      commandUtility.validateCommandSyntax(scanner, "cal");
      String fileName = scanner.next();
      TimeZoneCalendar calendar = model.getActiveCalendar();
      List<Event> allEvents = calendar.export(fileName);
      Path exportPath;

      String extension = fileName.substring(fileName.lastIndexOf('.') + 1);

      if (extension.equals("csv")) {
        exportPath = Path.of("res", fileName);
        writeToCsvFile(exportPath, allEvents);
      } else if (extension.equals("ical")) {
        fileName = fileName.substring(0, fileName.lastIndexOf('.')) + ".ics";
        exportPath = Path.of("res", fileName);
        writeToIcalFile(exportPath, allEvents, calendar.getTimeZone());
      } else {
        throw new InvalidCommandException(
            "Error: Cannot export to file of type '" + extension + "'"
        );
      }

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

  private void writeToIcalFile(Path filepath, List<Event> events, TimeZone timeZone)
      throws IOException {
    try (FileWriter fw = new FileWriter(filepath.toFile())) {
      fw.write("BEGIN:VCALENDAR\n"
          + "VERSION:2.0\n"
          + "PRODID:-//Northeastern//CalendarApp 1.0//EN\n"
      );

      for (Event event : events) {
        addEventToIcalResult(event, fw, timeZone);
      }

      fw.write("END:VCALENDAR\n");
    }
  }

  private void addEventToIcalResult(Event event, FileWriter fw, TimeZone timeZone)
      throws IOException {
    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMdd'T'HHmmss");
    fw.write("BEGIN:VEVENT\n");
    fw.write("SUMMARY:" + event.getSubject() + "\n");
    fw.write("DTSTART;TZID=" + timeZone.getID() + ":"
        + event.getStartDateTime().format(formatter) + "\n");
    fw.write("DTEND;TZID=" + timeZone.getID() + ":"
        + event.getEndDateTime().format(formatter) + "\n");
    if (!event.getDescription().isEmpty()) {
      fw.write("DESCRIPTION:" + event.getDescription() + "\n");
    }
    if (!event.getLocation().isEmpty()) {
      fw.write("LOCATION:" + event.getLocation() + "\n");
    }
    if (!event.getStatus().isEmpty()) {
      fw.write("CATEGORIES:" + event.getStatus() + "\n");
    }
    fw.write("END:VEVENT\n");
  }
}
