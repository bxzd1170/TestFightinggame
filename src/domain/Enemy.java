package domain;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;

/**
 * 敌人类 - 存储敌人的属性和行为
 * 每个敌人有：名称、生命值、攻击力、防御力、技能、嘲讽语录
 */
public class Enemy {
    private String name;
    private int hp, maxHp;
    private int atk, def;
    private Skill skill;
    private boolean defending;
    private List<String> taunts;

    private static final Random random = new Random();

    /**
     * 构造方法
     * @param name 敌人名称
     * @param hp 生命值
     * @param atk 攻击力
     * @param def 防御力
     * @param skill 特殊技能
     * @param taunts 嘲讽语录数组
     */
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

    /**
     * 随机创建敌人（根据玩家胜场数进行属性缩放）
     * @param winCount 玩家当前胜场数
     * @return 随机生成的敌人对象
     */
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
