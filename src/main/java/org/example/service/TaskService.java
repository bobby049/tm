package org.example.service;

import org.example.exception.TaskNotFoundException;
import org.example.model.Task;
import org.example.repository.TaskRepository;
import org.example.dto.TaskDTO;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class TaskService {

    private final TaskRepository repo;

    public TaskService(TaskRepository repo) {
        this.repo = repo;
    }

    // Convert Entity → DTO
    private TaskDTO mapToDTO(Task task) {
        return new TaskDTO(task.getId(), task.getTitle(), task.isCompleted());
    }

    // GET all tasks
    public List<TaskDTO> getAllTasks() {
        return repo.findAll()
                .stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    // CREATE task
    public TaskDTO createTask(Task task) {
        Task saved = repo.save(task);
        return mapToDTO(saved);
    }

    // DELETE task
    public void deleteTask(Long id) {
        if (!repo.existsById(id)) {
            throw new TaskNotFoundException("Task not found with id: " + id);
        }
        repo.deleteById(id);
    }

    // UPDATE task
    public TaskDTO updateTask(Long id, Task updatedTask) {
        Task existingTask = repo.findById(id)
                .orElseThrow(() -> new TaskNotFoundException("Task not found with id: " + id));

        existingTask.setTitle(updatedTask.getTitle());
        existingTask.setCompleted(updatedTask.isCompleted());

        return mapToDTO(repo.save(existingTask));
    }
}