# Design Changes

The design changes made for this assignment can be found in the "CHANGES_README.md" file within the `/res` directory.

# Using the Calendar App

This document serves as the primary reference for creating and running the JAR file associated with the calendar application. Please follow the steps outlined below to make use of the application.

## Creating the JAR file

To create the jar file for the application, simply run the command `./gradlew jar` in the terminal. The created JAR file will be located in `build/libs`.

## Running the JAR file

To run the JAR file, use the command `java -jar build/libs/[jarName].jar`, where [jarName] is the name of the JAR file. By default, the name of the file will be `calendar-1.0.jar`. Thus, the command should be entered as follows:

`java -jar build/libs/calendar-1.0.jar`

Any command line arguments may be entered after the above command.

## Command Line Arguments

The calendar app supports one additional command line argument for setting the running mode of the application. This argument is denoted by the flag `--mode` followed by one of two running modes: `interactive` and `headless`. In interactive mode, the application accepts user input line-by-line from the terminal. Output is produced immediately for each line of input entered. The full command for running the application in interactive mode appears as follows:

`java -jar build/libs/calendar-1.0.jar --mode interactive`

In headless mode, the application takes another argument for the name of a text file from which to run a list of commands. The text file is expected to be located in the `/res` directory which exists at the root of the project. Thus, if the text file containing the commands is named `commands.txt`, it should be located at `/res/commands.txt`. The file should end with the "exit" command. The full command for running the application in headless mode appears as follows:

`java -jar build/libs/calendar-1.0.jar --mode headless [filename].txt`

where [filename] is the name of the text file without the .txt file extension.

## Example Commands

The calendar supports several commands related to creating and editing calendars, as well as creating, editing, and viewing events. Below are some examples of how to use the supported commands.

### Use

The "use" command allows specifying a calendar to use as the active calendar when performing any event-related operations. Note that you must create a calendar with the "create" command before you can use it.

**Syntax:**

`use calendar --name <calendarName>`

**Examples:**

`use calendar --name calendar1` - sets the calendar with name "calendar1" as the active calendar.

### Create

The "create" command allows creating a new calendar or creating new events in the active calendar, either individually or as a series of events.

**Syntax:** 

`create calendar --name <calendarName> --timezone <Area/Location>`

The above command creates a new calendar with the given name and time zone. Names that contain multiple words should be surrounded by double quotes. Example: `"Multiple Word Name"`. The time zone should be one of the time zone IDs specified by the IANA Time Zone Database Format found here: <https://en.wikipedia.org/wiki/List_of_tz_database_time_zones>. The format is "Area/Location", with some examples being "America/New_York", "Europe/London", and "Australia/Sydney".

`create event <subject> on <dateString> [repeats <weekdays> (for <numTimes>) | (until <dateString>)]`

OR

`create event <subject> from <dateStringTtimeString> to <dateStringTtimeString> [repeats <weekdays> (for <numTimes>) | (until <dateString>)]`

Subjects that contain multiple words should be surrounded by double quotes. Example: `"Multiple word subject"`.

The `<weekdays>` field should be a string of concatenated characters that represent the weekdays the event repeats on. The character representations are as follows: 'M' for Monday, 'T' for Tuesday, 'W' for Wednesday, 'R' for Thursday, 'F' for Friday, 'S' for Saturday, and 'U' for Sunday.

**Examples:**

`create calendar --name calendar1 --timezone America/New_York` - creates a calendar with the name "calendar1" and a time zone corresponding to New York City in the United States.

`create event Meeting from 2025-12-14T09:00 to 2025-12-14T11:00` - creates an event in the active calendar with subject "Meeting" on December 14th, 2025 from 9:00 am to 11:00 pm.

`create event "Spring Semester Classes" on 2026-01-19 repeats MWF until 2026-05-04` - creates a series of events in the active calendar each with subject "Spring Semester Classes", a default starting time of 8:00 am, and a default ending time of 5:00 pm. The first event occurs on January 19th, 2026, and subsequent events repeat on Mondays, Wednesdays, and Fridays until May 4th, 2026 (inclusive).

### Edit

The "edit" command allows editing the properties of a calendar or editing the properties of existing events in the active calendar. Users may edit singular events or some or all events in a series.

**Syntax:**

`edit calendar --name <calendarName> --property <property> <newPropertyValue>`

The `<property>` field specifies the calendar property to edit and may be one of the following: "name", or "timezone". Editing the time zone of a calendar does not alter the times of its events. Rather, the events are assumed to be in the new time zone.

`edit event <property> <subject> from <dateStringTtimeString> to <dateStringTtimeString> with <newPropertyValue>`

OR

`edit (events | series) <property> <subject> from <dateStringTtimeString> with <newPropertyValue>`

The `<property>` field specifies the event property to edit and may be one of the following: "start", "end", "subject", "description", "status", or "location".

The "edit events" variation edits the identified event and all subsequent events in its series. The "edit series" variation edits all events in the identified event's series. Note that series are identified by their starting time, and thus editing the starting time of events in a series will remove them from that series.

**Examples:**

`edit calendar --name calendar1 --property timezone America/Los_Angeles` - Edits the time zone of the calendar with name "calendar1" to correspond to the time in Los Angeles. Note that this does not change the times of the events within the calendar.

`edit event description Meeting from 2025-12-14T09:00 to 2025-12-14T11:00 with "Discuss budget"` - edits the event in the active calendar with subject "Meeting" starting at 9:00 am on December 14th, 2025 to have the description "Discuss budget".

