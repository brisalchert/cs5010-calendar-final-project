package calendar.model;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.BiFunction;
import java.util.stream.Collectors;

/**
 * Class representing a simple calendar that implements the {@link Calendar} interface. A
 * SimpleCalendar contains instances of {@link Event} and functions similarly to existing
 * calendar apps such as Google Calendar.
 *
 * <p>Events can be created as single instances or as a series of events with a common subject and
 * start time. Events may be edited by providing an event instance with an identical subject, start
 * date, and start time as a means of identifying the corresponding event in the calendar to edit.
 * </p>
 *
 * <p>Edits can also be applied to all or some of the events that comprise a series. If the start
 * time of one or more events in a series is altered, those events will become part of a new
 * series defined by that start time.</p>
 *
 * <p>The calendar can return a list of events for a particular date or a time interval,
 * as well as export its contents to a .csv file that can be imported into Google Calendar.</p>
 */
public class SimpleCalendar implements Calendar {
  private final Map<LocalDate, List<EventNode>> eventMap;
  private String calendarName;
  private final Map<Character, DayOfWeek> weekdayMap;
  private final Map<EventProperty, BiFunction<AbstractEventBuilder, String, AbstractEventBuilder>>
      editMap;
  private final Map<String, EventNode> seriesMap;

  /**
   * Constructs a new SimpleCalendar containing no events.
   */
  public SimpleCalendar(String calendarName) {
    this.eventMap = new HashMap<>();
    this.calendarName = calendarName;
    this.weekdayMap = new HashMap<>();
    this.editMap = AbstractEventBuilder.getEditMap();
    this.seriesMap = new HashMap<>();

    initWeekdayMap();
  }

  /**
   * Returns all the events in this calendar as a single list.
   *
   * @return the list of events
   */
  protected List<Event> getAllEvents() {
    return eventMap.values()
        .stream()
        .flatMap(List::stream)
        .map(e -> e.event)
        .sorted(Comparator.comparing(Event::getStartDateTime).thenComparing(Event::getSubject))
        .collect(Collectors.toList());
  }

  @Override
  public String getName() {
    return this.calendarName;
  }

  @Override
  public void setName(String name) {
    this.calendarName = name;
  }

  @Override
  public void createEvent(Event event) throws IllegalArgumentException {
    processCreateEvent(event);
  }

  @Override
  public void createSeries(Event firstEvent, String weekdays, int numEvents)
      throws IllegalArgumentException {
    performSeriesChecks(firstEvent, weekdays);
    if (numEvents <= 0) {
      throw new IllegalArgumentException("Number of events must be greater than 0");
    }

    List<Event> seriesEvents = populateEvents(firstEvent, weekdays, numEvents);
    processCreateSeries(seriesEvents);
  }

  @Override
  public void createSeries(Event firstEvent, String weekdays, LocalDate endDate)
      throws IllegalArgumentException {
    performSeriesChecks(firstEvent, weekdays);
    if (endDate.isBefore(firstEvent.getStartDateTime().toLocalDate())) {
      throw new IllegalArgumentException("End date must be after the first event in the series");
    }

    List<Event> seriesEvents = populateEvents(firstEvent, weekdays, endDate);
    processCreateSeries(seriesEvents);
  }

  @Override
  public void editEvent(EventProperty property, Event event, String value)
      throws IllegalArgumentException {
    if (property == EventProperty.START || property == EventProperty.END) {
      if (timeEditInvalid(property, event, LocalDateTime.parse(value))) {
        throw new IllegalArgumentException("Invalid edit to event time");
      }
    }

    EventNode existingNode = getNodeFromEvent(event);

    if (existingNode == null) {
      throw new IllegalArgumentException("Event to edit does not exist");
    }

    Event existing = existingNode.event;
    Event edited = performEdit(property, existing, value);

    if (!existing.equals(edited) && eventExists(edited)) {
      throw new IllegalArgumentException("Cannot perform edit that creates a duplicate event");
    }

    EventNode editedNode = new EventNode(edited);

    updateSeriesOnEditSingleEvent(existingNode, editedNode);

    removeEventNodeFromMap(existingNode);
    addEventNodeToMap(editedNode);
  }

