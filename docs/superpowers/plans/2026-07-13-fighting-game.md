# Fighting Game Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Build a complete console-based turn-based text RPG fighting game with login/registration, character creation, combat, growth systems, and items.

**Architecture:** Clean OOP with domain/service/ui layers. Domain objects hold data, services contain business logic, UI handles console I/O.

**Tech Stack:** Java (no external dependencies), file-based persistence

---

## File Structure

```
src/
├── App.java                    # Entry point
├── domain/
│   ├── User.java               # User entity
│   ├── Player.java             # Player character
│   ├── Enemy.java              # Enemy entity
│   ├── Consumable.java         # Item entity
│   └── Skill.java              # Skill entity
├── service/
│   ├── UserService.java        # Auth logic
│   ├── GameService.java        # Game loop
│   ├── CombatService.java      # Battle logic
│   └── FileService.java        # File I/O
└── ui/
    ├── LoginUI.java            # Auth menus
    └── GameUI.java             # Game display
```

---

### Task 1: Domain - User.java

**Files:**
- Modify: `src/domain/User.java`

- [ ] **Step 1: Complete User.java with all fields and methods**

```java
package domain;

public class User {
    private String id;
    private String username;
    private String password;
    private boolean status; // true = active, false = locked
    private String phoneNumber;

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

    public String toFileString() {
        return id + "|" + username + "|" + password + "|" + status + "|" + phoneNumber;
    }

    public static User fromFileString(String line) {
        String[] parts = line.split("\\|");
        return new User(parts[0], parts[1], parts[2], Boolean.parseBoolean(parts[3]), parts[4]);
    }
}
```

- [ ] **Step 2: Verify compilation**

Run: `javac src/domain/User.java`
Expected: No errors

- [ ] **Step 3: Commit**

```bash
git add src/domain/User.java
git commit -m "feat: complete User entity with file serialization"
```

---

### Task 2: Domain - Skill.java

**Files:**
- Create: `src/domain/Skill.java`

- [ ] **Step 1: Create Skill.java**

```java
package domain;

public class Skill {
    private String name;
    private int mpCost;
    private double damageMultiplier;
    private String description;

    public Skill(String name, int mpCost, double damageMultiplier, String description) {
        this.name = name;
        this.mpCost = mpCost;
        this.damageMultiplier = damageMultiplier;
        this.description = description;
    }

    public String getName() { return name; }
    public int getMpCost() { return mpCost; }
    public double getDamageMultiplier() { return damageMultiplier; }
    public String getDescription() { return description; }
}
```

- [ ] **Step 2: Verify compilation**

Run: `javac src/domain/Skill.java`
Expected: No errors

- [ ] **Step 3: Commit**

```bash
git add src/domain/Skill.java
git commit -m "feat: add Skill entity"
```

---

### Task 3: Domain - Consumable.java

**Files:**
- Create: `src/domain/Consumable.java`

- [ ] **Step 1: Create Consumable.java**

```java
package domain;

public class Consumable {
    private String name;
    private int healAmount;

    public Consumable(String name, int healAmount) {
        this.name = name;
        this.healAmount = healAmount;
    }

    public String getName() { return name; }
    public int getHealAmount() { return healAmount; }

    @Override
    public String toString() {
        return name + "(+" + healAmount + "HP)";
    }
}
```

- [ ] **Step 2: Verify compilation**

Run: `javac src/domain/Consumable.java`
Expected: No errors

- [ ] **Step 3: Commit**

```bash
git add src/domain/Consumable.java
git commit -m "feat: add Consumable entity"
```

---

### Task 4: Domain - Enemy.java

**Files:**
- Create: `src/domain/Enemy.java`

- [ ] **Step 1: Create Enemy.java**

