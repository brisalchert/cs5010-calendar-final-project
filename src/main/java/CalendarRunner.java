import calendar.controller.CalendarController;
import calendar.controller.CalendarGuiController;
import calendar.controller.TimeZoneCalendarController;
import calendar.model.CalendarModel;
import calendar.model.TimeZoneCalendarModel;
import calendar.view.CalendarGuiView;
import calendar.view.TimeZoneConsoleView;
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * This class instantiates the model, view, and controller for the calendar application and then
 * passes control to the controller to start the program. The model and controller for this runner
 * are expected work with a multiple-calendar model supporting different time zones. The main method
 * supports command line arguments for two alternate modes of running: interactive mode and
 * headless mode.
 *
 * <p>In interactive mode, the user enters commands one after another in the console, viewing
 * outputs immediately as each command is evaluated.</p>
 *
 * <p>In headless mode, the user provides a file name in the command line arguments. The file
 * is assumed to be located in the /res directory and should contain a list of commands to run
 * against the calendar application. The final command in the text file should be the "exit"
 * command.</p>
 *
 * <p>If no command line arguments are provided, the application instead launches a GUI for the
 * user to interact with. The controller for this GUI is event-driven and responds as necessary
 * to user requests initiated by interactions with the view.</p>
 */
public class CalendarRunner {
  /**
   * Instantiates the MVC objects for the calendar application and runs the controller with the
   * corresponding input object based on the provided command line arguments. For interactive mode,
   * the supplied input is the standard input stream (the console). For headless mode, the supplied
   * input is a {@link FileReader} object that reads from the file specified in the arguments.
   *
   * <p>The program will exit and print an error message if the command line arguments are
   * invalid according to the specifications.</p>
   *
   * <p>If no command line arguments are supplied, the program will default to interactive mode.</p>
   *
   * @param args the command line arguments
   */
  public static void main(String[] args) {
    CalendarRunner app = new CalendarRunner();
    app.run(args);
  }

  /**
   * Runs the calendar application with the given command line arguments.
   *
   * @param args the command line arguments
   */
  public void run(String[] args) {
    CalendarModel model = new TimeZoneCalendarModel();
    CalendarController controller;

    args = Arrays.stream(args).map(String::toLowerCase).toArray(String[]::new);

    if (args.length != 0) {
      if (!args[0].equals("--mode")) {
        System.err.println("Invalid arguments: expected first argument to be \"--mode\"");
        return;
      }

      switch (args[1]) {
        case "interactive":
          controller = new TimeZoneCalendarController(
              new InputStreamReader(System.in),
              model,
              new TimeZoneConsoleView()
          );
          controller.go();
          break;
        case "headless":
          if (args.length != 3) {
            System.err.println("Invalid arguments: expected 3 total arguments as follows: "
                + "--mode headless [filename]");
            return;
          }

          String fileName = args[2];

          Path filepath = Path.of("res", fileName);
          try (FileReader in = new FileReader(filepath.toFile())) {
            if (lastCommandNotExit(new FileReader(filepath.toFile()))) {
              throw new IllegalArgumentException("File must end with an 'exit' command");
            }

            controller = new TimeZoneCalendarController(
                in,
                model,
                new TimeZoneConsoleView());
            controller.go();
          } catch (IOException e) {
            System.err.println("File read error: " + filepath);
            return;
          } catch (IllegalArgumentException e) {
            System.err.println("Provided file is invalid: " + filepath + "\n" + e.getMessage());
          }
          break;
        default:
          System.err.println("Invalid arguments: expected second argument to be one of the "
              + "following: interactive | headless");
      }
    } else {
      controller = new CalendarGuiController(
          model,
          new CalendarGuiView()
      );
      controller.go();
    }
  }

  private boolean lastCommandNotExit(FileReader in) throws IOException {
    BufferedReader br = new BufferedReader(in);
    List<String> lines = br.lines().collect(Collectors.toList());
    br.close();

    return lines.isEmpty() || !lines.get(lines.size() - 1).equals("exit");
  }
}