  @Override
  public void editEvents(EventProperty property, Event event, String value)
      throws IllegalArgumentException {
    if (property == EventProperty.START || property == EventProperty.END) {
      if (seriesTimeEditInvalid(property, event, LocalDateTime.parse(value))) {
        throw new IllegalArgumentException("Invalid edit to event time");
      }
    }

    EventNode start = getEditStartNode(event);

    processEditSeries(property, start, value);
  }

  @Override
  public void editSeries(EventProperty property, Event event, String value)
      throws IllegalArgumentException {
    if (property == EventProperty.START || property == EventProperty.END) {
      if (seriesTimeEditInvalid(property, event, LocalDateTime.parse(value))) {
        throw new IllegalArgumentException("Invalid edit to event time");
      }
    }

    EventNode start = seriesMap.get(getSeriesMapKey(event));

    if (start == null) {
      throw new IllegalArgumentException(
          "Cannot perform edit -- corresponding series does not exist"
      );
    }

    processEditSeries(property, start, value);
  }

  @Override
  public List<Event> getEvents(LocalDate date) {
    List<EventNode> eventsOnDate = eventMap.getOrDefault(date, Collections.emptyList());
    return eventsOnDate.stream().map(e -> e.event).collect(Collectors.toList());
  }

  @Override
  public List<Event> getEvents(LocalDateTime start, LocalDateTime end) {
    List<Event> result = new ArrayList<>();

    for (Map.Entry<LocalDate, List<EventNode>> entry : eventMap.entrySet()) {
      List<EventNode> eventNodes = entry.getValue();

      for (EventNode node : eventNodes) {
        Event event = node.event;
        if (event.getStartDateTime().isBefore(end)
            && event.getEndDateTime().isAfter(start)) {
          result.add(event);
        }
      }
    }
    result.sort(Comparator.comparing(Event::getStartDateTime));
    return result;
  }

  @Override
  public List<Event> export(String fileName) throws IllegalArgumentException {
    if (!fileName.endsWith(".csv")) {
      throw new IllegalArgumentException("Invalid file extension");
    }

    return getAllEvents();
  }

  @Override
  public String getStatus(LocalDateTime dateTime) {
    LocalDate searchDate = dateTime.toLocalDate();
    List<EventNode> eventsOnDate = eventMap.getOrDefault(searchDate, Collections.emptyList());

    for (EventNode node : eventsOnDate) {
      Event event = node.event;
      if (event.overlaps(dateTime)) {
        return Status.BUSY.getDescription();
      } else {
        return Status.AVAILABLE.getDescription();
      }
    }

    return Status.AVAILABLE.getDescription();
  }

  @Override
  public boolean eventExists(Event event) {
    List<EventNode> dateList = eventMap.getOrDefault(
        event.getStartDateTime().toLocalDate(),
        Collections.emptyList()
    );

    if (dateList.isEmpty()) {
      return false;
    }

    for (EventNode node : dateList) {
      Event existing = node.event;

      if (existing.equals(event)) {
        return true;
      }
    }

    return false;
  }

  private void initWeekdayMap() {
    weekdayMap.put('M', DayOfWeek.MONDAY);
    weekdayMap.put('T', DayOfWeek.TUESDAY);
    weekdayMap.put('W', DayOfWeek.WEDNESDAY);
    weekdayMap.put('R', DayOfWeek.THURSDAY);
    weekdayMap.put('F', DayOfWeek.FRIDAY);
    weekdayMap.put('S', DayOfWeek.SATURDAY);
    weekdayMap.put('U', DayOfWeek.SUNDAY);
  }

  private boolean seriesExists(Event event) {
    String identifier = getSeriesMapKey(event);

    return (seriesMap.containsKey(identifier));
  }

  private boolean timeEditInvalid(EventProperty property, Event event, LocalDateTime value) {
    if (property == EventProperty.START) {
      return !value.isBefore(event.getEndDateTime());
    } else {
      return !value.isAfter(event.getStartDateTime());
    }
  }

  private boolean seriesTimeEditInvalid(EventProperty property, Event event, LocalDateTime value)
      throws IllegalArgumentException {
    if (!value.toLocalDate().isEqual(event.getStartDateTime().toLocalDate())) {
      return true;
    }

    return timeEditInvalid(property, event, value);
  }

  private EventNode getNodeFromEvent(Event event) {
    List<EventNode> eventsOnDate = eventMap.getOrDefault(
        event.getStartDateTime().toLocalDate(),
        Collections.emptyList()
    );

    for (EventNode node : eventsOnDate) {
      Event existing = node.event;
      if (existing.equals(event)) {
        return node;
      }
    }

    return null;
  }

