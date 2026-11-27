package event;
import model.Task;
public final class ConsoleLogListener implements TaskEventListener { public void onEvent(String eventType,Task task){System.out.println("EVENT " + eventType + " task=" + task.getId());} }
