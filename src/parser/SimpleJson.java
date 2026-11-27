package parser;

import exception.BadGatewayException;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Small JDK-only helper for the limited flat JSON object requested from the LLM.
 * It is intentionally not a general-purpose JSON parser.
 */
public final class SimpleJson {
    private SimpleJson() { }

    public static String requiredValue(String json, String field) {
        if (!hasField(json, field)) {
            throw new BadGatewayException("LLM returned malformed JSON");
        }
        return value(json, field);
    }

    public static String optionalValue(String json, String field) {
        return hasField(json, field) ? value(json, field) : null;
    }

    private static boolean hasField(String json, String field) {
        return Pattern.compile("\\\"" + field + "\\\"\\s*:").matcher(json).find();
    }

    private static String value(String json, String field) {
        Matcher matcher = Pattern.compile("\\\"" + field + "\\\"\\s*:\\s*(null|\\\"([^\\\"]*)\\\"|true|false)").matcher(json);
        if (!matcher.find()) {
            throw new BadGatewayException("LLM returned malformed JSON");
        }
        return "null".equals(matcher.group(1)) ? null : matcher.group(2) != null ? matcher.group(2) : matcher.group(1);
    }
}
