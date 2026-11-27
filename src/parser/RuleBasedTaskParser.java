package parser;

import java.time.LocalDate;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Offline fallback for common prompts; intentionally limited and predictable. */
public final class RuleBasedTaskParser implements TaskParser {
    @Override
    public ParsedTask parse(String text, String todayText) {
        String clean = text == null ? "" : text.trim();
        String lower = clean.toLowerCase();
        LocalDate today = LocalDate.parse(todayText);
        String due = null;
        String recurrence = null;
        if (lower.contains("tomorrow")) {
            due = today.plusDays(1).toString();
        } else if (lower.contains("today")) {
            due = today.toString();
        } else if (lower.contains("every month") && (lower.contains("1st") || lower.contains("first"))) {
            LocalDate first = today.withDayOfMonth(1);
            due = (first.isAfter(today) ? first : first.plusMonths(1)).toString();
            recurrence = "MONTHLY";
        } else {
            Matcher date = Pattern.compile("(\\d{4}-\\d{2}-\\d{2})").matcher(clean);
            if (date.find()) {
                due = date.group(1);
            }
        }
        String title = clean.replaceAll("(?i)^remind me to\\s+", "")
                .replaceAll("(?i)tomorrow|today|on\\s+\\d{4}-\\d{2}-\\d{2}|on\\s+the\\s+(1st|first)\\s+of\\s+every\\s+month", "")
                .trim();
        if (title.isEmpty()) {
            title = clean;
        }
        return new ParsedTask(title, clean, due, recurrence);
    }
}
