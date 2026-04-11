package com.example.todo.mapper;

import com.example.todo.entity.User;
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

@Repository
public class UserMapper {

    @Value("${app.csv.user-file-path}")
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
                // 写入表头
                try (CSVWriter writer = new CSVWriter(new OutputStreamWriter(
                        new FileOutputStream(csvFilePath), StandardCharsets.UTF_8))) {
                    writer.writeNext(new String[]{"id", "username", "password", "createTime"});
                }
            }
            loadMaxId();
        } catch (IOException e) {
            throw new RuntimeException("初始化用户CSV文件失败: " + e.getMessage(), e);
        }
    }

    private void loadMaxId() {
        List<User> users = findAll();
        long maxId = users.stream()
                .mapToLong(User::getId)
                .max()
                .orElse(0);
        idGenerator.set(maxId);
    }

    public List<User> findAll() {
        List<User> users = new ArrayList<>();
        try (CSVReader reader = new CSVReader(new InputStreamReader(
                new FileInputStream(csvFilePath), StandardCharsets.UTF_8))) {
            String[] line;
            boolean isFirstLine = true;
            while ((line = reader.readNext()) != null) {
                if (isFirstLine) {
                    isFirstLine = false;
                    continue;
                }
                if (line.length >= 4) {
                    User user = new User();
                    user.setId(Long.parseLong(line[0]));
                    user.setUsername(line[1]);
                    user.setPassword(line[2]);
                    user.setCreateTime(LocalDateTime.parse(line[3], formatter));
                    users.add(user);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return users;
    }

    public User findById(Long id) {
        return findAll().stream()
                .filter(user -> user.getId().equals(id))
                .findFirst()
                .orElse(null);
    }

    public User findByUsername(String username) {
        return findAll().stream()
                .filter(user -> user.getUsername().equals(username))
                .findFirst()
                .orElse(null);
    }

    public User save(User user) {
        List<User> users = findAll();
        if (user.getId() == null) {
            user.setId(idGenerator.incrementAndGet());
            user.setCreateTime(LocalDateTime.now());
            users.add(user);
        } else {
            for (int i = 0; i < users.size(); i++) {
                if (users.get(i).getId().equals(user.getId())) {
                    users.set(i, user);
                    break;
                }
            }
        }
        writeAll(users);
        return user;
    }

    private void writeAll(List<User> users) {
        try (CSVWriter writer = new CSVWriter(new OutputStreamWriter(
                new FileOutputStream(csvFilePath), StandardCharsets.UTF_8))) {
            writer.writeNext(new String[]{"id", "username", "password", "createTime"});
            for (User user : users) {
                writer.writeNext(new String[]{
                        String.valueOf(user.getId()),
                        user.getUsername(),
                        user.getPassword(),
                        user.getCreateTime().format(formatter)
                });
            }
        } catch (IOException e) {
            throw new RuntimeException("写入用户CSV文件失败: " + e.getMessage(), e);
        }
    }

}