```java
package domain;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;

public class Enemy {
    private String name;
    private int hp, maxHp;
    private int atk, def;
    private Skill skill;
    private boolean defending;
    private List<String> taunts;

    private static final Random random = new Random();

    public Enemy(String name, int hp, int atk, int def, Skill skill, String[] taunts) {
        this.name = name;
        this.hp = hp;
        this.maxHp = hp;
        this.atk = atk;
        this.def = def;
        this.skill = skill;
        this.defending = false;
        this.taunts = Arrays.asList(taunts);
    }

    // Create enemy with scaling based on win count
    public static Enemy createRandom(int winCount) {
        String[][] enemyData = {
            {"初级战士", "80", "15", "10", "猛击", "1.5"},
            {"敏捷刺客", "60", "20", "5", "快速攻击", "0.5"},
            {"重装坦克", "120", "10", "20", "防御姿态", "1.0"},
            {"神秘法师", "70", "25", "8", "火球术", "1.8"}
        };

        String[][] tauntData = {
            {"就这？我还以为你很厉害呢！", "回去再练练吧！", "下次别来送死了！"},
            {"你的速度太慢了，根本碰不到我！", "这种攻击也想打中我？", "我看你还是回家种田吧！"},
            {"就你这点攻击力，给我挠痒痒都不够！", "来啊，打不动我吧？", "我站在这里你都打不死我！"},
            {"在我的魔法面前，你不过是一只蝼蚁！", "感受火焰的洗礼吧！", "凡人，你不配做我的对手！"}
        };

        int idx = random.nextInt(4);
        int hp = Integer.parseInt(enemyData[idx][1]) + winCount * 10;
        int atk = Integer.parseInt(enemyData[idx][2]) + winCount * 3;
        int def = Integer.parseInt(enemyData[idx][3]) + winCount * 2;
        double multiplier = Double.parseDouble(enemyData[idx][5]);
        Skill skill = new Skill(enemyData[idx][4], 0, multiplier, enemyData[idx][4]);

        return new Enemy(enemyData[idx][0], hp, atk, def, skill, tauntData[idx]);
    }

    public String getRandomTaunt() {
        return taunts.get(random.nextInt(taunts.size()));
    }

    public boolean isDefending() { return defending; }
    public void setDefending(boolean defending) { this.defending = defending; }
    public String getName() { return name; }
    public int getHp() { return hp; }
    public void setHp(int hp) { this.hp = hp; }
    public int getMaxHp() { return maxHp; }
    public int getAtk() { return atk; }
    public int getDef() { return def; }
    public Skill getSkill() { return skill; }
    public boolean isAlive() { return hp > 0; }
}
```

- [ ] **Step 2: Verify compilation**

Run: `javac src/domain/Enemy.java`
Expected: No errors

- [ ] **Step 3: Commit**

```bash
git add src/domain/Enemy.java
git commit -m "feat: add Enemy entity with random creation and taunts"
```

---

### Task 5: Domain - Player.java

**Files:**
- Create: `src/domain/Player.java`

- [ ] **Step 1: Create Player.java**

```java
package domain;

import java.util.ArrayList;
import java.util.Random;

public class Player {
    private String name;
    private int hp, maxHp;
    private int atk, def;
    private int mp, maxMp;
    private int wins;
    private ArrayList<Skill> skills;
    private ArrayList<Consumable> backpack;

    private static final Random random = new Random();

    public Player(String name, int hpPoints, int atkPoints, int defPoints) {
        this.name = name;
        this.maxHp = 100 + hpPoints * 10;
        this.hp = this.maxHp;
        this.atk = 10 + atkPoints * 2;
        this.def = 0 + defPoints * 1;
        this.maxMp = 100;
        this.mp = this.maxMp;
        this.wins = 0;
        this.skills = new ArrayList<>();
        this.backpack = new ArrayList<>();
        initSkills();
    }

    private void initSkills() {
        skills.add(new Skill("普通攻击", 0, 1.0, "标准攻击方式"));
        skills.add(new Skill("强力一击", 10, 1.8, "高伤害但消耗生命"));
        skills.add(new Skill("生命汲取", 10, 0, "恢复0-20点生命值"));
    }

    public void grow() {
        if (wins > 0 && wins % 3 == 0) {
            maxHp += 30;
            hp = Math.min(hp + 30, maxHp);
            atk += 5;
            def += 3;
        }
    }

    public void recoverHp() {
        int recover = 20 + random.nextInt(21); // 20-40
        hp = Math.min(hp + recover, maxHp);
    }

    public boolean useConsumable(int index) {
        if (index < 0 || index >= backpack.size()) return false;
        Consumable item = backpack.remove(index);
        hp = Math.min(hp + item.getHealAmount(), maxHp);
        return true;
    }

    public String getName() { return name; }
    public int getHp() { return hp; }
    public void setHp(int hp) { this.hp = hp; }
    public int getMaxHp() { return maxHp; }
    public int getAtk() { return atk; }
    public int getDef() { return def; }
    public int getMp() { return mp; }
    public void setMp(int mp) { this.mp = mp; }
    public int getMaxMp() { return maxMp; }
    public int getWins() { return wins; }
    public void setWins(int wins) { this.wins = wins; }
    public ArrayList<Skill> getSkills() { return skills; }
    public ArrayList<Consumable> getBackpack() { return backpack; }
    public boolean isAlive() { return hp > 0; }
}
```

