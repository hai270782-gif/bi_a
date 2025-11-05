package bi_a;

import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;

public class Ball extends Circle {
    private final int id;
    public double vx, vy;
    private boolean active = true;

    public Ball(int id, double x, double y, double vx, double vy, double radius, Color color) {
        super(x, y, radius, color);
        this.id = id;
        this.vx = vx;
        this.vy = vy;
    }

    // 🏷️ Trả về số hiệu của bóng (đổi tên để tránh trùng phương thức getId() của lớp cha)
    public int getBallId() {
        return id;
    }

    public boolean isActive() {
        return active;
    }

    public void deactivate() {
        active = false;
    }

    public void move() {
        if (!active) return;

        double x = getCenterX();
        double y = getCenterY();

        // Va chạm biên
        if (x <= getRadius() || x >= 800 - getRadius()) {
            vx = -vx;
            if (x <= getRadius()) setCenterX(getRadius());
            if (x >= 800 - getRadius()) setCenterX(800 - getRadius());
        }
        if (y <= getRadius() || y >= 600 - getRadius()) {
            vy = -vy;
            if (y <= getRadius()) setCenterY(getRadius());
            if (y >= 600 - getRadius()) setCenterY(600 - getRadius());
        }

        // Di chuyển bóng
        setCenterX(getCenterX() + vx);
        setCenterY(getCenterY() + vy);
    }

    // ⚙️ Va chạm với chướng ngại vật (hình chữ nhật)
    public void checkObstacleCollision(Rectangle obstacle) {
        if (!active) return;

        double x = getCenterX();
        double y = getCenterY();
        double r = getRadius();

        double left = obstacle.getX();
        double right = obstacle.getX() + obstacle.getWidth();
        double top = obstacle.getY();
        double bottom = obstacle.getY() + obstacle.getHeight();

        if (x + r > left && x - r < right && y + r > top && y - r < bottom) {
            double overlapX = Math.min(right - (x - r), (x + r) - left);
            double overlapY = Math.min(bottom - (y - r), (y + r) - top);

            if (overlapX < overlapY) {
                vx = -vx;
                if (x < left) setCenterX(left - r);
                else setCenterX(right + r);
            } else {
                vy = -vy;
                if (y < top) setCenterY(top - r);
                else setCenterY(bottom + r);
            }
        }
    }
}