  private void addEventNodeToMap(EventNode eventNode) {
    LocalDate eventDate = eventNode.event.getStartDateTime().toLocalDate();
    List<EventNode> dateList = eventMap.computeIfAbsent(eventDate, k -> new LinkedList<>());
    dateList.add(eventNode);
  }

  private void removeEventNodeFromMap(EventNode eventNode) {
    LocalDate eventDate = eventNode.event.getStartDateTime().toLocalDate();
    List<EventNode> dateList = eventMap.get(eventDate);
    Objects.requireNonNull(dateList);
    dateList.remove(eventNode);
  }


  private Event performEdit(EventProperty property, Event event, String value) {
    BiFunction<AbstractEventBuilder, String, AbstractEventBuilder> func = editMap.get(property);

    return func.apply(
        getCopyBuilder(event),
        value
    ).build();
  }

  private Event performEditSeries(EventProperty property, Event event, String value) {
    if (property == EventProperty.START) {
      LocalTime newTime = LocalDateTime.parse(value).toLocalTime();
      LocalDateTime newValue = LocalDateTime.of(event.getStartDateTime().toLocalDate(), newTime);

      return performEdit(property, event, newValue.toString());
    }

    if (property == EventProperty.END) {
      LocalTime newTime = LocalDateTime.parse(value).toLocalTime();
      LocalDateTime newValue = LocalDateTime.of(event.getEndDateTime().toLocalDate(), newTime);

      return performEdit(property, event, newValue.toString());
    }

    return performEdit(property, event, value);
  }

  private boolean weekdaysInvalid(String weekdays) {
    char[] weekdayChars = weekdays.toCharArray();
    if (weekdayChars.length < 1) {
      return true;
    }

    for (char c : weekdayChars) {
      if (!weekdayMap.containsKey(c)) {
        return true;
      }
    }

    return false;
  }

  private void processCreateEvent(Event event) throws IllegalArgumentException {
    if (eventExists(event)) {
      throw new IllegalArgumentException("Cannot add duplicate event to calendar");
    }

    EventNode node = new EventNode(event);
    addEventNodeToMap(node);

    LocalDate startDate = event.getStartDateTime().toLocalDate();
    LocalDate endDate = event.getEndDateTime().toLocalDate();

    if (startDate.equals(endDate)) {
      if (seriesExists(event)) {
        linkNewSeriesNode(node);
      } else {
        addSeriesHead(node);
      }
    }
  }

  private void addSeriesHead(EventNode firstEventNode) {
    String key = getSeriesMapKey(firstEventNode.event);

    if (seriesMap.containsKey(key)) {
      throw new IllegalArgumentException("Duplicate key in series map: " + key);
    }

    seriesMap.put(key, firstEventNode);
  }

  private void removeSeriesHead(EventNode firstEventNode) {
    String key = getSeriesMapKey(firstEventNode.event);

    seriesMap.remove(key);
  }

  private String getSeriesMapKey(Event firstEvent) {
    String subject = firstEvent.getSubject();
    String startTime = firstEvent.getStartDateTime().toLocalTime().toString();
    return subject + startTime;
  }

  private void performSeriesChecks(Event firstEvent, String weekdays) {
    if (weekdaysInvalid(weekdays)) {
      throw new IllegalArgumentException("Invalid weekdays");
    }

    if (eventExists(firstEvent)) {
      throw new IllegalArgumentException("Cannot add duplicate event to calendar");
    }

    LocalDate startDate = firstEvent.getStartDateTime().toLocalDate();
    LocalDate endDate = firstEvent.getEndDateTime().toLocalDate();

    if (!startDate.equals(endDate)) {
      throw new IllegalArgumentException("Series events must start and end on the same day");
    }
  }

