package parser;
import exception.*;
/** Deliberately narrow parser for the expected five-field JSON response. */
public final class LlmTaskParser implements TaskParser {
 private final LlmClient client; private final boolean requireApiKey;
 public LlmTaskParser(LlmClient client){this(client,true);}
 /** The second constructor is a local test seam; production code uses the one-argument constructor. */
 public LlmTaskParser(LlmClient client,boolean requireApiKey){this.client=client;this.requireApiKey=requireApiKey;}
 public ParsedTask parse(String text){ if(requireApiKey&&(System.getenv("LLM_API_KEY")==null||System.getenv("LLM_API_KEY").trim().isEmpty()))throw new ServiceUnavailableException("LLM_API_KEY is not configured"); try {String reply=client.complete("Today is "+java.time.LocalDate.now()+". Return JSON only with title, description, dueDate, priority, completed. Convert this task: "+text); return parseJson(reply);}catch(ApiException e){throw e;}catch(Exception e){throw new LlmGatewayException("LLM request failed");} }
 private ParsedTask parseJson(String json){try{if(json==null||!json.trim().startsWith("{")||!json.trim().endsWith("}"))throw new IllegalArgumentException();return new ParsedTask(SimpleJson.requiredValue(json,"title"),SimpleJson.requiredValue(json,"description"),SimpleJson.optionalValue(json,"dueDate"),SimpleJson.requiredValue(json,"priority"),SimpleJson.requiredValue(json,"completed"));}catch(ApiException e){throw e;}catch(Exception e){throw new LlmGatewayException("LLM returned malformed JSON");}}
}
