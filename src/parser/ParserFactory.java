package parser;
/** Strategy selection: API key chooses LLM parser; otherwise use local parser. */
public final class ParserFactory { private ParserFactory(){} public static TaskParser create(LlmClient client){String key=System.getenv("LLM_API_KEY");return key!=null&&!key.trim().isEmpty()&&client!=null?new LlmTaskParser(client):new RuleBasedTaskParser();} }
