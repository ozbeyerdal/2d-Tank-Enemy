import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Image;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.util.ArrayList;
import java.util.Random;

import javax.swing.ImageIcon;
import javax.swing.JOptionPane;
import javax.swing.JPanel;

public class GamePanel extends JPanel implements Runnable,KeyListener{
    private WallMap map;
    private PlayerTank player;
    private ArrayList<EnemyTank> enemies;
    private ArrayList<Bullet> bullets;
    private ArrayList<PowerUp> powerUps;
    private Thread gameThread;
    
    private boolean running;
    private boolean paused;
    private boolean gameOver;
    private boolean scoreSaved;
    private boolean useCustomMap;
    private boolean upPressed;
    private boolean downPressed;
    private boolean leftPressed;
    private boolean rightPressed;
    private boolean firePressed;

    private int fireCooldown;
    private int level;
    private int score;
    private int enemiesSpawned;
    private int enemiesDestroyed;
    private int freezeTicks;
    private int shovelTicks;

    private Random random;
    private Image[] stageImages;

    private static final int TOTAL_ENEMIES_IN_LEVEL = 20;
    private static final int PLAYER_START_COL = 4;
    private static final int PLAYER_START_ROW = 11;
    private static final int SIDE_PANEL_X = WallMap.COLS * WallMap.TILE_SIZE;
    private static final int SIDE_PANEL_WIDTH = 210;

    public GamePanel(){
        setFocusable(true);
        addKeyListener(this);
        random = new Random();
        map = new WallMap();
        enemies = new ArrayList<EnemyTank>();
        bullets = new ArrayList<Bullet>();
        powerUps = new ArrayList<PowerUp>();

        stageImages = new Image[3];
        loadImages();
        
        useCustomMap = false;

        newGame();
        startThread();
        //bu blokta ai kullandım bilmediğim için 
        setPreferredSize(new java.awt.Dimension(
                        SIDE_PANEL_X + SIDE_PANEL_WIDTH,
                        WallMap.ROWS * WallMap.TILE_SIZE
                )
        );
    }


    private void loadImages(){
        stageImages[0] = new ImageIcon("assets/stage1.png").getImage();
        stageImages[1] = new ImageIcon("assets/stage2.png").getImage();
        stageImages[2] = new ImageIcon("assets/stage3.png").getImage();
    }


    private void startThread(){
        running = true;
        gameThread = new Thread(this);
        gameThread.start();
    }


    public void run(){
        while(running){
            if(!paused && !gameOver){
                updateGame();
            }
            repaint();
            try{
                Thread.sleep(35);
            }
            catch(InterruptedException e){
                System.out.println("Game thread stopped.");
            }
        }
    }


    public void stopGameThread(){
        running = false;
    }

    public void setUseCustomMap(boolean value){
        useCustomMap = value;
    }

    public boolean isUsingCustomMap(){
        return useCustomMap;
    }


    public void newGame(){
        level = 1;
        score = 0;
        gameOver = false;
        paused = false;
        scoreSaved = false;

        player = new PlayerTank(PLAYER_START_COL * WallMap.TILE_SIZE + 2,
                PLAYER_START_ROW * WallMap.TILE_SIZE + 2);

        prepareLevel();
    }


    private void prepareLevel(){
        map.loadLevel(level,useCustomMap);
        
        synchronized(enemies){
            enemies.clear();
        }

        synchronized(bullets){
            bullets.clear();
        }

        synchronized(powerUps){
            powerUps.clear();
        }

        enemiesSpawned = 0;
        enemiesDestroyed = 0;

        freezeTicks = 0;
        shovelTicks = 0;
        fireCooldown = 0;

        player.x = PLAYER_START_COL * WallMap.TILE_SIZE + 2;
        player.y = PLAYER_START_ROW * WallMap.TILE_SIZE + 2;
        player.setDirection(Direction.UP);
    }
    public void togglePause() {
        if (!gameOver) {
            paused = !paused;
        }
    }

