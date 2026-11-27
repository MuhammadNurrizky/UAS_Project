package com.uasscheduleai.scheduleai.planner;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.time.*;
import java.util.*;
import java.util.stream.*;

@RestController
@RequestMapping("/api")
public class PlannerController {
 private final ScheduleRepository schedules; private final TodoRepository todos; private final ChatClient chat;
 public PlannerController(ScheduleRepository s,TodoRepository t,ChatClient.Builder builder){schedules=s;todos=t;chat=builder.build();}
 @GetMapping("/dashboard") public Map<String,Object> dashboard(@RequestParam(defaultValue="") String date){LocalDate selected=date.isBlank()?LocalDate.now():LocalDate.parse(date); return Map.of("date",selected,"schedules",schedules.findAll().stream().filter(x->x.occursOn(selected)).toList(),"weeklySchedules",schedules.findAll(),"todos",todos.findByCompletedFalseOrderByDeadlineAsc());}
 @PostMapping("/schedules") @ResponseStatus(HttpStatus.CREATED) public Schedule createSchedule(@RequestBody ScheduleRequest r){return schedules.save(r.toEntity());}
 @PutMapping("/schedules/{id}") public Schedule updateSchedule(@PathVariable Long id,@RequestBody ScheduleRequest r){Schedule s=schedules.findById(id).orElseThrow();s.update(r.title(),r.notes(),r.recurrence(),r.days(),r.time(),r.startDate(),r.reminderMinutes());return schedules.save(s);}
 @DeleteMapping("/schedules/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) public void deleteSchedule(@PathVariable Long id){schedules.deleteById(id);}
 @PostMapping("/todos") @ResponseStatus(HttpStatus.CREATED) public Todo createTodo(@RequestBody TodoRequest r){return todos.save(r.toEntity());}
 @PutMapping("/todos/{id}") public Todo updateTodo(@PathVariable Long id,@RequestBody TodoRequest r){Todo t=todos.findById(id).orElseThrow();t.update(r.title(),r.notes(),r.deadline(),r.reminderMinutes());return todos.save(t);}
 @PatchMapping("/todos/{id}/complete") @ResponseStatus(HttpStatus.NO_CONTENT) public void complete(@PathVariable Long id){Todo t=todos.findById(id).orElseThrow();t.complete();todos.save(t);}
 @DeleteMapping("/todos/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) public void deleteTodo(@PathVariable Long id){todos.deleteById(id);}
 @PostMapping("/chat") public Map<String,String> chat(@RequestBody ChatRequest r){String scheduleContext=schedules.findAll().stream().map(s->String.format("%s (%s, hari=%s, jam=%s, mulai=%s, catatan=%s)",s.getTitle(),s.getRecurrence(),s.getDays(),s.getTime(),s.getStartDate(),s.getNotes())).collect(java.util.stream.Collectors.joining("; "));String todoContext=todos.findByCompletedFalseOrderByDeadlineAsc().stream().map(t->String.format("%s (tenggat=%s, catatan=%s)",t.getTitle(),t.getDeadline(),t.getNotes())).collect(java.util.stream.Collectors.joining("; "));String prompt="Anda adalah asisten penjadwalan. Gunakan konteks jadwal dan to-do aktif berikut untuk menjawab dalam Bahasa Indonesia secara praktis. Jadwal: "+scheduleContext+". To-do: "+todoContext+". Pertanyaan: "+r.message();String answer=chat.prompt().user(prompt).call().content();return Map.of("answer",answer==null?"Maaf, jawaban tidak tersedia.":answer);}
 public record ScheduleRequest(String title,String notes,Schedule.Recurrence recurrence,Set<DayOfWeek> days,LocalTime time,LocalDate startDate,Integer reminderMinutes){Schedule toEntity(){return new Schedule(title,notes,recurrence,days,time,startDate,reminderMinutes);}}
 public record TodoRequest(String title,String notes,LocalDateTime deadline,Integer reminderMinutes){Todo toEntity(){return new Todo(title,notes,deadline,reminderMinutes);}}
 public record ChatRequest(String message){}
}
