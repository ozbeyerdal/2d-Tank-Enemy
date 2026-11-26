import java.awt.Color;
import java.awt.Graphics;
import java.util.ArrayList;
import java.util.Random;

public class EnemyTank extends Tank {
    private int moveCounter;
    private int shootCounter;
    private Random random;

    public EnemyTank(int x, int y, int level) {
        super(x, y, 28, 2 + level);
        direction = Direction.DOWN;
        moveCounter = 0;
        shootCounter = 40;
        random = new Random();
    }

    
    public Bullet tryCreateBullet() {
        shootCounter--;
        if (shootCounter <= 0) {
            shootCounter = 60 + random.nextInt(80);

            int bulletX = x + size / 2;
            int bulletY = y + size / 2;

            if (direction == Direction.UP) {
                bulletY = y - 8;
            }
            else if (direction == Direction.DOWN) {
                bulletY = y + size;
            }
            else if (direction == Direction.LEFT) {
                bulletX = x - 8;
            }
            else if (direction == Direction.RIGHT) {
                bulletX = x + size;
            }
            return new Bullet(bulletX, bulletY, direction, false, 6);
        }
        return null;
    }

    
    public void update(WallMap map, PlayerTank player, ArrayList<Tank> allTanks) {
        moveCounter--;

        if (moveCounter <= 0) {
            chooseDirectionTowardBaseSometimes();
            moveCounter = 20 + random.nextInt(50);
        }
        int newX = x;
        int newY = y;

        if (direction == Direction.UP) {
            newY -= speed;
        }
        else if (direction == Direction.DOWN) {
            newY += speed;
        }
        else if (direction == Direction.LEFT) {
            newX -= speed;
        }
        else if (direction == Direction.RIGHT) {
            newX += speed;
        }

        if (map.isPassableForTank(newX, newY, size) && !collidesOtherTank(newX, newY, allTanks)) {
            x = newX;
            y = newY;
        }
        else {
            chooseRandomDirection();
        }
    }

    //base hareketlendirmesi	
    private void chooseDirectionTowardBaseSometimes() {
        int value = random.nextInt(100);

        if (value < 45) {
            direction = Direction.DOWN;
        }
        else {
            chooseRandomDirection();
        }
    }

    
    private void chooseRandomDirection() {
        int value = random.nextInt(4);

        if (value == 0) {
            direction = Direction.UP;
        }
        else if (value == 1) {
            direction = Direction.DOWN;
        }
        else if (value == 2) {
            direction = Direction.LEFT;
        }
        else {
            direction = Direction.RIGHT;
        }
    }

    public void draw(Graphics g) {
        g.setColor(Color.RED);
        g.fillRect(x, y, size, size);

        g.setColor(Color.BLACK);
        g.drawRect(x, y, size, size);


        int centerX = x + size / 2;
        int centerY = y + size / 2;

        if (direction == Direction.UP) {
            g.fillRect(centerX - 3, y - 4, 6, 16);
        }
        else if (direction == Direction.DOWN) {
            g.fillRect(centerX - 3, y + size - 12, 6, 16);
        }
        else if (direction == Direction.LEFT) {
            g.fillRect(x - 4, centerY - 3, 16, 6);
        }
        else if (direction == Direction.RIGHT) {
            g.fillRect(x + size - 12, centerY - 3, 16, 6);
        }
    }
}