    private void updateGame(){
        player.update();

        updatePlayerMovement();
        updateFire();
        updateTimers();
        spawnEnemies();
        updateEnemies();
        updateBullets();
        checkPowerUpCollection();
        checkLevelStatus();

        if(map.isBaseDestroyed()){
            finishGame("Your base was destroyed!");
        }
    }


    private void updatePlayerMovement(){
        if(upPressed){
            player.tryMove(Direction.UP,map,createEnemyTankList());
        }
        else if(downPressed){
            player.tryMove(Direction.DOWN,map,createEnemyTankList());
        }
        else if(leftPressed){
            player.tryMove(Direction.LEFT,map,createEnemyTankList());
        }
        else if(rightPressed){
            player.tryMove(Direction.RIGHT,map,createEnemyTankList());
        }
    }


    private void updateFire(){
        if(fireCooldown > 0){
            fireCooldown--;
        }
        if(!firePressed){
            return;
        }
        if(fireCooldown > 0){
            return;
        }
        int playerBulletCount = 0;
        synchronized(bullets){
            for(int i = 0; i < bullets.size(); i++){
                Bullet bullet = bullets.get(i);
                
                if(bullet.isPlayerBullet()){
                    playerBulletCount++;
                }
            }
            int allowedBullets = 1;

            if(player.getStarLevel() >= 2){
                allowedBullets = 2;
            }
            if(playerBulletCount < allowedBullets){
                bullets.add(player.createBullet());
                fireCooldown = 10;
            }
        }
    }

    private void updateTimers(){
        if(freezeTicks > 0){
            freezeTicks--;
        }
        if(shovelTicks > 0){
            shovelTicks--;
            if(shovelTicks == 0){
                map.stopBaseProtection();
            }
        }
    }

    private void spawnEnemies(){
        synchronized(enemies){
            int maxVisibleEnemies = 4;
            while(enemies.size() < maxVisibleEnemies &&
                    enemiesSpawned < TOTAL_ENEMIES_IN_LEVEL){
                int[] columns = {0,6,12,3,9};           
                int randomIndex = random.nextInt(columns.length);
                int col = columns[randomIndex];

                int x = col * WallMap.TILE_SIZE + 2;
                int y = 2;

                if(map.isPassableForTank(x,y,28)){
                    enemies.add(new EnemyTank(x,y,level));
                    enemiesSpawned++;
                }
                else{
                    break;
                }
            }
        }
    }


    private ArrayList<Tank> createEnemyTankList(){
        ArrayList<Tank> tankList = new ArrayList<Tank>();
        synchronized(enemies){
            for(int i = 0; i < enemies.size(); i++){
                tankList.add(enemies.get(i));
            }
        }
        return tankList;
    }


    private ArrayList<Tank> createAllTankList(){
        ArrayList<Tank> allTanks = new ArrayList<Tank>();
        allTanks.add(player);
        synchronized(enemies){
            for(int i = 0; i < enemies.size(); i++){
                allTanks.add(enemies.get(i));
            }
        }
        return allTanks;
    }

    private void updateEnemies(){
        if(freezeTicks > 0){
            return;
        }
        ArrayList<Tank> allTanks = createAllTankList();
        synchronized(enemies){
            for(int i = 0; i < enemies.size(); i++){
                EnemyTank enemy = enemies.get(i);
                enemy.update(map,player,allTanks);
                
                Bullet bullet = enemy.tryCreateBullet();
                if(bullet != null){
                    synchronized(bullets){
                        bullets.add(bullet);
                    }
                }
            }
        }
    }