- [ ] **Step 2: Verify compilation**

Run: `javac src/domain/Player.java`
Expected: No errors

- [ ] **Step 3: Commit**

```bash
git add src/domain/Player.java
git commit -m "feat: add Player entity with growth and item systems"
```

---

### Task 6: Service - FileService.java

**Files:**
- Create: `src/service/FileService.java`

- [ ] **Step 1: Create FileService.java**

```java
package service;

import domain.User;
import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class FileService {
    private static final String FILE_PATH = "users.txt";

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

    public void addUser(User user) {
        List<User> users = loadUsers();
        users.add(user);
        saveUsers(users);
    }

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

    public User findUserByUsername(String username) {
        for (User user : loadUsers()) {
            if (user.getUsername().equals(username)) {
                return user;
            }
        }
        return null;
    }
}
```

- [ ] **Step 2: Verify compilation**

Run: `javac src/service/FileService.java`
Expected: No errors

- [ ] **Step 3: Commit**

```bash
git add src/service/FileService.java
git commit -m "feat: add FileService for user persistence"
```

---

### Task 7: Service - UserService.java

**Files:**
- Create: `src/service/UserService.java`

- [ ] **Step 1: Create UserService.java**

```java
package service;

import domain.User;
import java.util.Random;

public class UserService {
    private FileService fileService;
    private static final Random random = new Random();

    public UserService() {
        this.fileService = new FileService();
    }

    public String generateId() {
        StringBuilder id = new StringBuilder("heima");
        for (int i = 0; i < 5; i++) {
            id.append(random.nextInt(10));
        }
        return id.toString();
    }

    public String generateVerificationCode() {
        String letters = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ";
        StringBuilder code = new StringBuilder();
        // 4 letters
        for (int i = 0; i < 4; i++) {
            code.append(letters.charAt(random.nextInt(letters.length())));
        }
        // 1 digit at random position
        int digitPos = random.nextInt(5);
        code.insert(digitPos, random.nextInt(10));
        return code.toString();
    }

    public boolean validateUsername(String username) {
        if (username == null) return false;
        if (username.length() < 3 || username.length() > 16) return false;
        if (!username.matches("[a-zA-Z0-9]+")) return false;
        if (username.matches("\\d+")) return false; // not pure digits
        return true;
    }

    public boolean validatePassword(String password) {
        if (password == null) return false;
        if (password.length() < 3 || password.length() > 8) return false;
        return password.matches("[a-zA-Z0-9]+");
    }

    public boolean validatePhoneNumber(String phone) {
        if (phone == null) return false;
        if (phone.length() != 11) return false;
        if (!phone.startsWith("1")) return false;
        return phone.matches("\\d+");
    }

    public boolean isUsernameTaken(String username) {
        return fileService.findUserByUsername(username) != null;
    }

    public boolean register(String username, String password, String phone) {
        if (isUsernameTaken(username)) return false;
        String id = generateId();
        User user = new User(id, username, password, true, phone);
        fileService.addUser(user);
        return true;
    }

    public User login(String username, String password) {
        User user = fileService.findUserByUsername(username);
        if (user == null) return null; // not found
        if (!user.isStatus()) return null; // locked
        if (!user.getPassword().equals(password)) {
            // wrong password - check lock
            return null;
        }
        return user;
    }

    public boolean isAccountLocked(String username) {
        User user = fileService.findUserByUsername(username);
        return user != null && !user.isStatus();
    }

    public void lockAccount(String username) {
        User user = fileService.findUserByUsername(username);
        if (user != null) {
            user.setStatus(false);
            fileService.updateUser(user);
        }
    }

    public boolean resetPassword(String username, String phone, String newPassword) {
        User user = fileService.findUserByUsername(username);
        if (user == null) return false;
        if (!user.getPhoneNumber().equals(phone)) return false;
        user.setPassword(newPassword);
        fileService.updateUser(user);
        return true;
    }
}
```

