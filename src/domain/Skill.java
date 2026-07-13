package domain;

/**
 * 技能类 - 存储技能属性
 * 玩家和敌人都可以拥有技能
 */
public class Skill {
    private String name;           // 技能名称
    private int mpCost;            // 蓝量消耗
    private double damageMultiplier; // 伤害倍率（1.0=普通，1.5=猛击，1.8=强力一击）
    private String description;    // 技能描述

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
