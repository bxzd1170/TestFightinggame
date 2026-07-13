package domain;

/**
 * 用户类 - 存储用户登录注册信息
 * 用于文件持久化存储
 */
public class User {
    private String id;          // 用户ID，格式：heima + 5位随机数字
    private String username;    // 用户名，3-16位字母数字，不能是纯数字
    private String password;    // 密码，3-8位字母数字
    private boolean status;     // 账户状态：true=可用，false=锁定
    private String phoneNumber; // 手机号，11位数字，以1开头

    public User() {}

    public User(String id, String username, String password, boolean status, String phoneNumber) {
        this.id = id;
        this.username = username;
        this.password = password;
        this.status = status;
        this.phoneNumber = phoneNumber;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public boolean isStatus() { return status; }
    public void setStatus(boolean status) { this.status = status; }
    public String getPhoneNumber() { return phoneNumber; }
    public void setPhoneNumber(String phoneNumber) { this.phoneNumber = phoneNumber; }

    /**
     * 将用户信息转换为文件存储格式
     * 格式：id|username|password|status|phoneNumber
     */
    public String toFileString() {
        return id + "|" + username + "|" + password + "|" + status + "|" + phoneNumber;
    }

    /**
     * 从文件字符串解析用户对象
     * @param line 文件中的一行数据
     * @return User对象
     */
    public static User fromFileString(String line) {
        String[] parts = line.split("\\|");
        return new User(parts[0], parts[1], parts[2], Boolean.parseBoolean(parts[3]), parts[4]);
    }
}
