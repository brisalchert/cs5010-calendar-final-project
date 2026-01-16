import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

/**
 * This abstract class represents the tests for a calendar application using an MVC architecture.
 * Concrete classes may make use of these common tests by overriding the abstract method for
 * running the program, {@link CalendarEndToEndTest#runMain(String[])}.
 */
public abstract class CalendarEndToEndTest {
  protected ByteArrayOutputStream out;
  protected ByteArrayOutputStream err;
  protected final String lineSeparator = System.lineSeparator();
  protected String input;

  /**
   * Runs the main method of the MVC program under test.
   *
   * @param args the command line arguments for the program
   */
  protected abstract void runMain(String[] args);

  /**
   * Initialize the output streams and /res directory before each test.
   */
  @Before
  public void setUp() {
    out = new ByteArrayOutputStream();
    System.setOut(new PrintStream(out));

    err = new ByteArrayOutputStream();
    System.setErr(new PrintStream(err));

    input = "";

    createResDirectory();
  }

  /**
   * Remove any generated files after each test.
   */
  @After
  public void tearDown() {
    String[] filePaths = {
        "google-calendar.csv",
        "google-calendar.ics",
        "test.txt",
        "invalid"
    };

    for (String filepath : filePaths) {
      File calendarFile = new File(Path.of("res", filepath).toUri());

      if (calendarFile.exists()) {
        assertTrue(calendarFile.delete());
      }
    }
  }

  @Test
  public void testHeadlessRunningMode() {
    Path filepath = Path.of("res", "test.txt");

    input += "create event \"Study Session\" from 2026-03-17T18:00 to "
        + "2026-03-17T19:30 repeats MTWRF for 6 times\n"
        + "print events on 2026-03-18\n"
        + "exit\n";

    try (FileWriter fw = new FileWriter(filepath.toFile())) {
      fw.write(input);
    } catch (IOException e) {
      fail(e.getMessage());
    }

    runMain(new String[] {"--mode", "headless", "test.txt"});

    String expected = "- \"Study Session\" starting at 18:00, ending at 19:30" + lineSeparator;
    assertEquals(expected, out.toString());
  }

  @Test
  public void testHeadlessRunningModeInvalidCommands() {
    Path filepath = Path.of("res", "test.txt");

    input += "create event \"Study Session\" from 2026-03-17T18:00 to "
        + "2026-03-17T19:30 repeats MTWRF for 6 times\n"
        + "print events 2026-03-18\n"
        + "create event meeting start 2026-03-21T08:00 end 2026-03-12T10:00\n"
        + "exit\n";

    try (FileWriter fw = new FileWriter(filepath.toFile())) {
      fw.write(input);
    } catch (IOException e) {
      fail(e.getMessage());
    }

    runMain(new String[] {"--mode", "headless", "test.txt"});

    String expected = "Error: Improper command syntax -- expected "
        + "'from' or 'on' after 'print events'" + lineSeparator + lineSeparator
        + "Error: Improper command syntax -- expected 'from' or 'on' after 'create event' with "
        + "subject: 'meeting'" + lineSeparator + lineSeparator;
    assertEquals(expected, out.toString());
  }

  @Test
  public void testHeadlessNoExitCommand() {
    Path filepath = Path.of("res", "test.txt");

    input += "create event \"Study Session\" from 2026-03-17T18:00 to "
        + "2026-03-17T19:30 repeats MTWRF for 6 times\n"
        + "print events on 2026-03-18\n";

    try (FileWriter fw = new FileWriter(filepath.toFile())) {
      fw.write(input);
    } catch (IOException e) {
      fail(e.getMessage());
    }

    runMain(new String[] {"--mode", "headless", "test.txt"});

    String expected = "Provided file is invalid: " + filepath + "\n"
        + "File must end with an 'exit' command" + lineSeparator;
    assertEquals(expected, err.toString());
  }

  @Test
  public void testHeadlessEmptyFile() {
    Path filepath = Path.of("res", "test.txt");

    try (FileWriter fw = new FileWriter(filepath.toFile())) {
      fw.write("");
    } catch (IOException e) {
      fail(e.getMessage());
    }

    runMain(new String[] {"--mode", "headless", "test.txt"});

    String expected = "Provided file is invalid: " + filepath + "\n"
        + "File must end with an 'exit' command" + lineSeparator;
    assertEquals(expected, err.toString());
  }