  private List<Event> populateEvents(Event firstEvent, String weekdays, int numEvents) {
    List<Event> events = new ArrayList<>();
    events.add(firstEvent);

    List<DayOfWeek> weekdayList = weekdayStringToList(weekdays);

    int weekdayIndex = getNextWeekdayIndex(firstEvent, weekdayList);

    int count = 1;
    Event previousEvent = firstEvent;

    while (count < numEvents) {
      DayOfWeek dayOfWeek = weekdayList.get(weekdayIndex);
      LocalDateTime start = previousEvent.getStartDateTime()
          .with(TemporalAdjusters.next(dayOfWeek));
      LocalDateTime end = previousEvent.getEndDateTime()
          .with(TemporalAdjusters.next(dayOfWeek));

      Event nextEvent = getCopyBuilder(previousEvent)
          .start(start)
          .end(end)
          .build();

      events.add(nextEvent);
      previousEvent = nextEvent;
      count++;
      weekdayIndex = (weekdayIndex + 1) % weekdayList.size();
    }

    return events;
  }

  private List<Event> populateEvents(Event firstEvent, String weekdays, LocalDate endDate) {
    List<Event> events = new ArrayList<>();
    events.add(firstEvent);

    List<DayOfWeek> weekdayList = weekdayStringToList(weekdays);

    int weekdayIndex = getNextWeekdayIndex(firstEvent, weekdayList);

    Event previousEvent = firstEvent;

    while (previousEvent.getStartDateTime().toLocalDate().isBefore(endDate)) {
      DayOfWeek dayOfWeek = weekdayList.get(weekdayIndex);
      LocalDateTime start = previousEvent.getStartDateTime()
          .with(TemporalAdjusters.next(dayOfWeek));
      LocalDateTime end = previousEvent.getEndDateTime()
          .with(TemporalAdjusters.next(dayOfWeek));

      if (start.toLocalDate().isAfter(endDate)) {
        break;
      }

      Event nextEvent = getCopyBuilder(previousEvent)
          .start(start)
          .end(end)
          .build();

      events.add(nextEvent);
      previousEvent = nextEvent;
      weekdayIndex = (weekdayIndex + 1) % weekdayList.size();
    }

    return events;
  }

  private List<DayOfWeek> weekdayStringToList(String weekdays) {
    List<DayOfWeek> enumWeekdays = new ArrayList<>();

    for (char c : weekdays.toCharArray()) {
      enumWeekdays.add(weekdayMap.get(c));
    }

    enumWeekdays.sort(Comparator.comparing(DayOfWeek::getValue));

    return enumWeekdays;
  }

  private int getNextWeekdayIndex(Event event, List<DayOfWeek> weekdays) {
    DayOfWeek first = event.getStartDateTime().getDayOfWeek();
    int weekdayIndex = 0;

    while (weekdayIndex < weekdays.size()
        && weekdays.get(weekdayIndex).getValue() <= first.getValue()) {
      weekdayIndex++;
    }

    return (weekdayIndex) % weekdays.size();
  }

  private List<EventNode> generateSeriesLinks(List<Event> events) {
    List<EventNode> nodes = new ArrayList<>();
    EventNode current = new EventNode(events.get(0));
    nodes.add(current);

    for (int index = 1; index < events.size(); index++) {
      EventNode next = new EventNode(events.get(index));
      next.prev = current;
      current.next = next;
      nodes.add(next);

      current = next;
    }

    return nodes;
  }

  private AbstractEventBuilder getCopyBuilder(Event event) {
    return SimpleEvent.getSimpleEventBuilder()
        .subject(event.getSubject())
        .start(event.getStartDateTime())
        .end(event.getEndDateTime())
        .description(event.getDescription())
        .location(event.getLocation())
        .status(event.getStatus());
  }

  private void processCreateSeries(List<Event> events) {
    for (Event event : events) {
      if (eventExists(event)) {
        throw new IllegalArgumentException(
            "Cannot create series which results in duplicate events"
        );
      }
    }

    List<EventNode> seriesNodes = generateSeriesLinks(events);
    addSeriesHead(seriesNodes.get(0));

    for (EventNode node : seriesNodes) {
      addEventNodeToMap(node);
    }
  }

  private void unlinkSeriesNode(EventNode node) {
    if (node.prev != null) {
      node.prev.next = node.next;
    }

    if (node.next != null) {
      node.next.prev = node.prev;
    }
  }

  private void linkNewSeriesNode(EventNode node) {
    EventNode head = seriesMap.get(getSeriesMapKey(node.event));

    if (node.event.getStartDateTime().isBefore(head.event.getStartDateTime())) {
      node.next = head;
      head.prev = node;

      removeSeriesHead(head);
      addSeriesHead(node);

      return;
    }

    EventNode before = getNodeBeforeNewNode(head, node);
    EventNode after = before.next;

    before.next = node;
    node.prev = before;

    if (after != null) {
      after.prev = node;
      node.next = after;
    }
  }

