import java.awt.Color;
import java.awt.Graphics;
import java.util.ArrayList;

public class PlayerTank extends Tank {
    private int lives;
    private int Level;
    private int immortality;

    public PlayerTank(int x, int y) {
        super(x, y, 28, 4);
        lives=3;
        Level=0;
        immortality=0;
    }

    public int getLives() {
        return lives;
    }

    public void addLife() {
        lives++;
    }

    public void loseLife() {
        if (immortality > 0) {
            return;
        }
        lives--;
        immortality = 80;
        x = 9*WallMap.TILE_SIZE+ 2;
        y = 11* WallMap.TILE_SIZE+2;
        direction = Direction.UP;
    }

    public int getStarLevel() {
        return Level;
    }

    public void addStar() {
        if (Level<3) {
            Level++;
        }
    }

    public void setImmortality(int imm){
    		immortality = imm;
    }

    public boolean isInvincible(){
        return immortality> 0;
    }

    public void update(){
        if (immortality> 0){
        		immortality--;
        }
    }

    public void tryMove(Direction direct, WallMap map, ArrayList<Tank> enemyTanks) {
        direction = direct;

        int newX = x;
        int newY = y;

        if (direct == Direction.UP) {
            newY-=speed;
        }
        else if (direct == Direction.DOWN) {
            newY+=speed;
        }
        else if (direct == Direction.LEFT) {
            newX -=speed;
        }
        else if (direct == Direction.RIGHT) {
            newX += speed;
        }

        if (map.isPassableForTank(newX,newY, size) && !collidesOtherTank(newX, newY, enemyTanks)) {
            x =newX;
            y =newY;
        }
    }

    
    public Bullet createBullet() {
        int bulletX = x + size / 2 ;
        int bulletY = y + size / 2;
        int bulletSpeed = 8;

        if (Level >= 1) {
            bulletSpeed = 12;
        }

        if (direction == Direction.UP) {
            bulletY =y-8;
        }
        else if (direction == Direction.DOWN) {
            bulletY =y+size;
        }
        else if (direction == Direction.LEFT) {
            bulletX =x-8;
        }
        else if (direction == Direction.RIGHT) {
            bulletX =x+size;
        }

        return new Bullet(bulletX, bulletY, direction, true, bulletSpeed);
    }

    
    public void draw(Graphics g) {
        if (isInvincible()) {
            g.setColor(Color.ORANGE);
            g.fillOval(lives, immortality, immortality, Level);
        }
        g.setColor(Color.WHITE);
        g.fillOval(x, y, size, size);
        g.setColor(Color.ORANGE);
        g.drawOval(x, y, size, size);

        
        int centerX = x +size / 2;
        int centerY = y +size / 2;

        if (direction == Direction.UP) {
            g.fillRect(centerX-3, y- 4,6,16);
        }

        else if (direction == Direction.DOWN) {
            g.fillRect(centerX-3,y+size-12,6, 16);
        }

        else if (direction == Direction.LEFT) {
            g.fillRect(x -4,centerY-3,16, 6);
        }

        else if (direction == Direction.RIGHT) {
            g.fillRect(x +size-12,centerY -3,16, 6);
        }
    }
}