  @Test
  public void testInvalidModeArgument() {
    runMain(new String[] {"input-mode", "headless", "commands.txt"});

    String expected = "Invalid arguments: expected first argument to be \"--mode\"" + lineSeparator;
    assertEquals(expected, err.toString());
  }

  @Test
  public void testInteractiveMode() {
    input += "create event \"Study Session\" from 2026-03-17T18:00 to "
        + "2026-03-17T19:30 repeats MTWRF for 6 times\n"
        + "print events on 2026-03-18\n"
        + "exit\n";
    ByteArrayInputStream in = new ByteArrayInputStream(input.getBytes());
    System.setIn(in);
    runMain(new String[] {"--mode", "interactive"});

    String expected = "- \"Study Session\" starting at 18:00, ending at 19:30" + lineSeparator;
    assertEquals(expected, out.toString());
  }

  @Test
  public void testArgumentsCaseInsensitive() {
    input += "create event \"Study Session\" from 2026-03-17T18:00 to "
        + "2026-03-17T19:30 repeats MTWRF for 6 times\n"
        + "print events on 2026-03-18\n"
        + "exit\n";
    ByteArrayInputStream in = new ByteArrayInputStream(input.getBytes());
    System.setIn(in);
    runMain(new String[] {"--MODE", "iNTerActIve"});

    String expected = "- \"Study Session\" starting at 18:00, ending at 19:30" + lineSeparator;
    assertEquals(expected, out.toString());
  }

  @Test
  public void testEventLiesPartiallyInInterval() {
    input += "create event \"Study Session\" from 2026-03-17T18:00 to "
        + "2026-03-17T19:30 repeats MTWRF for 6 times\n"
        + "print events from 2026-03-18T19:00 to 2026-03-20T18:01\n"
        + "exit\n";
    ByteArrayInputStream in = new ByteArrayInputStream(input.getBytes());
    System.setIn(in);
    runMain(new String[] {"--mode", "interactive"});

    String expected = "- \"Study Session\" starting on 2026-03-18 at 18:00, "
        + "ending on 2026-03-18 at 19:30" + lineSeparator
        + "- \"Study Session\" starting on 2026-03-19 at 18:00, "
        + "ending on 2026-03-19 at 19:30" + lineSeparator
        + "- \"Study Session\" starting on 2026-03-20 at 18:00, "
        + "ending on 2026-03-20 at 19:30" + lineSeparator;
    assertEquals(expected, out.toString());
  }

  @Test
  public void testInvalidFileName() {
    runMain(new String[] {"--mode", "headless", "nofile.txt"});

    String expected = "File read error: "
        + Path.of("res", "nofile.txt")
        + lineSeparator;
    assertEquals(expected, err.toString());
  }

  @Test
  public void testTooManyArguments() {
    runMain(new String[] {"--mode", "headless", "commands.txt", "extra"});

    String expected = "Invalid arguments: expected 3 total arguments as follows: "
        + "--mode headless [filename]" + lineSeparator;
    assertEquals(expected, err.toString());
  }

  @Test
  public void testNoArguments() {
    input += "create event \"Study Session\" from 2026-03-17T18:00 to "
        + "2026-03-17T19:30 repeats MTWRF for 6 times\n"
        + "print events on 2026-03-18\n"
        + "exit\n";
    ByteArrayInputStream in = new ByteArrayInputStream(input.getBytes());
    System.setIn(in);
    runMain(new String[] {});

    String expected = "- \"Study Session\" starting at 18:00, ending at 19:30" + lineSeparator;
    assertEquals(expected, out.toString());
  }

  @Test
  public void testInvalidRunningMode() {
    runMain(new String[] {"--mode", "invalid", "commands.txt"});

    String expected = "Invalid arguments: expected second argument to be one of the "
        + "following: interactive | headless" + lineSeparator;
    assertEquals(expected, err.toString());
  }

  @Test
  public void testWriteToInvalidPath() {
    String invalidPath = "invalid";
    input += "create event \"Study Session\" from 2026-03-17T18:00 to "
        + "2026-03-17T19:30 repeats MTWRF for 6 times\n"
        + "export cal " + invalidPath + "\n"
        + "exit\n";
    ByteArrayInputStream in = new ByteArrayInputStream(input.getBytes());
    System.setIn(in);

    runMain(new String[] {"--mode", "interactive"});

    String expected = "Error: Invalid file extension" + lineSeparator + lineSeparator;
    assertEquals(expected, out.toString());
  }

