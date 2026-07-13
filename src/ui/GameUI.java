package ui;

import domain.Consumable;
import domain.Enemy;
import domain.Player;
import java.util.ArrayList;
import java.util.Scanner;

/**
 * 游戏界面类 - 负责游戏中的所有显示和用户输入
 */
public class GameUI {
    private Scanner scanner;

    public GameUI() {
        this.scanner = new Scanner(System.in);
    }

    /**
     * 显示欢迎界面
     */
    public void showWelcome(String name) {
        System.out.println();
        System.out.println("╔══════════════════════════════════════╗");
        System.out.println("    🎮 " + name + "欢迎来到文字格斗游戏 🎮   ");
        System.out.println("╚══════════════════════════════════════╝");
    }

    /**
     * 角色创建界面 - 分配20点属性
     * @return [hpPoints, atkPoints, defPoints]
     */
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

    /**
     * 显示战斗开始信息
     */
    public void showBattleStart(int battleNum, Enemy enemy) {
        System.out.println();
        System.out.println("═══════════════════════════════════════");
        System.out.println("⚔️ 第 " + battleNum + " 场战斗开始！对手: " + enemy.getName());
        System.out.println("───────────────────────────────────────");
    }

    /**
     * 显示回合开始信息和双方血条
     */
    public void showRoundStart(int round, Player player, Enemy enemy) {
        System.out.println();
        System.out.println("⚔️ 第 " + round + " 回合开始！ ");
        System.out.println(player.getName() + ": " + getHpBar(player.getHp(), player.getMaxHp()) +
            " " + player.getHp() + "/" + player.getMaxHp() + " HP");
        System.out.println(enemy.getName() + ": " + getHpBar(enemy.getHp(), enemy.getMaxHp()) +
            " " + enemy.getHp() + "/" + enemy.getMaxHp() + " HP");
    }

    /**
     * 显示玩家回合选项
     * @return 玩家选择的行动（1-4）
     */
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

    /**
     * 显示战斗结束信息
     */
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
        System.out.print("继续下一场战斗？(1继续/2退出): ");
        String input = scanner.next();
        return input.equals("1");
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

    /**
     * 生成HP血条显示
     * 例如：[████████████████████] 100/100 HP
     */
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
