package com.example.MyTodoApp.Controller;

import com.example.MyTodoApp.Service.TodoService;
import com.example.MyTodoApp.models.Todo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("api/mytodo")
@Slf4j
public class TodoController {

    @Autowired
    private TodoService todoService;

    @PostMapping("/create")
    public ResponseEntity<Todo> createTodo(@RequestBody Todo todo) {
        log.info("Request to create Todo: {}", todo);
        Todo createdTodo = todoService.createTodos(todo);
        log.info("Todo created successfully with ID: {}", createdTodo.getId());
        return ResponseEntity.status(HttpStatus.CREATED).body(createdTodo);
    }

//    @GetMapping
//    public List<Todo> getAllTodos() {
//        log.info("Request to fetch all todos");
//        List<Todo> todos = todoService.getAllTodos();
//        log.info("Fetched {} todos", todos.size());
//        return todos;
//    }

    @GetMapping("/{id}")
    public ResponseEntity<Todo> getById(@PathVariable Long id) {
        log.info("Request to fetch Todo by ID: {}", id);
        return todoService.getById(id)
                .map(todo -> {
                    log.info("Todo found: {}", todo);
                    return ResponseEntity.ok(todo);
                })
                .orElseGet(() -> {
                    log.warn("Todo not found with ID: {}", id);
                    return ResponseEntity.notFound().build();
                });
    }

    @PutMapping("/update")
    public ResponseEntity<Todo> updateTodo(@RequestBody Todo todo) {
        log.info("Request to update Todo: {}", todo);
        Todo updatedTodo = todoService.updateTodos(todo);
        log.info("Todo updated successfully: {}", updatedTodo);
        return ResponseEntity.ok(updatedTodo);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteById(@PathVariable Long id) {
        log.info("Request to delete Todo with ID: {}", id);
        todoService.deleteTodos(id);
        log.info("Todo deleted successfully with ID: {}", id);
        return ResponseEntity.noContent().build();
    }

//    @GetMapping("/page")
//    public ResponseEntity<Page<Todo>> getPageTodo(@RequestParam int page, @RequestParam int size) {
//        log.info("Request to fetch page {} with size {}", page, size);
//        Page<Todo> todoPage = todoService.todoPages(page, size);
//        log.info("Fetched {} todos in page {}", todoPage.getNumberOfElements(), page);
//        return ResponseEntity.ok(todoPage);
//    }

    // Get a paginated list of todos with optional filtering and sorting
    @GetMapping
    public ResponseEntity<Page<Todo>> getTodos(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir,
            @RequestParam(required = false) Boolean isCompleted
    ) {
        log.info("Fetching todos page={}, size={}, sortBy={}, sortDir={}, isCompleted={}",
                page, size, sortBy, sortDir, isCompleted);

        Page<Todo> todoPage = todoService.getTodos(page, size, sortBy, sortDir, isCompleted);
        log.info("Fetched {} todos", todoPage.getNumberOfElements());
        return ResponseEntity.ok(todoPage);
    }

}
