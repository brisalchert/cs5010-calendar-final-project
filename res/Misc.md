## Changes

No changes to existing code

## Working Features

 For the GUI View, the following features are supported:
 - Creating Calendars with specified time zones. Time zones default to America/New_York.

 - Editing calendar name and calendar time zone supported.

 - Creating events in the specified calendar with required details i.e. subject, start date and time, end date and time. Defaults to an all-day event (starts at 0800hrs, ends at 1700hrs).
   Also supports creating repeating events on specified weekdays either for a set number of occurrences or until a specified date.
   Optional parameters include location, description, status.

 - Editing event details. Subject, location description, start date, end date, and status can be edited. Event end date and time must be edited before editing the start date and time in case of postponing the event, and the event start date and time must be edited before editing the end date and time in case of advancing the event.

 - Viewing event details.

For the command line interface, all of the above, plus the following features are supported:

- Viewing all the events on a particular day.

- Viewing all the events in a  particular time frame.

- Copying events between calendars or to a new timeline in the same calendar.

## Non-Working features

- Ability to view all the events in a day in the GUI view.