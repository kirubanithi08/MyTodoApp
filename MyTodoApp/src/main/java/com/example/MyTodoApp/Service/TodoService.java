package com.example.MyTodoApp.Service;

import com.example.MyTodoApp.Repository.TodoRepository;
import com.example.MyTodoApp.models.Todo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@Slf4j
public class TodoService {

    @Autowired
    private TodoRepository todoRepository;

    public Todo createTodos(Todo todo) {
        log.info("Creating Todo: {}", todo);
        Todo savedTodo = todoRepository.save(todo);
        log.info("Todo created successfully with ID: {}", savedTodo.getId());
        return savedTodo;
    }

//    public List<Todo> getAllTodos() {
//        log.info("Fetching all todos");
//        List<Todo> todos = todoRepository.findAll();
//        log.info("Fetched {} todos", todos.size());
//        return todos;
//    }

    public Optional<Todo> getById(Long id) {
        log.info("Fetching Todo with ID: {}", id);
        Optional<Todo> todo = todoRepository.findById(id);
        todo.ifPresentOrElse(
                t -> log.info("Found Todo: {}", t),
                () -> log.warn("Todo not found with ID: {}", id)
        );
        return todo;
    }

    public Todo updateTodos(Todo todo) {
        log.info("Updating Todo with ID: {}", todo.getId());
        Todo updatedTodo = todoRepository.save(todo);
        log.info("Todo updated successfully: {}", updatedTodo);
        return updatedTodo;
    }

    public void deleteTodos(Long id) {
        log.info("Deleting Todo with ID: {}", id);
        if (todoRepository.existsById(id)) {
            todoRepository.deleteById(id);
            log.info("Todo deleted successfully with ID: {}", id);
        } else {
            log.warn("Cannot delete Todo. Not found with ID: {}", id);
        }
    }

//    public Page<Todo> todoPages(int page, int size) {
//        log.info("Fetching todos page {} with size {}", page, size);
//        Pageable pageable = PageRequest.of(page, size);
//        Page<Todo> todoPage = todoRepository.findAll(pageable);
//        log.info("Fetched {} todos in page {}", todoPage.getNumberOfElements(), page);
//        return todoPage;
//    }

    public Page<Todo> getTodos(int page, int size, String sortBy, String sortDir, Boolean isCompleted) {
        Sort sort = sortDir.equalsIgnoreCase("asc") ? Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(page, size, sort);

        if (isCompleted != null) {
            return todoRepository.findByIsCompleted(isCompleted, pageable);
        }

        return todoRepository.findAll(pageable);
    }
}
