package service;

import domain.User;
import java.io.*;
import java.util.ArrayList;
import java.util.List;

/**
 * 文件服务类 - 负责用户数据的持久化存储
 * 数据存储在 users.txt 文件中
 * 格式：id|username|password|status|phoneNumber
 */
public class FileService {
    private static final String FILE_PATH = "users.txt";

    /**
     * 从文件加载所有用户
     */
    public List<User> loadUsers() {
        List<User> users = new ArrayList<>();
        File file = new File(FILE_PATH);
        if (!file.exists()) return users;

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (!line.isEmpty()) {
                    users.add(User.fromFileString(line));
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return users;
    }

    /**
     * 保存所有用户到文件
     */
    public void saveUsers(List<User> users) {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(FILE_PATH))) {
            for (User user : users) {
                bw.write(user.toFileString());
                bw.newLine();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * 添加新用户
     */
    public void addUser(User user) {
        List<User> users = loadUsers();
        users.add(user);
        saveUsers(users);
    }

    /**
     * 更新用户信息（用于锁定账户、修改密码等）
     */
    public void updateUser(User updatedUser) {
        List<User> users = loadUsers();
        for (int i = 0; i < users.size(); i++) {
            if (users.get(i).getUsername().equals(updatedUser.getUsername())) {
                users.set(i, updatedUser);
                break;
            }
        }
        saveUsers(users);
    }

    /**
     * 根据用户名查找用户
     */
    public User findUserByUsername(String username) {
        for (User user : loadUsers()) {
            if (user.getUsername().equals(username)) {
                return user;
            }
        }
        return null;
    }
}
