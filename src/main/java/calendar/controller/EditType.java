package calendar.controller;

/**
 * This enum represents the types of edits that can be applied when editing events. The different
 * types determine which events of the same name will be edited when performing the operation.
 */
public enum EditType {
  THIS_EVENT,
  THIS_AND_SUBSEQUENT,
  WHOLE_SERIES
}
