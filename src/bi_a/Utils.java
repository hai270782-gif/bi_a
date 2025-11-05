package bi_a;

import javafx.scene.shape.Circle;

public class Utils {
    // ✅ Thắng khi bóng chạm vào vùng 1/3 bán kính lỗ
    public static boolean isInHole(Circle ball, Circle hole) {
        double dx = ball.getCenterX() - hole.getCenterX();
        double dy = ball.getCenterY() - hole.getCenterY();
        double distance = Math.sqrt(dx * dx + dy * dy);

        return distance < hole.getRadius() - ball.getRadius() / 3;
    }
}
