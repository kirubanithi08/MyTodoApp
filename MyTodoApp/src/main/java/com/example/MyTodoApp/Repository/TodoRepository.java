package com.example.MyTodoApp.Repository;

import com.example.MyTodoApp.models.Todo;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TodoRepository extends JpaRepository<Todo, Long> {

    // Pagination + filtering by completion status
    Page<Todo> findByIsCompleted(Boolean isCompleted, Pageable pageable);
}
