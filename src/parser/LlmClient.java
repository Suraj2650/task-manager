package parser;
/** Instructor-supplied production implementation makes the network call. */
public interface LlmClient { String complete(String prompt) throws Exception; }