  @Test
  public void testInvalidWeekdays() {
    input += "create event \"Study Session\" from 2026-03-17T18:00 to "
        + "2026-03-17T19:30 repeats QXY for 6 times\n"
        + "exit\n";
    ByteArrayInputStream in = new ByteArrayInputStream(input.getBytes());
    System.setIn(in);

    runMain(new String[] {"--mode", "interactive"});

    String expected = "Error: Invalid weekdays" + lineSeparator + lineSeparator;
    assertEquals(expected, out.toString());
  }

  @Test
  public void testInvalidTimeEdit() {
    input += "create event \"Study Session\" from 2026-03-17T18:00 to "
        + "2026-03-17T19:30 repeats MWF for 6 times\n"
        + "edit series start \"Study Session\" from 2026-03-17T18:00 with 2026-03-17T20:00\n"
        + "exit\n";
    ByteArrayInputStream in = new ByteArrayInputStream(input.getBytes());
    System.setIn(in);

    runMain(new String[] {"--mode", "interactive"});

    String expected = "Error: Invalid edit to event time" + lineSeparator + lineSeparator;
    assertEquals(expected, out.toString());
  }

  @Test
  public void testExportToFile() {
    input += "create event \"Study Session\" from 2026-03-17T18:00 to "
        + "2026-03-17T19:30 repeats MTWRF for 6 times\n"
        + "create event Seminar on 2026-01-04\n"
        + "create event Meeting from 2026-01-04T08:00 to 2026-01-04T10:00\n"
        + "export cal google-calendar.csv\n"
        + "exit\n";
    ByteArrayInputStream in = new ByteArrayInputStream(input.getBytes());
    System.setIn(in);
    runMain(new String[] {"--mode", "interactive"});

    int fileNameIndex = out.toString().indexOf(Path.of("res").toString());
    String output = out.toString().substring(0, 21) + out.toString().substring(fileNameIndex);

    Path resultPath = Path.of("res", "google-calendar.csv");
    String expected = "Calendar exported to " + resultPath
        + lineSeparator + lineSeparator;
    assertEquals("", expected, output);

    List<String> lines = getResultLines(resultPath);
    List<String> expectedLines = getExportExpectedResult();
    assertEquals(expectedLines, lines);
  }

  private List<String> getExportExpectedResult() {
    List<String> expectedLines = new ArrayList<>();
    expectedLines.add(
        "Subject, Start Date, Start Time, End Date, End Time, All Day Event, Description, "
            + "Location, Private");
    expectedLines.add(
        "Study Session, 03/24/2026, 06:00 PM, 03/24/2026, 07:30 PM, false, , , false");
    expectedLines.add(
        "Study Session, 03/23/2026, 06:00 PM, 03/23/2026, 07:30 PM, false, , , false");
    expectedLines.add("Seminar, 01/04/2026, 08:00 AM, 01/04/2026, 05:00 PM, true, , , false");
    expectedLines.add("Meeting, 01/04/2026, 08:00 AM, 01/04/2026, 10:00 AM, false, , , false");
    expectedLines.add(
        "Study Session, 03/20/2026, 06:00 PM, 03/20/2026, 07:30 PM, false, , , false");
    expectedLines.add(
        "Study Session, 03/19/2026, 06:00 PM, 03/19/2026, 07:30 PM, false, , , false");
    expectedLines.add(
        "Study Session, 03/18/2026, 06:00 PM, 03/18/2026, 07:30 PM, false, , , false");
    expectedLines.add(
        "Study Session, 03/17/2026, 06:00 PM, 03/17/2026, 07:30 PM, false, , , false");

    expectedLines.sort(String::compareTo);

    return expectedLines;
  }

  private List<String> getResultLines(Path resultPath) {
    List<String> lines = new ArrayList<>();

    try (FileReader fileReader = new FileReader(resultPath.toString())) {
      Scanner scanner = new Scanner(fileReader);

      while (scanner.hasNextLine()) {
        String line = scanner.nextLine();
        lines.add(line);
      }
    } catch (IOException e) {
      fail(e.getMessage());
    }

    lines.sort(String::compareTo);

    return lines;
  }

  private void createResDirectory() {
    Path directory = Path.of("res");
    if (!Files.exists(directory)) {
      try {
        Files.createDirectories(directory);
      } catch (IOException e) {
        fail(e.getMessage());
      }
    }
  }
}
