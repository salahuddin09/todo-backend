package com.todo.backend.todobackend.service;

import com.todo.backend.todobackend.model.Todo;
import com.todo.backend.todobackend.repository.TodoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.services.sqs.SqsClient;
import software.amazon.awssdk.services.sqs.model.*;
import software.amazon.awssdk.services.sqs.model.MessageAttributeValue;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.time.Duration;

@Service
public class TodoService {

    @Autowired
    private TodoRepository todoRepository;

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    @Autowired
    private SqsClient sqsClient;

    private static final String QUEUE_URL = "http://elasticmq:9324/000000000000/todo-queue";

    public List<Todo> getAllTodos() {
        List<Todo> todos = (List<Todo>) redisTemplate.opsForValue().get("todos");
        if (todos == null) {
            todos = todoRepository.findAll();
            redisTemplate.opsForValue().set("todos", todos, Duration.ofMinutes(10));
        }
        return todos;
    }

    public Todo createTodo(Todo todo) {
        Todo saved = todoRepository.save(todo);
        redisTemplate.delete("todos"); // invalidate cache
        sendMessage("TODO_CREATED", saved.getId(), "Title: " + saved.getTitle());
        return saved;
    }

    public Todo updateTodo(Long id, Todo todoDetails) {
        Todo todo = todoRepository.findById(id).orElseThrow();
        todo.setTitle(todoDetails.getTitle());
        todo.setCompleted(todoDetails.getCompleted());

        Todo updated = todoRepository.save(todo);
        redisTemplate.delete("todos");
        sendMessage("TODO_UPDATED", id, "Completed: " + todo.getCompleted());
        return updated;
    }

    public void deleteTodo(Long id) {
        Todo todo = todoRepository.findById(id).orElseThrow();
        todoRepository.deleteById(id);
        redisTemplate.delete("todos");
        sendMessage("TODO_DELETED", id, "Deleted: " + todo.getTitle());
    }

    private void sendMessage(String action, Long todoId, String details) {
        try {
            sqsClient.sendMessage(SendMessageRequest.builder()
                    .queueUrl(QUEUE_URL)
                    .messageBody(action + " | ID: " + todoId + " | " + details)
                    .messageAttributes(Map.of(
                            "EventType", MessageAttributeValue.builder()
                                    .dataType("String")
                                    .stringValue(action)
                                    .build(),
                            "TodoId", MessageAttributeValue.builder()
                                    .dataType("Number")
                                    .stringValue(todoId.toString())
                                    .build()
                    ))
                    .build());
            System.out.println("[Event] Sent to SQS: " + action + " (ID: " + todoId + ")");
        } catch (Exception e) {
            System.err.println(" Failed to send message to SQS: " + e.getMessage());
        }
    }
}

/*

import com.todo.backend.todobackend.model.Todo;
import com.todo.backend.todobackend.repository.TodoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

@Service
public class TodoService {

    @Autowired
    private TodoRepository todoRepository;

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    public Iterable<Todo> getAllTodos() {
        return todoRepository.findAll();
    }

    public Todo addTodo(String title) {
        Todo todo = new Todo(title);
        Todo saved = todoRepository.save(todo);

        // Publish event to Redis
        redisTemplate.convertAndSend("todo-channel", "ADDED:" + saved.getId());

        return saved;
    }

    public Todo toggleComplete(Long id) {
        Todo todo = todoRepository.findById(id).orElseThrow();
        todo.setCompleted(!todo.getCompleted());
        return todoRepository.save(todo);
    }

    public void deleteTodo(Long id) {
        todoRepository.deleteById(id);
        redisTemplate.convertAndSend("todo-channel", "DELETED:" + id);
    }
}
*/
