package service;

import domain.User;
import java.util.Random;

/**
 * 用户服务类 - 处理登录、注册、忘记密码等业务逻辑
 */
public class UserService {
    private FileService fileService;
    private static final Random random = new Random();

    public UserService() {
        this.fileService = new FileService();
    }

    /**
     * 生成用户ID（格式：heima + 5位随机数字）
     */
    public String generateId() {
        StringBuilder id = new StringBuilder("heima");
        for (int i = 0; i < 5; i++) {
            id.append(random.nextInt(10));
        }
        return id.toString();
    }

    /**
     * 生成验证码（5位：4个字母 + 1个数字，数字位置随机）
     */
    public String generateVerificationCode() {
        String letters = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ";
        StringBuilder code = new StringBuilder();
        for (int i = 0; i < 4; i++) {
            code.append(letters.charAt(random.nextInt(letters.length())));
        }
        int digitPos = random.nextInt(5);
        code.insert(digitPos, random.nextInt(10));
        return code.toString();
    }

    /**
     * 验证用户名格式
     * 规则：3-16位字母数字，不能是纯数字
     */
    public boolean validateUsername(String username) {
        if (username == null) return false;
        if (username.length() < 3 || username.length() > 16) return false;
        if (!username.matches("[a-zA-Z0-9]+")) return false;
        if (username.matches("\\d+")) return false;
        return true;
    }

    /**
     * 验证密码格式
     * 规则：3-8位字母数字组合
     */
    public boolean validatePassword(String password) {
        if (password == null) return false;
        if (password.length() < 3 || password.length() > 8) return false;
        return password.matches("[a-zA-Z0-9]+");
    }

    /**
     * 验证手机号格式
     * 规则：11位数字，以1开头
     */
    public boolean validatePhoneNumber(String phone) {
        if (phone == null) return false;
        if (phone.length() != 11) return false;
        if (!phone.startsWith("1")) return false;
        return phone.matches("\\d+");
    }

    public boolean isUsernameTaken(String username) {
        return fileService.findUserByUsername(username) != null;
    }

    /**
     * 用户注册
     */
    public boolean register(String username, String password, String phone) {
        if (isUsernameTaken(username)) return false;
        String id = generateId();
        User user = new User(id, username, password, true, phone);
        fileService.addUser(user);
        return true;
    }

    /**
     * 用户登录
     * @return 登录成功返回User对象，失败返回null
     */
    public User login(String username, String password) {
        User user = fileService.findUserByUsername(username);
        if (user == null) return null;
        if (!user.isStatus()) return null;
        if (!user.getPassword().equals(password)) {
            return null;
        }
        return user;
    }

    public boolean isAccountLocked(String username) {
        User user = fileService.findUserByUsername(username);
        return user != null && !user.isStatus();
    }

    /**
     * 锁定账户（密码连续输错3次）
     */
    public void lockAccount(String username) {
        User user = fileService.findUserByUsername(username);
        if (user != null) {
            user.setStatus(false);
            fileService.updateUser(user);
        }
    }

    /**
     * 重置密码（忘记密码功能）
     * 验证用户名和手机号匹配后修改密码
     */
    public boolean resetPassword(String username, String phone, String newPassword) {
        User user = fileService.findUserByUsername(username);
        if (user == null) return false;
        if (!user.getPhoneNumber().equals(phone)) return false;
        user.setPassword(newPassword);
        fileService.updateUser(user);
        return true;
    }
}
