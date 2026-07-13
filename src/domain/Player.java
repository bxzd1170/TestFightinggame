package domain;

import java.util.ArrayList;
import java.util.Random;

/**
 * 玩家类 - 存储玩家角色属性
 * 包含：生命值、攻击力、防御力、蓝量、胜场、技能列表、背包
 */
public class Player {
    private String name;    // 角色名称（来自登录用户名）
    private int hp, maxHp;  // 当前生命值/最大生命值（初始100 + 分配点数×10）
    private int atk, def;   // 攻击力/防御力
    private int mp, maxMp;  // 当前蓝量/最大蓝量
    private int wins;       // 胜场数
    private ArrayList<Skill> skills;         // 技能列表
    private ArrayList<Consumable> backpack;  // 背包（消耗品）

    private static final Random random = new Random();

    /**
     * 构造方法 - 根据分配的属性点数创建玩家
     * @param name 角色名称
     * @param hpPoints 生命值分配点数（每点+10HP）
     * @param atkPoints 攻击力分配点数（每点+2ATK）
     * @param defPoints 防御力分配点数（每点+1DEF）
     */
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

    /**
     * 初始化玩家技能列表
     * 普通攻击：无消耗，100%伤害
     * 强力一击：消耗10HP，180%伤害
     * 生命汲取：消耗10HP，恢复0-20HP
     */
    private void initSkills() {
        skills.add(new Skill("普通攻击", 0, 1.0, "标准攻击方式"));
        skills.add(new Skill("强力一击", 10, 1.8, "高伤害但消耗生命"));
        skills.add(new Skill("生命汲取", 10, 0, "恢复0-20点生命值"));
    }

    /**
     * 玩家成长 - 每3胜提升属性
     * HP+30, ATK+5, DEF+3
     */
    public void grow() {
        if (wins > 0 && wins % 3 == 0) {
            maxHp += 30;
            hp = Math.min(hp + 30, maxHp);
            atk += 5;
            def += 3;
        }
    }

    /**
     * 战斗胜利后恢复生命值（20-40点）
     */
    public void recoverHp() {
        int recover = 20 + random.nextInt(21); // 20-40
        hp = Math.min(hp + recover, maxHp);
    }

    /**
     * 使用消耗品恢复生命值
     * @param index 背包中道具的索引
     * @return 是否使用成功
     */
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