- [ ] **Step 2: Verify compilation**

Run: `javac src/service/UserService.java`
Expected: No errors

- [ ] **Step 3: Commit**

```bash
git add src/service/UserService.java
git commit -m "feat: add UserService with auth logic"
```

---

### Task 8: UI - LoginUI.java

**Files:**
- Modify: `src/ui/Login.java` → rename to `src/ui/LoginUI.java`

- [ ] **Step 1: Rewrite LoginUI.java with full auth flow**

```java
package ui;

import domain.User;
import service.UserService;
import java.util.Scanner;

public class LoginUI {
    private UserService userService;
    private Scanner scanner;

    public LoginUI() {
        this.userService = new UserService();
        this.scanner = new Scanner(System.in);
    }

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

        if (userService.isUsernameTaken(username) == false) {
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

    private void forgotPassword() {
        System.out.print("请输入用户名: ");
        String username = scanner.next();

        if (userService.isUsernameTaken(username) == false) {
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
```

- [ ] **Step 2: Delete old Login.java**

Run: `rm src/ui/Login.java`

- [ ] **Step 3: Verify compilation**

Run: `javac src/ui/LoginUI.java`
Expected: No errors

- [ ] **Step 4: Commit**

```bash
git add src/ui/LoginUI.java
git rm src/ui/Login.java
git commit -m "feat: complete LoginUI with login/register/forgot-password"
```

---

### Task 9: UI - GameUI.java

**Files:**
- Create: `src/ui/GameUI.java`

- [ ] **Step 1: Create GameUI.java**