`edit events start "Spring Semester Classes" from 2026-02-23T08:00 with 2026-02-23T10:00` - edits the event in the active calendar with subject "Spring Semester Classes" starting at 8:00 am on February 23, 2026 to have a new starting time of 10:00 am. Also edits all subsequent events in the series to have a starting time of 10:00 am on their respective dates.

### Copy

The "copy" command allows copying one or more events from one calendar to another calendar (or the same calendar). Both calendars must exist beforehand, and this command will not allow copy operations that create duplicate events in the target calendar.

**Syntax:**

`copy event <eventName> on <dateStringTtimeString> --target <calendarName> to <dateStringTtimeString>`

Copies the single event from the active calendar with subject `<eventName>` and the given start date/time to the calendar with name `<calendarName>` with the given new start date/time.

`copy events on <dateString> --target <calendarName> to <dateString>`

Copies all events from the active calendar on the given date to the calendar with name `<calendarName>` on the given new date. Note that this command will adjust the dates/times of events accordingly if the two calendars have different time zones.

`copy events between <dateString> and <dateString> --target <calendarName> to <dateString>`

Copies all events from the active calendar in the given interval of dates (inclusive) to the calendar with name `<calendarName>` with the new interval starting on the provided date. Note that this command will adjust the dates/times of events accordingly if the two calendars have different time zones. Any event that overlaps the interval (partially or completely) will be included in the operation.

**Examples:**

`copy event Meeting on 2026-01-05T08:00 --target calendar2 to 2026-01-06T09:00` - Copies the event from the active calendar with subject "Meeting" starting at 8:00 am on January 5th, 2026 to the calendar with name "calendar2" with a new starting date/time of 9:00 am on January 6th, 2026.

`copy events on 2026-03-12 --target calendar2 to 2026-03-15` - Copies all events from the active calendar on the date of March 12th, 2026 to the calendar with name "calendar2", placing the new events on March 15th, 2026. The actual dates/times of the events may vary if calendar2 has a different time zone than the active calendar.

`copy events between 2026-03-12 and 2026-03-15 --target calendar2 to 2026-03-20` - Copies all events from the active calendar that overlap the interval between March 12th, 2026 and March 15th, 2026 to the calendar with name "calendar2", placing the new events such that their range of dates starts on March 20th, 2026. The actual dates/times of the events may vary if calendar2 has a different time zone than the active calendar.

### Print

The "print" command allows printing events on a particular date in the active calendar or in an interval of time in the calendar (partly or completely).

**Syntax:**

`print events (on <dateString>) | (from <dateStringTtimeString> to <dateStringTtimeString>`

**Examples:**

`print events on 2025-12-14` - prints all events in the active calendar that occur on December 14th, 2025.

`print events from 2026-01-19T05:00 to 2026-02-23T22:00` - prints all events in the active calendar that occur partly or completely in the interval from January 19th, 2026 at 5:00 am to February 23, 2026 at 10:00 pm.

### Show Status

The "show status" command displays the status of the active calendar for a particular date and time. The status will be either "busy" or "available" depending on whether an event overlaps the date and time.

**Syntax:**

`show status on <dateStringTtimeString>`

**Examples:**

`show status on 2025-12-14T10:00` - displays the status of the active calendar for December 14th, 2025 at 10:00 am.

### Export

The "export" command exports the active calendar with all of its events to a .csv or .ics file that can be imported into Google Calendar. Exported files will be located in the `/res` directory.

**Syntax:**

`export cal [fileName].csv`

OR

`export cal [fileName].ical`

where [fileName] is the name for the new file without the file extension. Note that you must specify a file extension of ".ical" for a file in iCal format, although the actual file generated will have an extension of .ics.

**Examples:**

`export cal spring-calendar.csv` - exports the active calendar to a file called `spring-calendar.csv` that can be imported into Google Calendar.

### Exit

The "exit" command simply terminates the program so that it stops listening for inputs. Text files passed to the program in headless mode should end with this command. In interactive mode, the user can simply input `exit` to exit the program.

## Graphical User Interface

- Creating calendar: Click on "Create Calendar" button, which brings up a pop-up window where the user can input the name of the calendar and select the timezone from a dropdown menu.

- Editing calendar: Click on calendar to be edited, then click on "Edit Selected Calendar" button, which brings up a pop-up window where the user can enter the new details of the calendar

- Navigating between calendars: A panel shows the list of calendars. Click on the desired calendar to switch to it.

- Navigating to other months and years: The calendar by default shows the current month of the current year. Clicking the "Previous" and "Next" buttons surrounding the name of the month display the previous and next month respectively. Similarly clicking the "Previous" and "Next" buttons surrounding the year display that month for the previous and next years.

- Creating an event: Click on the empty space for a particular day, which will bring up a pop-up window where the user can enter the desired details for creating an event. Note that the subject, start date, and end date are required parameters. Defaults to an all-day event, which starts at 0800hrs and ends at 1700hrs. 
  For creating a recurring event, click on the "Repeats" checkbox which shows additional information regarding the days on which the event repeats and an option of selecting the number of occurrences of repetitions or the day until which the occurrences repeat. Optional parameters include the location, description, and status of the event.
  The "Calendar" dropdown menu provides functionality for adding the event to one of the given calendars. Press "Submit" to add the event or "Cancel" to cancel the operation.

- Editing an event: After an event is created, it will be visible in the grid. To edit an event, click on the event to be edited, which brings up a pop-up frame containing an "Edit" button and a "Close" button. The "Edit" button when clicked brings up a pop-up window where the user can edit the desired details.
  In case of recurring events, a menu at the bottom of the window enables the user to edit just that occurrence of the event, that and subsequent occurrences, or all occurrences of the event.
  Click on "Submit" to edit the event or "Close" to cancel the edit operation.