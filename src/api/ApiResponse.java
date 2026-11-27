package api;
/** REST-like output: HTTP status plus a JSON-string body. */
public final class ApiResponse { private final int status; private final String body; public ApiResponse(int status,String body){this.status=status;this.body=body;} public int getStatus(){return status;} public String getBody(){return body;} public String toString(){return "HTTP "+status+"\n"+body;} }
