import ui.LoginUI;
import service.GameService;
import domain.User;

/**
 * 游戏主入口
 * 流程：登录/注册 → 创建角色 → 战斗循环
 */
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
