package parser;
import exception.*;
/** Deliberately narrow parser for the expected five-field JSON response. */
public final class LlmTaskParser implements TaskParser {
 private final LlmClient client; private final boolean requireApiKey;
 public LlmTaskParser(LlmClient client){this(client,true);}
 /** The second constructor is a local test seam; production code uses the one-argument constructor. */
 public LlmTaskParser(LlmClient client,boolean requireApiKey){this.client=client;this.requireApiKey=requireApiKey;}
 public ParsedTask parse(String text){ if(requireApiKey&&(System.getenv("LLM_API_KEY")==null||System.getenv("LLM_API_KEY").trim().isEmpty()))throw new ServiceUnavailableException("LLM_API_KEY is not configured"); try {String reply=client.complete("Today is "+java.time.LocalDate.now()+". Return JSON only with title, description, dueDate, priority, completed. Convert this task: "+text); return parseJson(reply);}catch(ApiException e){throw e;}catch(Exception e){throw new ModelUnavailableException("LLM request failed");} }
 private ParsedTask parseJson(String json){try{if(json==null||!json.trim().startsWith("{")||!json.trim().endsWith("}")||!hasField(json,"title")||!hasField(json,"description")||!hasField(json,"priority")||!hasField(json,"completed"))throw new IllegalArgumentException();return new ParsedTask(value(json,"title"),value(json,"description"),value(json,"dueDate"),value(json,"priority"),value(json,"completed"));}catch(Exception e){throw new ModelUnavailableException("LLM returned malformed JSON");}}
 private boolean hasField(String json,String name){return java.util.regex.Pattern.compile("\\\""+name+"\\\"\\s*:").matcher(json).find();}
 private String value(String json,String name){java.util.regex.Matcher m=java.util.regex.Pattern.compile("\\\""+name+"\\\"\\s*:\\s*(null|\\\"([^\\\"]*)\\\"|true|false)").matcher(json);if(!m.find())return null;return "null".equals(m.group(1))?null:(m.group(2)!=null?m.group(2):m.group(1));}
}
