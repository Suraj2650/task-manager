package parser;
import java.time.*; import java.time.format.*;
/** Offline fallback for common prompts; intentionally limited and predictable. */
public final class RuleBasedTaskParser implements TaskParser {
 public ParsedTask parse(String text){String clean=text==null?"":text.trim();String due=null;String lower=clean.toLowerCase();if(lower.contains("tomorrow"))due=LocalDate.now().plusDays(1).toString();else if(lower.contains("today"))due=LocalDate.now().toString();else {java.util.regex.Matcher m=java.util.regex.Pattern.compile("(\\d{4}-\\d{2}-\\d{2})").matcher(clean);if(m.find())due=m.group(1);} String title=clean.replaceAll("(?i)remind me to ","").replaceAll("(?i)tomorrow|today|on \\d{4}-\\d{2}-\\d{2}","").trim();if(title.isEmpty())title=clean;return new ParsedTask(title,clean,due,"MEDIUM","false"); }
}