```java
package ui;

import domain.Consumable;
import domain.Enemy;
import domain.Player;
import java.util.ArrayList;
import java.util.Scanner;

public class GameUI {
    private Scanner scanner;

    public GameUI() {
        this.scanner = new Scanner(System.in);
    }

    public void showWelcome(String name) {
        System.out.println();
        System.out.println("╔══════════════════════════════════════╗");
        System.out.println("    🎮 " + name + "欢迎来到文字格斗游戏 🎮   ");
        System.out.println("╚══════════════════════════════════════╝");
    }

    public int[] createCharacter() {
        System.out.println("创建你的角色:");
        System.out.println("请分配属性点 (共20点):");
        System.out.println("1. 生命值 (每点+10 HP)");
        System.out.println("2. 攻击力 (每点+2 ATK)");
        System.out.println("3. 防御力 (每点+1 DEF)");

        int remaining = 20;
        int hpPoints = 0, atkPoints = 0, defPoints = 0;

        while (remaining > 0) {
            System.out.print("分配点数到 生命值 (剩余点数: " + remaining + "): ");
            hpPoints = getIntInput();
            if (hpPoints < 0 || hpPoints > remaining) {
                System.out.println("无效输入，请重新分配");
                continue;
            }
            remaining -= hpPoints;

            System.out.print("分配点数到 攻击力 (剩余点数: " + remaining + "): ");
            atkPoints = getIntInput();
            if (atkPoints < 0 || atkPoints > remaining) {
                System.out.println("无效输入，请重新分配");
                remaining += hpPoints;
                continue;
            }
            remaining -= atkPoints;

            System.out.print("分配点数到 防御力 (剩余点数: " + remaining + "): ");
            defPoints = getIntInput();
            if (defPoints < 0 || defPoints > remaining) {
                System.out.println("无效输入，请重新分配");
                remaining += hpPoints + atkPoints;
                continue;
            }
            remaining -= defPoints;
        }

        return new int[]{hpPoints, atkPoints, defPoints};
    }

    public void showCharacterCreated(Player player) {
        System.out.println("角色创建成功！");
        System.out.println("🌟 初始属性: " + player.getName() +
            " [HP: " + player.getHp() + "/" + player.getMaxHp() +
            ", ATK: " + player.getAtk() + ", DEF: " + player.getDef() + "]");
        System.out.print("🌟 拥有技能: ");
        for (int i = 0; i < player.getSkills().size(); i++) {
            System.out.print(player.getSkills().get(i).getName());
            if (i < player.getSkills().size() - 1) System.out.print(", ");
        }
        System.out.println();
    }

    public void showBattleStart(int battleNum, Enemy enemy) {
        System.out.println();
        System.out.println("═══════════════════════════════════════");
        System.out.println("⚔️ 第 " + battleNum + " 场战斗开始！对手: " + enemy.getName());
        System.out.println("───────────────────────────────────────");
    }

    public void showRoundStart(int round, Player player, Enemy enemy) {
        System.out.println();
        System.out.println("⚔️ 第 " + round + " 回合开始！ ");
        System.out.println(player.getName() + ": " + getHpBar(player.getHp(), player.getMaxHp()) +
            " " + player.getHp() + "/" + player.getMaxHp() + " HP");
        System.out.println(enemy.getName() + ": " + getHpBar(enemy.getHp(), enemy.getMaxHp()) +
            " " + enemy.getHp() + "/" + enemy.getMaxHp() + " HP");
    }

    public int showPlayerTurn(Player player) {
        System.out.println("===== 你的回合 =====");
        System.out.println("1. 普通攻击");
        System.out.println("2. 强力一击 (消耗10HP)");
        System.out.println("3. 生命汲取 (消耗10HP，恢复生命)");
        System.out.println("4. 使用道具");
        System.out.print("选择行动 (1-4): ");
        return getIntInput();
    }

    public void showPlayerAttack(String playerName, String enemyName, String skillName, int damage, boolean isCritical) {
        System.out.print("💥 ");
        if (skillName.equals("强力一击")) {
            System.out.print("消耗10HP，");
        } else if (skillName.equals("生命汲取")) {
            System.out.print("消耗10HP，");
        }
        System.out.println("你对 " + enemyName + " 使用了" + skillName + "，造成 " + damage + " 点伤害！");
    }

    public void showEnemyTurn(Enemy enemy, String action, int damage) {
        System.out.println("===== " + enemy.getName() + "的回合 =====");
        System.out.println("⚔️ " + enemy.getName() + " 对你使用了" + action + "，造成 " + damage + " 点伤害！");
    }

    public void showBattleEnd(boolean victory, String enemyName, int healAmount) {
        System.out.println("───────────────────────────────────────");
        if (victory) {
            System.out.println("🎉 你击败了 " + enemyName + "！");
            System.out.println("💚 战斗结束！你恢复了 " + healAmount + " 点生命值");
        } else {
            System.out.println("💀 你被 " + enemyName + " 击败了！");
        }
    }

    public void showWins(int wins) {
        System.out.println("🏆 当前胜场: " + wins);
    }

    public void showGrowth(int hp, int atk, int def) {
        System.out.println("📈 属性提升！HP+" + (hp) + ", ATK+" + (atk) + ", DEF+" + (def));
    }

    public boolean askContinue() {
        System.out.print("继续下一场战斗？(y/n): ");
        String input = scanner.next();
        return input.equalsIgnoreCase("y");
    }

    public void showGameOver(Player player) {
        System.out.println();
        System.out.println("╔══════════════════════════════════════╗");
        System.out.println("           💀 游戏结束 💀              ");
        System.out.println("╚══════════════════════════════════════╝");
        System.out.println("最终战绩: " + player.getWins() + " 胜");
        System.out.println("最终属性: HP=" + player.getMaxHp() +
            ", ATK=" + player.getAtk() + ", DEF=" + player.getDef());
    }

    public void showTaunt(String taunt) {
        System.out.println();
        System.out.println("📢 敌人嘲讽: " + taunt);
    }

    public void showItemObtained(Consumable item) {
        System.out.println("🎁 恭喜，获取道具：" + item.getName());
    }

    public int showUseItem(ArrayList<Consumable> backpack) {
        if (backpack.isEmpty()) {
            System.out.println("背包为空");
            return -1;
        }
        System.out.print("您的背包中有：");
        for (int i = 0; i < backpack.size(); i++) {
            System.out.print(backpack.get(i).getName());
            if (i < backpack.size() - 1) System.out.print(" ");
        }
        System.out.println();
        System.out.print("请选择要使用的道具(1-" + backpack.size() + "): ");
        return getIntInput() - 1;
    }

    public void showItemUsed(String itemName, int healAmount) {
        System.out.println("使用 " + itemName + "，恢复了 " + healAmount + " 点生命值！");
    }

    private String getHpBar(int current, int max) {
        int barLength = 20;
        int filled = (int) ((double) current / max * barLength);
        filled = Math.max(0, Math.min(barLength, filled));
        StringBuilder bar = new StringBuilder("[");
        for (int i = 0; i < barLength; i++) {
            bar.append(i < filled ? "█" : " ");
        }
        bar.append("]");
        return bar.toString();
    }

    private int getIntInput() {
        while (true) {
            try {
                return Integer.parseInt(scanner.next());
            } catch (NumberFormatException e) {
                System.out.println("请输入有效数字");
            }
        }
    }
}
```

