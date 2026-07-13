package domain;

/**
 * 消耗品类 - 回血道具
 * 道具列表：桃子(+10)、煎蛋(+20)、花酿鸡(+30)、黑背鲈鱼(+40)、白玉汤(+50)
 */
public class Consumable {
    private String name;      // 道具名称
    private int healAmount;   // 回复生命值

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
