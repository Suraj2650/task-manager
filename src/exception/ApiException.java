package exception;
import java.util.*;
public class ApiException extends RuntimeException {
    private final int status; private final String code; private final List<FieldIssue> details;
    public ApiException(int status,String code,String message){this(status,code,message,Collections.<FieldIssue>emptyList());}
    public ApiException(int status,String code,String message,List<FieldIssue> details){super(message);this.status=status;this.code=code;this.details=details;}
    public int getStatus(){return status;} public String getCode(){return code;} public List<FieldIssue> getDetails(){return details;}
}