- [ ] **Step 2: Verify compilation**

Run: `javac src/ui/GameUI.java`
Expected: No errors

- [ ] **Step 3: Commit**

```bash
git add src/ui/GameUI.java
git commit -m "feat: add GameUI with all game display methods"
```

---

### Task 10: Service - CombatService.java

**Files:**
- Create: `src/service/CombatService.java`

- [ ] **Step 1: Create CombatService.java**

```java
package service;

import domain.Consumable;
import domain.Enemy;
import domain.Player;
import domain.Skill;
import ui.GameUI;
import java.util.Random;

public class CombatService {
    private GameUI gameUI;
    private Random random;

    public CombatService(GameUI gameUI) {
        this.gameUI = gameUI;
        this.random = new Random();
    }

    public boolean fight(Player player, Enemy enemy) {
        int round = 1;

        while (player.isAlive() && enemy.isAlive()) {
            gameUI.showRoundStart(round, player, enemy);

            // Player turn
            playerTurn(player, enemy);

            // Check if enemy is dead
            if (!enemy.isAlive()) {
                return true; // player wins
            }

            // Enemy turn
            enemyTurn(player, enemy);

            // Check if player is dead
            if (!player.isAlive()) {
                return false; // player loses
            }

            round++;
        }
        return player.isAlive();
    }

    private void playerTurn(Player player, Enemy enemy) {
        int choice = gameUI.showPlayerTurn(player);

        switch (choice) {
            case 1: // 普通攻击
                Skill normalAttack = player.getSkills().get(0);
                int damage = calculateDamage(player.getAtk(), enemy.getDef(), normalAttack.getDamageMultiplier());
                enemy.setHp(enemy.getHp() - damage);
                gameUI.showPlayerAttack(player.getName(), enemy.getName(), "普通攻击", damage, false);
                break;

            case 2: // 强力一击
                if (player.getHp() <= 10) {
                    System.out.println("生命值不足，无法使用强力一击！");
                    playerTurn(player, enemy);
                    return;
                }
                Skill heavyStrike = player.getSkills().get(1);
                player.setHp(player.getHp() - 10);
                int heavyDamage = calculateDamage(player.getAtk(), enemy.getDef(), heavyStrike.getDamageMultiplier());
                enemy.setHp(enemy.getHp() - heavyDamage);
                gameUI.showPlayerAttack(player.getName(), enemy.getName(), "强力一击", heavyDamage, false);
                break;

            case 3: // 生命汲取
                if (player.getHp() <= 10) {
                    System.out.println("生命值不足，无法使用生命汲取！");
                    playerTurn(player, enemy);
                    return;
                }
                player.setHp(player.getHp() - 10);
                int heal = random.nextInt(21); // 0-20
                player.setHp(Math.min(player.getHp() + heal, player.getMaxHp()));
                System.out.println("💚 你使用了生命汲取，恢复了 " + heal + " 点生命值！");
                break;

            case 4: // 使用道具
                int itemIdx = gameUI.showUseItem(player.getBackpack());
                if (itemIdx >= 0 && itemIdx < player.getBackpack().size()) {
                    Consumable item = player.getBackpack().get(itemIdx);
                    player.useConsumable(itemIdx);
                    gameUI.showItemUsed(item.getName(), item.getHealAmount());
                } else if (itemIdx != -1) {
                    System.out.println("无效选择");
                    playerTurn(player, enemy);
                    return;
                }
                break;

            default:
                System.out.println("无效选择，请重新输入");
                playerTurn(player, enemy);
                return;
        }
    }

    private void enemyTurn(Player player, Enemy enemy) {
        System.out.println("===== " + enemy.getName() + "的回合 =====");

        // Check if enemy has special behavior
        if (enemy.getName().equals("重装坦克")) {
            if (!enemy.isDefending() && random.nextInt(2) == 0) {
                // 50% chance to use defense buff
                enemy.setDefending(true);
                System.out.println("🛡️ " + enemy.getName() + " 进入防御姿态，下回合伤害减半！");
                return;
            } else if (enemy.isDefending()) {
                // When defending, deal half damage
                enemy.setDefending(false);
                int damage = calculateDamage(enemy.getAtk(), player.getDef(), 1.0) / 2;
                damage = Math.max(1, damage);
                player.setHp(player.getHp() - damage);
                gameUI.showEnemyTurn(enemy, "防御攻击", damage);
                return;
            }
        }

        // 50% normal, 50% skill
        if (random.nextInt(2) == 0) {
            // Normal attack
            int damage = calculateDamage(enemy.getAtk(), player.getDef(), 1.0);
            player.setHp(player.getHp() - damage);
            gameUI.showEnemyTurn(enemy, "普通攻击", damage);
        } else {
            // Skill attack
            Skill skill = enemy.getSkill();
            if (enemy.getName().equals("敏捷刺客")) {
                // Quick attack: 2 hits of 50%
                int damage1 = calculateDamage(enemy.getAtk(), player.getDef(), 0.5);
                int damage2 = calculateDamage(enemy.getAtk(), player.getDef(), 0.5);
                player.setHp(player.getHp() - damage1 - damage2);
                System.out.println("⚔️ " + enemy.getName() + " 对你使用了" + skill.getName() +
                    "，造成 " + damage1 + " + " + damage2 + " = " + (damage1 + damage2) + " 点伤害！");
            } else {
                int damage = calculateDamage(enemy.getAtk(), player.getDef(), skill.getDamageMultiplier());
                player.setHp(player.getHp() - damage);
                gameUI.showEnemyTurn(enemy, skill.getName(), damage);
            }
        }
    }

    private int calculateDamage(int atk, int def, double multiplier) {
        int damage = (int) (atk * multiplier) - def;
        return Math.max(1, damage);
    }
}
```

