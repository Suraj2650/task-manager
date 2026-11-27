package api;
import java.util.*; import model.Task; import exception.FieldIssue;
/** Tiny writer for this controlled API output; untrusted model input is never emitted before validation. */
public final class Json {
 private Json(){} public static String escape(String s){return s==null?"null":"\""+s.replace("\\","\\\\").replace("\"","\\\"").replace("\n","\\n").replace("\r","\\r")+"\"";}
 public static String task(Task t){return "{\"id\":"+t.getId()+",\"title\":"+escape(t.getTitle())+",\"description\":"+escape(t.getDescription())+",\"completed\":"+t.isCompleted()+",\"dueDate\":"+escape(t.getDueDate())+",\"priority\":"+escape(t.getPriority().name())+",\"parentId\":"+(t.getParentId()==null?"null":t.getParentId())+",\"createdAt\":"+t.getCreatedAt()+"}";}
 public static String tasks(List<Task> tasks){StringBuilder b=new StringBuilder("["); for(int i=0;i<tasks.size();i++){if(i>0)b.append(',');b.append(task(tasks.get(i)));} return b.append(']').toString();}
 public static String error(String code,String message,List<FieldIssue> issues){StringBuilder b=new StringBuilder("{\"error\":{\"code\":").append(escape(code)).append(",\"message\":").append(escape(message)).append(",\"details\":["); for(int i=0;i<issues.size();i++){FieldIssue x=issues.get(i);if(i>0)b.append(',');b.append("{\"field\":").append(escape(x.getField())).append(",\"issue\":").append(escape(x.getIssue())).append('}');} return b.append("]}}").toString();}
}
