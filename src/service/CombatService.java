package service;

import domain.Consumable;
import domain.Enemy;
import domain.Player;
import domain.Skill;
import ui.GameUI;
import java.util.Random;

/**
 * 战斗服务类 - 处理回合制战斗逻辑
 * 流程：玩家回合 → 判断敌人死亡 → 敌人回合 → 判断玩家死亡 → 下一回合
 */
public class CombatService {
    private GameUI gameUI;
    private Random random;

    public CombatService(GameUI gameUI) {
        this.gameUI = gameUI;
        this.random = new Random();
    }

    /**
     * 执行一场战斗
     * @return 玩家胜利返回true，失败返回false
     */
    public boolean fight(Player player, Enemy enemy) {
        int round = 1;

        while (player.isAlive() && enemy.isAlive()) {
            gameUI.showRoundStart(round, player, enemy);

            // Player turn
            playerTurn(player, enemy);

            // Check if enemy is dead
            if (!enemy.isAlive()) {
                return true;
            }

            // Enemy turn
            enemyTurn(player, enemy);

            // Check if player is dead
            if (!player.isAlive()) {
                return false;
            }

            round++;
        }
        return player.isAlive();
    }

    /**
     * 玩家回合 - 选择行动并执行
     * 1.普通攻击 2.强力一击(消耗10HP) 3.生命汲取(消耗10HP) 4.使用道具
     */
    private void playerTurn(Player player, Enemy enemy) {
        int choice = gameUI.showPlayerTurn(player);

        switch (choice) {
            case 1: // Normal attack
                Skill normalAttack = player.getSkills().get(0);
                int damage = calculateDamage(player.getAtk(), enemy.getDef(), normalAttack.getDamageMultiplier());
                enemy.setHp(enemy.getHp() - damage);
                gameUI.showPlayerAttack(player.getName(), enemy.getName(), "普通攻击", damage, false);
                break;

            case 2: // Heavy strike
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

            case 3: // Life drain
                if (player.getHp() <= 10) {
                    System.out.println("生命值不足，无法使用生命汲取！");
                    playerTurn(player, enemy);
                    return;
                }
                player.setHp(player.getHp() - 10);
                int heal = random.nextInt(21);
                player.setHp(Math.min(player.getHp() + heal, player.getMaxHp()));
                System.out.println("💚 你使用了生命汲取，恢复了 " + heal + " 点生命值！");
                break;

            case 4: // Use item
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

    /**
     * 敌人回合 - 50%概率普通攻击，50%概率使用技能
     * 重装坦克有特殊防御姿态机制
     */
    private void enemyTurn(Player player, Enemy enemy) {
        System.out.println("===== " + enemy.getName() + "的回合 =====");

        // Tank special behavior
        if (enemy.getName().equals("重装坦克")) {
            if (!enemy.isDefending() && random.nextInt(2) == 0) {
                enemy.setDefending(true);
                System.out.println("🛡️ " + enemy.getName() + " 进入防御姿态，下回合伤害减半！");
                return;
            } else if (enemy.isDefending()) {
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
            int damage = calculateDamage(enemy.getAtk(), player.getDef(), 1.0);
            player.setHp(player.getHp() - damage);
            gameUI.showEnemyTurn(enemy, "普通攻击", damage);
        } else {
            Skill skill = enemy.getSkill();
            if (enemy.getName().equals("敏捷刺客")) {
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

    /**
     * 计算伤害
     * 公式：伤害 = 攻击力 × 倍率 - 防御力（最小为1）
     */
    private int calculateDamage(int atk, int def, double multiplier) {
        int damage = (int) (atk * multiplier) - def;
        return Math.max(1, damage);
    }
}
