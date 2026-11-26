import java.awt.Color;
import java.awt.Graphics;

public class Bullet extends GameObject {
    private Direction direction;
    private boolean playerBullet;
    private int speed;
    private boolean active;
    //mermi fonksiyonu 
    public Bullet(int x, int y, Direction direction, boolean playerBullet, int speed) {
        super(x, y, 8);
        this.direction = direction;
        this.playerBullet = playerBullet;
        this.speed = speed;
        this.active = true;
    }

    public boolean isPlayerBullet() {
        return playerBullet;
    }

    public boolean isActive() {
        return active;
    }
    
    public void setActive(boolean active) {
        this.active = active;
    }

    
    public void update() {
        if (direction == Direction.UP) {
            y -= speed;
        }
        else if (direction == Direction.DOWN) {
            y += speed;
        }
        else if (direction == Direction.LEFT) {
            x -= speed;
        }
        else if (direction == Direction.RIGHT) {
            x += speed;
        }
    }

    
    public void draw(Graphics g) {
        if (playerBullet) {
            g.setColor(Color.YELLOW);
        }
        else {
            g.setColor(Color.RED);
        }
        g.fillOval(x, y, size, size);
    }
}
