package service;

import domain.Consumable;
import domain.Enemy;
import domain.Player;
import ui.GameUI;
import java.util.Random;

/**
 * 游戏服务类 - 控制游戏主流程
 * 流程：角色创建 → 战斗循环 → 结算
 */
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

    /**
     * 开始游戏
     * @param username 玩家用户名
     */
    public void startGame(String username) {
        gameUI.showWelcome(username);

        int[] points = gameUI.createCharacter();
        Player player = new Player(username, points[0], points[1], points[2]);
        gameUI.showCharacterCreated(player);

        int battleNum = 1;
        boolean continuing = true;

        while (continuing) {
            Enemy enemy = Enemy.createRandom(player.getWins());
            gameUI.showBattleStart(battleNum, enemy);

            boolean victory = combatService.fight(player, enemy);

            if (victory) {
                player.setWins(player.getWins() + 1);
                player.recoverHp();
                player.grow();

                gameUI.showBattleEnd(true, enemy.getName(), 0);
                gameUI.showWins(player.getWins());

                if (player.getWins() % 3 == 0 && player.getWins() > 0) {
                    gameUI.showGrowth(30, 5, 3);
                }

                // Item drop (30% chance)
                if (random.nextInt(100) < 30) {
                    Consumable item = CONSUMABLE_POOL[random.nextInt(CONSUMABLE_POOL.length)];
                    player.getBackpack().add(item);
                    gameUI.showItemObtained(item);
                }

                continuing = gameUI.askContinue();
                battleNum++;
            } else {
                gameUI.showBattleEnd(false, enemy.getName(), 0);
                gameUI.showTaunt(enemy.getRandomTaunt());
                gameUI.showGameOver(player);
                continuing = false;
            }
        }
    }
}
