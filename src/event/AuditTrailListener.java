package event;
import java.util.*; import model.Task;
public final class AuditTrailListener implements TaskEventListener { private final Map<String,Integer> counts=new HashMap<>(); public void onEvent(String eventType,Task task){counts.put(eventType,counts.containsKey(eventType)?counts.get(eventType)+1:1);} public int count(String event){return counts.containsKey(event)?counts.get(event):0;} }