    private void updateBullets(){
        synchronized(bullets){
            for(int i = 0; i < bullets.size(); i++){
                Bullet bullet = bullets.get(i);
                bullet.update();
                boolean hitWall = map.hitTileAtPixel(
                        bullet.getX() + bullet.getSize() / 2,
                        bullet.getY() + bullet.getSize() / 2,
                        bullet.isPlayerBullet(),
                        player.getStarLevel()
                );

                if(hitWall){
                    bullet.setActive(false);
                }

                if(bullet.getX() < -20 || bullet.getY() < -20 ||
                        bullet.getX() > SIDE_PANEL_X + 20 ||
                        bullet.getY() > WallMap.ROWS * WallMap.TILE_SIZE + 20){

                    bullet.setActive(false);
                }

                if(bullet.isActive()){
                    checkBulletHitsTank(bullet);
                }
            }

            for(int i = bullets.size() - 1; i >= 0; i--){
                Bullet bullet = bullets.get(i);
                if(!bullet.isActive()){
                    bullets.remove(i);
                }
            }
        }
    }


    private void checkBulletHitsTank(Bullet bullet){
        if(bullet.isPlayerBullet()){
            synchronized(enemies){
                for(int i = enemies.size() - 1; i >= 0; i--){
                    EnemyTank enemy = enemies.get(i);
                    
                    if(bullet.getBounds().intersects(enemy.getBounds())){
                        enemies.remove(i);
                        enemiesDestroyed++;
                        score += 100;
                        bullet.setActive(false);
                        
                        maybeSpawnPowerUp(enemy.getX(),enemy.getY());
                        break;
                    }
                }
            }
        }
        else{
            if(bullet.getBounds().intersects(player.getBounds())){
                bullet.setActive(false);
                player.loseLife();
                if(player.getLives() <= 0){
                    finishGame("You lost all lives!");
                }
            }
        }
    }


    private void maybeSpawnPowerUp(int x,int y){
        int chance = random.nextInt(100);
        if(chance >= 30){
            return;
        }
        PowerUpType[] types = PowerUpType.values();

        int randomIndex = random.nextInt(types.length);
        PowerUpType type = types[randomIndex];
        synchronized(powerUps){
            powerUps.add(new PowerUp(x,y,type));
        }
    }


    
    private void checkPowerUpCollection(){
        synchronized(powerUps){
            for(int i = powerUps.size() - 1; i >= 0; i--){
                PowerUp powerUp = powerUps.get(i);
                if(player.getBounds().intersects(powerUp.getBounds())){
                    applyPowerUp(powerUp.getType());
                    powerUps.remove(i);
                }
            }
        }
    }

    private void applyPowerUp(PowerUpType type){
        if(type == PowerUpType.EXTRA_LIFE){
            player.addLife();
        }
        else if(type == PowerUpType.STAR){
            player.addStar();
        }
        else if(type == PowerUpType.BOMB){
            synchronized(enemies){
                int destroyed = enemies.size();
                enemies.clear();
                enemiesDestroyed += destroyed;
                score += destroyed * 100;
            }
        }
        else if(type == PowerUpType.CLOCK){
            freezeTicks = 180;
        }
        else if(type == PowerUpType.SHOVEL){
            shovelTicks = 240;
            map.startBaseProtection();
        }
        else if(type == PowerUpType.SHIELD){
            player.setImmortality(240);
        }
    }


    private void checkLevelStatus(){
        if(enemiesDestroyed >= TOTAL_ENEMIES_IN_LEVEL &&
                enemiesSpawned >= TOTAL_ENEMIES_IN_LEVEL){
            if(level < 3){
                level++;
                JOptionPane.showMessageDialog(this,"Level completed!"+JOptionPane.PLAIN_MESSAGE);
                prepareLevel();
            }
            else{
                finishGame("Congratulations!");
            }
        }
    }


    private void finishGame(String message){
        if(gameOver){
            return;
        }
        gameOver = true;
        if(!scoreSaved){
            scoreSaved = true;
            String name = JOptionPane.showInputDialog(this,message + "\nYour score: " + 
            score + "\nEnter your name:");

            
            if(name == null || name.length() == 0){
                name = "Player";
            }
            ScoreManager.saveScore(name,score);
        }
    }

