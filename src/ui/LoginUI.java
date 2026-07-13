package ui;

import domain.User;
import service.UserService;
import java.util.Scanner;

/**
 * 登录界面 - 处理用户登录、注册、忘记密码的交互
 * 主菜单：1登录 2注册 3忘记密码 4退出
 */
public class LoginUI {
    private UserService userService;
    private Scanner scanner;

    public LoginUI() {
        this.userService = new UserService();
        this.scanner = new Scanner(System.in);
    }

    /**
     * 启动登录界面，返回登录成功的用户
     */
    public User start() {
        while (true) {
            showMainMenu();
            String choice = scanner.next();
            switch (choice) {
                case "1":
                    User user = login();
                    if (user != null) return user;
                    break;
                case "2":
                    register();
                    break;
                case "3":
                    forgotPassword();
                    break;
                case "4":
                    System.out.println("感谢使用，再见！");
                    System.exit(0);
                    break;
                default:
                    System.out.println("无效选择，请重新输入");
            }
        }
    }

    private void showMainMenu() {
        System.out.println();
        System.out.println("╔═══════════════════════════════════╗");
        System.out.println("    🎮 欢迎来到文字格斗游戏 🎮   ");
        System.out.println("╚═══════════════════════════════════╝");
        System.out.println("请选择操作：1登录 2注册 3忘记密码 4退出");
    }

    /**
     * 登录流程
     * 1. 输入用户名 2. 输入密码 3. 输入验证码
     * 密码错误3次锁定账户
     */
    private User login() {
        System.out.print("请输入用户名: ");
        String username = scanner.next();

        if (userService.isAccountLocked(username)) {
            System.out.println("用户" + username + "已经锁定，请联系黑马程序员官方客服：400-618-9090");
            return null;
        }

        if (!userService.validateUsername(username)) {
            System.out.println("用户名格式不正确，请重新输入");
            return null;
        }

        if (!userService.isUsernameTaken(username)) {
            System.out.println("用户名未注册，请先注册");
            return null;
        }

        int attempts = 0;
        while (attempts < 3) {
            System.out.print("请输入密码: ");
            String password = scanner.next();

            String code = userService.generateVerificationCode();
            System.out.println("验证码: " + code);
            System.out.print("请输入验证码: ");
            String inputCode = scanner.next();

            if (!inputCode.equals(code)) {
                System.out.println("验证码输入错误，请重新输入");
                attempts++;
                continue;
            }

            User user = userService.login(username, password);
            if (user != null) {
                System.out.println("登录成功！欢迎 " + username);
                return user;
            } else {
                attempts++;
                System.out.println("密码错误，还剩 " + (3 - attempts) + " 次机会");
            }
        }

        userService.lockAccount(username);
        System.out.println("用户" + username + "已经锁定，请联系黑马程序员官方客服：400-618-9090");
        return null;
    }

    /**
     * 注册流程
     * 输入用户名、密码（两次确认）、手机号
     */
    private void register() {
        String username;
        while (true) {
            System.out.print("请输入用户名(3-16位字母数字组合，不能是纯数字): ");
            username = scanner.next();
            if (userService.validateUsername(username)) break;
            System.out.println("用户名格式不正确，请重新输入");
        }

        if (userService.isUsernameTaken(username)) {
            System.out.println("用户名已存在，请重新选择");
            return;
        }

        String password;
        while (true) {
            System.out.print("请输入密码(3-8位字母数字组合): ");
            password = scanner.next();
            if (userService.validatePassword(password)) break;
            System.out.println("密码格式不正确，请重新输入");
        }

        String confirmPassword;
        while (true) {
            System.out.print("请再次输入密码: ");
            confirmPassword = scanner.next();
            if (password.equals(confirmPassword)) break;
            System.out.println("两次密码不一致，请重新输入");
        }

        String phone;
        while (true) {
            System.out.print("请输入手机号(11位数字，以1开头): ");
            phone = scanner.next();
            if (userService.validatePhoneNumber(phone)) break;
            System.out.println("手机号格式不正确，请重新输入");
        }

        if (userService.register(username, password, phone)) {
            System.out.println("注册成功！");
        } else {
            System.out.println("注册失败，请重试");
        }
    }

    /**
     * 忘记密码流程
     * 输入用户名 → 验证手机号 → 设置新密码
     */
    private void forgotPassword() {
        System.out.print("请输入用户名: ");
        String username = scanner.next();

        if (!userService.isUsernameTaken(username)) {
            System.out.println("当前用户名未注册");
            return;
        }

        System.out.print("请输入手机号: ");
        String phone = scanner.next();

        if (!userService.validatePhoneNumber(phone)) {
            System.out.println("手机号格式不正确");
            return;
        }

        String newPassword;
        while (true) {
            System.out.print("请输入新密码(3-8位字母数字组合): ");
            newPassword = scanner.next();
            if (userService.validatePassword(newPassword)) break;
            System.out.println("密码格式不正确，请重新输入");
        }

        if (userService.resetPassword(username, phone, newPassword)) {
            System.out.println("密码修改成功！");
        } else {
            System.out.println("手机号与用户名不匹配，修改失败");
        }
    }
}