- [ ] **Step 2: Verify compilation**

Run: `javac src/service/CombatService.java`
Expected: No errors

- [ ] **Step 3: Commit**

```bash
git add src/service/CombatService.java
git commit -m "feat: add CombatService with battle logic"
```

---

### Task 11: Service - GameService.java

**Files:**
- Create: `src/service/GameService.java`

- [ ] **Step 1: Create GameService.java**

```java
package service;

import domain.Consumable;
import domain.Enemy;
import domain.Player;
import ui.GameUI;
import java.util.Random;

public class GameService {
    private GameUI gameUI;
    private CombatService combatService;
    private Random random;

    private static final Consumable[] CONSUMABLE_POOL = {
        new Consumable("桃子", 10),
        new Consumable("煎蛋", 20),
        new Consumable("花酿鸡", 30),
        new Consumable("黑背鲈鱼", 40),
        new Consumable("白玉汤", 50)
    };

    public GameService() {
        this.gameUI = new GameUI();
        this.combatService = new CombatService(gameUI);
        this.random = new Random();
    }

    public void startGame(String username) {
        gameUI.showWelcome(username);

        // Character creation
        int[] points = gameUI.createCharacter();
        Player player = new Player(username, points[0], points[1], points[2]);
        gameUI.showCharacterCreated(player);

        // Game loop
        int battleNum = 1;
        boolean continuing = true;

        while (continuing) {
            Enemy enemy = Enemy.createRandom(player.getWins());
            gameUI.showBattleStart(battleNum, enemy);

            boolean victory = combatService.fight(player, enemy);

            if (victory) {
                // Victory
                player.setWins(player.getWins() + 1);
                player.recoverHp();
                player.grow();

                gameUI.showBattleEnd(true, enemy.getName(), 0);
                gameUI.showWins(player.getWins());

                // Growth notification
                if (player.getWins() % 3 == 0 && player.getWins() > 0) {
                    gameUI.showGrowth(30, 5, 3);
                }

                // Item drop (30% chance)
                if (random.nextInt(100) < 30) {
                    Consumable item = CONSUMABLE_POOL[random.nextInt(CONSUMABLE_POOL.length)];
                    player.getBackpack().add(item);
                    gameUI.showItemObtained(item);
                }

                // Ask continue
                continuing = gameUI.askContinue();
                battleNum++;
            } else {
                // Defeat
                gameUI.showBattleEnd(false, enemy.getName(), 0);
                gameUI.showTaunt(enemy.getRandomTaunt());
                gameUI.showGameOver(player);
                continuing = false;
            }
        }
    }
}
```