    public void paintComponent(Graphics g){
        super.paintComponent(g);
        map.draw(g);
        synchronized(powerUps){
            for(int i = 0; i < powerUps.size(); i++){
                PowerUp powerUp = powerUps.get(i);
                powerUp.draw(g);
            }
        }

        synchronized(enemies){
            for(int i = 0; i < enemies.size(); i++){
                EnemyTank enemy = enemies.get(i);
                enemy.draw(g);
            }
        }

        player.draw(g);
        synchronized(bullets){
            for(int i = 0; i < bullets.size(); i++){
                Bullet bullet = bullets.get(i);
                bullet.draw(g);
            }
        }
        map.drawBushes(g);
        drawSidePanel(g);
        if(paused){
            drawCenteredMessage(g,"PAUSED");
        }

        if(gameOver){
            drawCenteredMessage(g,"GAME OVER");
        }
    }
    private void drawSidePanel(Graphics g){
        g.setColor(new Color(45,45,45));
        g.fillRect(SIDE_PANEL_X,0,SIDE_PANEL_WIDTH,WallMap.ROWS * WallMap.TILE_SIZE);

        g.setColor(Color.WHITE);
        g.setFont(new Font("SERİF",Font.BOLD,18));
        g.drawString("BATTLE CITY",SIDE_PANEL_X + 35,35);
        g.setFont(new Font("SERİF",Font.PLAIN,14));

        g.drawString("Level: " + level,SIDE_PANEL_X + 25,80);
        g.drawString("Lives: " + player.getLives(),SIDE_PANEL_X + 25,105);
        g.drawString("Score: " + score,SIDE_PANEL_X + 25,130);
        g.drawString("Enemies: " + enemiesDestroyed + "/" + TOTAL_ENEMIES_IN_LEVEL,
                SIDE_PANEL_X + 25,155);
        g.drawString("Star Level: " + player.getStarLevel(),SIDE_PANEL_X + 25,180);

        
        if(freezeTicks > 0){
            g.drawString("Clock active",SIDE_PANEL_X + 25,215);
        }

        if(shovelTicks > 0){
            g.drawString("Shovel active",SIDE_PANEL_X + 25,240);
        }

        
        g.drawString("W A S D: Move",SIDE_PANEL_X + 25,275);
        g.drawString("SPACE: Fire",SIDE_PANEL_X + 25,300);
        g.drawString("P: Pause",SIDE_PANEL_X + 25,325);
        g.drawString("N: New Game",SIDE_PANEL_X + 25,350);
        g.drawString("Level preview:",SIDE_PANEL_X + 25,375);
    }

    
    private void drawCenteredMessage(Graphics g,String message){
        g.setColor(Color.WHITE);
        g.setFont(new Font("SERİF",Font.BOLD,28));
        int x = 40;
        int y = WallMap.ROWS * WallMap.TILE_SIZE / 2;

        g.drawString(message,x,y);
    }

    public void keyPressed(KeyEvent event){
        int key = event.getKeyCode();
        if(key == KeyEvent.VK_W){
            upPressed = true;
        }
        else if(key == KeyEvent.VK_S){
            downPressed = true;
        }
        else if(key == KeyEvent.VK_A){
            leftPressed = true;
        }
        else if(key == KeyEvent.VK_D){
            rightPressed = true;
        }
        else if(key == KeyEvent.VK_SPACE){
            firePressed = true;
        }
        else if(key == KeyEvent.VK_P){
            togglePause();
        }
        else if(key == KeyEvent.VK_N){
            newGame();
        }
    }


    public void keyReleased(KeyEvent event){
        int key = event.getKeyCode();
        if(key == KeyEvent.VK_W){
            upPressed = false;
        }
        else if(key == KeyEvent.VK_S){
            downPressed = false;
        }
        else if(key == KeyEvent.VK_A){
            leftPressed = false;
        }
        else if(key == KeyEvent.VK_D){
            rightPressed = false;
        }
        else if(key == KeyEvent.VK_SPACE){
            firePressed = false;
        }
    }

    public void keyTyped(KeyEvent event){
    }
}