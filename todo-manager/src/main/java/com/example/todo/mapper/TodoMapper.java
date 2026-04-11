package com.example.todo.mapper;

import com.example.todo.entity.Todo;
import com.opencsv.CSVReader;
import com.opencsv.CSVWriter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Repository;
import javax.annotation.PostConstruct;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

@Repository
public class TodoMapper {

    @Value("${app.csv.file-path}")
    private String csvFilePath;

    private final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private AtomicLong idGenerator = new AtomicLong(0);

    @PostConstruct
    public void init() {
        try {
            Path path = Paths.get(csvFilePath);
            if (!Files.exists(path.getParent())) {
                Files.createDirectories(path.getParent());
            }
            if (!Files.exists(path)) {
                Files.createFile(path);
            }
            loadMaxId();
        } catch (IOException e) {
            throw new RuntimeException("初始化CSV文件失败: " + e.getMessage(), e);
        }
    }

    private void loadMaxId() {
        List<Todo> todos = findAll();
        long maxId = todos.stream()
                .mapToLong(Todo::getId)
                .max()
                .orElse(0);
        idGenerator.set(maxId);
    }

    public List<Todo> findAll() {
        List<Todo> todos = new ArrayList<>();
        try (CSVReader reader = new CSVReader(new InputStreamReader(
                new FileInputStream(csvFilePath), StandardCharsets.UTF_8))) {
            String[] line;
            boolean isFirstLine = true;
            while ((line = reader.readNext()) != null) {
                if (isFirstLine) {
                    isFirstLine = false;
                    continue;
                }
                if (line.length >= 6) {
                    Todo todo = new Todo();
                    todo.setId(Long.parseLong(line[0]));
                    todo.setUserId(Long.parseLong(line[1]));
                    todo.setTitle(line[2]);
                    todo.setContent(line[3]);
                    todo.setStatus(Integer.parseInt(line[4]));
                    todo.setCreateTime(LocalDateTime.parse(line[5], formatter));
                    todos.add(todo);
                } else if (line.length >= 5) {
                    Todo todo = new Todo();
                    todo.setId(Long.parseLong(line[0]));
                    todo.setUserId(0L);
                    todo.setTitle(line[1]);
                    todo.setContent(line[2]);
                    todo.setStatus(Integer.parseInt(line[3]));
                    todo.setCreateTime(LocalDateTime.parse(line[4], formatter));
                    todos.add(todo);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return todos;
    }

    public Todo findById(Long id) {
        return findAll().stream()
                .filter(todo -> todo.getId().equals(id))
                .findFirst()
                .orElse(null);
    }

    public Todo findByIdAndUserId(Long id, Long userId) {
        return findAll().stream()
                .filter(todo -> todo.getId().equals(id) && todo.getUserId().equals(userId))
                .findFirst()
                .orElse(null);
    }

    public List<Todo> findByUserId(Long userId) {
        return findAll().stream()
                .filter(todo -> todo.getUserId().equals(userId))
                .collect(Collectors.toList());
    }

    public List<Todo> findByUserIdAndPage(Long userId, int pageNum, int pageSize) {
        List<Todo> userTodos = findByUserId(userId);
        int start = (pageNum - 1) * pageSize;
        int end = Math.min(start + pageSize, userTodos.size());
        if (start >= userTodos.size()) {
            return new ArrayList<>();
        }
        return userTodos.subList(start, end);
    }

    public long countByUserId(Long userId) {
        return findByUserId(userId).size();
    }

    public long count() {
        return findAll().size();
    }

    public Todo save(Todo todo) {
        if (todo.getId() == null) {
            todo.setId(idGenerator.incrementAndGet());
            todo.setCreateTime(LocalDateTime.now());
            if (todo.getStatus() == null) {
                todo.setStatus(Todo.STATUS_INCOMPLETE);
            }
        }
        List<Todo> todos = findAll();
        todos.removeIf(t -> t.getId().equals(todo.getId()));
        todos.add(todo);
        writeAll(todos);
        return todo;
    }

    public void deleteById(Long id) {
        List<Todo> todos = findAll();
        todos.removeIf(todo -> todo.getId().equals(id));
        writeAll(todos);
    }

    private void writeAll(List<Todo> todos) {
        try (CSVWriter writer = new CSVWriter(new OutputStreamWriter(
                new FileOutputStream(csvFilePath), StandardCharsets.UTF_8))) {
            String[] header = {"id", "userId", "title", "content", "status", "createTime"};
            writer.writeNext(header);
            for (Todo todo : todos) {
                String[] line = {
                        String.valueOf(todo.getId()),
                        String.valueOf(todo.getUserId()),
                        todo.getTitle(),
                        todo.getContent() != null ? todo.getContent() : "",
                        String.valueOf(todo.getStatus()),
                        todo.getCreateTime().format(formatter)
                };
                writer.writeNext(line);
            }
        } catch (IOException e) {
            throw new RuntimeException("写入CSV文件失败: " + e.getMessage(), e);
        }
    }

}
