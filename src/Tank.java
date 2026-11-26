import java.awt.Graphics;
import java.awt.Rectangle;
import java.util.ArrayList;

public abstract class Tank extends GameObject {
    protected Direction direction;
    public int speed;
    public boolean alive;

    public Tank(int x, int y, int size, int speed) {
        super(x, y, size);
        this.speed = speed;
        this.direction = Direction.UP;
        this.alive = true;
    }

    public Direction getDirection() {
        return direction;
    }

    public void setDirection(Direction direction) {
        this.direction = direction;
    }

    public boolean isAlive() {
        return alive;
    }

    public void setAlive(boolean alive) {
        this.alive = alive;
    }

    //çarpışma kontrolü
    public boolean collidesOtherTank(int newX, int newY, ArrayList<Tank> tanks) {
        for (int i = 0; i < tanks.size(); i++) {
            Tank other = tanks.get(i);
            if (other == this) {
                continue;
            }
            else if (other.isAlive()) {
                boolean xcontroller =
                        newX < other.x + size &&
                        newX + size > other.x;

                boolean ycontroller =
                        newY < other.y + size &&
                        newY + size > other.y;

                if (xcontroller && ycontroller) {
                    return true;
                }
            }
        }
        return false;
    }
    public abstract void draw(Graphics g);
}
