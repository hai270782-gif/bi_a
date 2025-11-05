package bi_a;

import javafx.animation.AnimationTimer;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.Text;
import javafx.stage.Stage;
import java.util.*;

public class BilliardApp extends Application {
    private static final int WIDTH = 800;
    private static final int HEIGHT = 600;
    private static final int BALL_COUNT = 8;

    private int currentLevel = 1;
    private final List<Ball> balls = new ArrayList<>();
    private final List<Rectangle> obstacles = new ArrayList<>();
    private Circle hole;
    private boolean levelWon = false;

    @Override
    public void start(Stage stage) {
        startLevel(stage, 1);
    }

    private void startLevel(Stage stage, int level) {
        Pane root = new Pane();
        root.setPrefSize(WIDTH, HEIGHT);
        obstacles.clear();
        balls.clear();
        levelWon = false;

        Random rand = new Random();

        // 🎯 Lỗ
        double hx = WIDTH / 2.0;
        double hy = HEIGHT / 2.0;
        if (level == 2) hx = 700;
        if (level == 3) hy = 100;
        hole = new Circle(hx, hy, 45, Color.BLACK);
        root.getChildren().add(hole);

        // 🎱 Tạo nhiều bóng
        for (int i = 0; i < BALL_COUNT; i++) {
            double x = rand.nextDouble() * (WIDTH - 100) + 50;
            double y = rand.nextDouble() * (HEIGHT - 100) + 50;
            double vx = rand.nextDouble() * 6 - 3;
            double vy = rand.nextDouble() * 6 - 3;
            Color color = Color.hsb(rand.nextDouble() * 360, 1, 1);
            Ball b = new Ball(i + 1, x, y, vx, vy, 18, color);
            balls.add(b);
            root.getChildren().add(b);

            // số trên bóng
            Text num = new Text(Integer.toString(i + 1));
            num.setFont(Font.font(14));
            num.setFill(Color.WHITE);
            root.getChildren().add(num);

            // cập nhật vị trí số
            new AnimationTimer() {
                @Override
                public void handle(long now) {
                    if (b.isVisible()) {
                        num.setX(b.getCenterX() - 4);
                        num.setY(b.getCenterY() + 4);
                    } else {
                        num.setVisible(false);
                        stop();
                    }
                }
            }.start();
        }

        // 🧱 Chướng ngại vật
        if (level == 1) {
            obstacles.add(new Rectangle(300, 200, 200, 20));
        } else if (level == 2) {
            obstacles.add(new Rectangle(200, 300, 400, 20));
            obstacles.add(new Rectangle(400, 100, 20, 200));
        } else if (level == 3) {
            obstacles.add(new Rectangle(150, 150, 500, 20));
            obstacles.add(new Rectangle(200, 400, 400, 20));
            obstacles.add(new Rectangle(380, 200, 40, 200));
        }

        for (Rectangle rect : obstacles) {
            rect.setFill(Color.DARKBLUE);
            root.getChildren().add(rect);
        }

        // Info
        Text info = new Text("Màn " + level);
        info.setFont(Font.font(24));
        info.setFill(Color.WHITE);
        info.setX(10);
        info.setY(30);
        root.getChildren().add(info);

        Scene scene = new Scene(root, WIDTH, HEIGHT, Color.DARKGREEN);
        stage.setScene(scene);
        stage.setTitle("🎱 Billiard - Màn " + level);
        stage.show();

        AnimationTimer timer = new AnimationTimer() {
            @Override
            public void handle(long now) {
                if (levelWon) return;

                for (Ball ball : balls) {
                    if (!ball.isActive()) continue;
                    ball.move();

                    for (Rectangle obs : obstacles)
                        ball.checkObstacleCollision(obs);

                    if (Utils.isInHole(ball, hole)) {
                        ball.setVisible(false);
                        ball.deactivate();
                        if (!levelWon) {
                            levelWon = true;
                            stop();
                            winLevel(stage, ball.getBallId());
                        }
                    }
                }
            }
        };
        timer.start();
    }

    // ✅ Khi thắng màn
    private void winLevel(Stage stage, int ballNumber) {
        Pane winPane = new Pane();
        winPane.setPrefSize(WIDTH, HEIGHT);

        Text winText = new Text("🎉 Bóng số " + ballNumber + " đã rơi vào lỗ!\nBạn thắng màn " + currentLevel + "!");
        winText.setFont(Font.font(32));
        winText.setFill(Color.YELLOW);
        winText.setX(120);
        winText.setY(280);
        winPane.getChildren().add(winText);

        Scene winScene = new Scene(winPane, WIDTH, HEIGHT, Color.BLACK);
        stage.setScene(winScene);

        new Thread(() -> {
            try {
                Thread.sleep(2000);
            } catch (InterruptedException ignored) {}
            Platform.runLater(() -> {
                currentLevel++;
                if (currentLevel <= 3)
                    startLevel(stage, currentLevel);
                else {
                    Text done = new Text("🏆 Chúc mừng! Bạn đã hoàn thành tất cả các màn!");
                    done.setFont(Font.font(28));
                    done.setFill(Color.LIME);
                    done.setX(120);
                    done.setY(300);
                    winPane.getChildren().clear();
                    winPane.getChildren().add(done);
                }
            });
        }).start();
    }

    public static void main(String[] args) {
        launch();
    }
}