  private EventNode getNodeBeforeNewNode(EventNode head, EventNode newNode) {
    EventNode current = head;

    while (current.next != null) {
      EventNode next = current.next;

      if (next.event.getStartDateTime().isAfter(newNode.event.getStartDateTime())) {
        break;
      }

      current = next;
    }

    return current;
  }

  private void updateSeriesOnEditSingleEvent(EventNode existingNode, EventNode editedNode) {
    Event existing = existingNode.event;
    Event edited = editedNode.event;
    LocalTime oldTime = existing.getStartDateTime().toLocalTime();
    LocalTime newTime = edited.getStartDateTime().toLocalTime();
    boolean startModified = !oldTime.equals(newTime);
    boolean subjectModified = !existing.getSubject().equals(edited.getSubject());

    if (startModified || subjectModified) {
      if (seriesMap.containsKey(getSeriesMapKey(existing))) {
        if (existingNode.prev == null) {
          removeSeriesHead(existingNode);

          if (existingNode.next != null) {
            addSeriesHead(existingNode.next);
          }
        }

        unlinkSeriesNode(existingNode);
      }

      if (seriesMap.containsKey(getSeriesMapKey(edited))) {
        if (edited.getStartDateTime().toLocalDate().equals(edited.getEndDateTime().toLocalDate())) {
          linkNewSeriesNode(editedNode);
        }
      } else {
        addSeriesHead(editedNode);
      }
    }
  }

  private void updateSeriesOnEditSeries(EventNode start, Event firstEdited) {
    LocalTime oldTime = start.event.getStartDateTime().toLocalTime();
    LocalTime newTime = firstEdited.getStartDateTime().toLocalTime();
    boolean startModified = !oldTime.equals(newTime);
    boolean subjectModified = !start.event.getSubject().equals(firstEdited.getSubject());

    if (startModified || subjectModified) {
      if (start.prev == null) {
        removeSeriesHead(start);
      } else {
        start.prev.next = null;
        start.prev = null;
      }

      EventNode edited = new EventNode(firstEdited);
      edited.next = start.next;
      addSeriesHead(edited);
    }
  }

  private EventNode getEditStartNode(Event event) {
    EventNode head = seriesMap.get(getSeriesMapKey(event));

    if (head == null) {
      throw new IllegalArgumentException(
          "Invalid edit details -- corresponding series does not exist"
      );
    }

    return getSeriesNode(head, event);
  }

  private EventNode getSeriesNode(EventNode head, Event event) {
    EventNode start = head;

    while (start.next != null) {
      if (start.event.getStartDateTime().isEqual(event.getStartDateTime())
          || start.event.getStartDateTime().isAfter(event.getStartDateTime())) {
        break;
      }

      start = start.next;
    }

    if (!start.event.getStartDateTime().isEqual(event.getStartDateTime())) {
      throw new IllegalArgumentException(
          "Invalid edit details -- event with given start date does not exist in the series"
      );
    }

    return start;
  }

  private List<Event> getEditedEvents(EventProperty property, EventNode start, String value) {
    List<Event> editedEvents = new ArrayList<>();
    EventNode current = start;

    while (current != null) {
      editedEvents.add(performEditSeries(property, current.event, value));

      current = current.next;
    }

    return editedEvents;
  }

  private void replaceSeriesEvents(EventNode start, List<Event> editedEvents) {
    EventNode current = start;
    int index = 0;

    while (current != null) {
      removeEventNodeFromMap(current);
      current.event = editedEvents.get(index);
      addEventNodeToMap(current);

      current = current.next;
      index++;
    }
  }

  private void processEditSeries(EventProperty property, EventNode start, String value) {
    List<Event> editedEvents = getEditedEvents(property, start, value);

    EventNode current = start;

    for (Event editedEvent : editedEvents) {
      if (!current.event.equals(editedEvent) && eventExists(editedEvent)) {
        throw new IllegalArgumentException("Cannot perform edit that creates a duplicate event");
      }

      current = current.next;
    }

    updateSeriesOnEditSeries(start, editedEvents.get(0));

    replaceSeriesEvents(start, editedEvents);
  }
}