- [ ] **Step 2: Verify compilation**

Run: `javac src/service/GameService.java`
Expected: No errors

- [ ] **Step 3: Commit**

```bash
git add src/service/GameService.java
git commit -m "feat: add GameService with game loop and growth systems"
```

---

### Task 12: App.java - Entry Point

**Files:**
- Modify: `src/App.java`

- [ ] **Step 1: Rewrite App.java**

```java
import ui.LoginUI;
import service.GameService;
import domain.User;

public class App {
    public static void main(String[] args) {
        LoginUI loginUI = new LoginUI();
        User user = loginUI.start();

        if (user != null) {
            GameService gameService = new GameService();
            gameService.startGame(user.getUsername());
        }
    }
}
```

- [ ] **Step 2: Verify full compilation**

Run: `javac -d out/production/TestFightinggame src/App.java src/domain/*.java src/service/*.java src/ui/*.java`
Expected: No errors

- [ ] **Step 3: Commit**

```bash
git add src/App.java
git commit -m "feat: update App entry point to connect login and game"
```

---

### Task 13: Clean up old files

**Files:**
- Delete: `src/Main.java`
- Delete: `out/` directory (compiled classes)

- [ ] **Step 1: Delete unused files**

Run: `rm src/Main.java && rm -rf out/`

- [ ] **Step 2: Commit**

```bash
git add -A
git commit -m "chore: remove unused template files and compiled output"
```

---

### Task 14: Final compilation and test

**Files:**
- None (verification only)

- [ ] **Step 1: Compile all source files**

Run: `javac -d out/production/TestFightinggame src/App.java src/domain/*.java src/service/*.java src/ui/*.java`
Expected: No errors

- [ ] **Step 2: Run the application**

Run: `java -cp out/production/TestFightinggame App`
Expected: Game starts with login menu

- [ ] **Step 3: Commit final state**

```bash
git add -A
git commit -m "feat: complete fighting game implementation"
```
