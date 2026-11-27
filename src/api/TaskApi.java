package api;
import java.util.*; import model.*; import service.*; import parser.*; import exception.*;
/** Controller-like boundary. Each public method returns status + JSON and never leaks an exception. */
public final class TaskApi {
 private final TaskService service; private final TaskParser parser; private final BreakdownStrategy breakdown; private final IdempotencyStore idempotency;
 public TaskApi(TaskService s,TaskParser p,BreakdownStrategy b,IdempotencyStore i){service=s;parser=p;breakdown=b;idempotency=i;}
 public ApiResponse createTask(TaskRequest r,String key){return idempotent(key,fingerprint("create",r),new IdempotencyStore.Action(){public ApiResponse run(){return new ApiResponse(201,Json.task(service.create(r)));}});}
 public ApiResponse getTask(int id){try{return new ApiResponse(200,Json.task(service.get(id)));}catch(ApiException e){return ErrorResponseFactory.from(e);}catch(Exception e){return ErrorResponseFactory.unexpected(e);}}
 public ApiResponse listTasks(TaskQuery q){try{return new ApiResponse(200,Json.tasks(service.list(q)));}catch(ApiException e){return ErrorResponseFactory.from(e);}catch(Exception e){return ErrorResponseFactory.unexpected(e);}}
 public ApiResponse updateTask(int id,TaskRequest r){try{return new ApiResponse(200,Json.task(service.update(id,r)));}catch(ApiException e){return ErrorResponseFactory.from(e);}catch(Exception e){return ErrorResponseFactory.unexpected(e);}}
 public ApiResponse deleteTask(int id){try{service.delete(id);return new ApiResponse(200,"{\"message\":\"Task deleted\"}");}catch(ApiException e){return ErrorResponseFactory.from(e);}catch(Exception e){return ErrorResponseFactory.unexpected(e);}}
 public ApiResponse createSubtask(int parentId,TaskRequest r){try{return new ApiResponse(201,Json.task(service.createSubtask(parentId,r)));}catch(ApiException e){return ErrorResponseFactory.from(e);}catch(Exception e){return ErrorResponseFactory.unexpected(e);}}
 public ApiResponse listSubtasks(int parentId){try{return new ApiResponse(200,Json.tasks(service.listSubtasks(parentId)));}catch(ApiException e){return ErrorResponseFactory.from(e);}catch(Exception e){return ErrorResponseFactory.unexpected(e);}}
 public ApiResponse createTaskFromText(final String text,String key){return idempotent(key,"text|"+text,new IdempotencyStore.Action(){public ApiResponse run(){ParsedTask p=parser.parse(text,java.time.LocalDate.now().toString());TaskRequest r=new TaskRequest(p.getTitle(),p.getDescription(),"false",p.getDueDate(),"MEDIUM");try{return new ApiResponse(201,Json.task(service.create(r)));}catch(ValidationException e){throw new BadGatewayException("LLM parser returned invalid task data",e.getDetails());}}});}
 public ApiResponse breakDownTask(final int id,String key){return idempotent(key,"break|"+id,new IdempotencyStore.Action(){public ApiResponse run(){Task parent=service.get(id);return new ApiResponse(201,Json.tasks(service.createSubtasks(id,breakdown.breakdown(parent))));}});}
 public ApiResponse listByPriority(String level){try{return new ApiResponse(200,Json.tasks(service.listByPriority(level)));}catch(ApiException e){return ErrorResponseFactory.from(e);}catch(Exception e){return ErrorResponseFactory.unexpected(e);}}
 private ApiResponse idempotent(String key,String fp,IdempotencyStore.Action action){try{return idempotency.execute(key,fp,action);}catch(ApiException e){return ErrorResponseFactory.from(e);}catch(Exception e){return ErrorResponseFactory.unexpected(e);}}
 private String fingerprint(String op,TaskRequest r){if(r==null)return op+"|null";return op+"|"+r.getTitle()+"|"+r.getDescription()+"|"+r.getCompleted()+"|"+r.getDueDate()+"|"+r.getPriority();}
}
