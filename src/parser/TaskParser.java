package parser;

/** Strategy boundary for converting plain text into untrusted task data. */
public interface TaskParser {
    ParsedTask parse(String text, String today);
}
