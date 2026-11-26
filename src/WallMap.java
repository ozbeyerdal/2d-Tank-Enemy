import java.awt.Color;
import java.awt.Graphics;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.PrintWriter;

public class WallMap {
    public static final int ROWS = 13;
    public static final int COLS = 13;
    public static final int TILE_SIZE = 32;

    private int[][] map;
    private boolean baseDestroyed;
    private boolean baseProtected;
    private int[] savedBaseRows;
    private int[] savedBaseCols;
    private int[] savedBaseValues;

    public WallMap() {
        map = new int[ROWS][COLS];
        savedBaseRows = new int[] {11, 11, 11, 12, 12};
        savedBaseCols = new int[] {5, 6, 7, 5, 7};
        savedBaseValues = new int[5];
        loadLevel(1, false);
    }

    public void loadLevel(int level, boolean useCustomMap) {
        baseDestroyed = false;
        baseProtected = false;

        if (useCustomMap && level == 1) {
            if (loadCustomMap()) {
                return;
            }
        }

        if (level == 1) {
            loadStageOne();
        }
        else if (level == 2) {
            loadStageTwo();
        }
        else {
            loadStageThree();
        }
    }

    private void clearMap() {
        for (int r = 0; r < ROWS; r++) {
            for (int c = 0; c < COLS; c++) {
                map[r][c] = Tile.EMPTY;
            }
        }
    }

    private void putBase() {
        map[12][6] = Tile.BASE;
        map[11][5] = Tile.BRICK;
        map[11][6] = Tile.BRICK;
        map[11][7] = Tile.BRICK;
        map[12][5] = Tile.BRICK;
        map[12][7] = Tile.BRICK;
    }

    private void loadStageOne() {
        clearMap();

        int[][] bricks = {
            {2,1},{2,2},{2,4},{2,5},{2,7},{2,8},{2,10},{2,11},
            {4,1},{4,2},{4,4},{4,5},{4,7},{4,8},{4,10},{4,11},
            {6,1},{6,2},{6,4},{6,5},{6,7},{6,8},{6,10},{6,11},
            {8,3},{8,4},{8,8},{8,9},
            {9,1},{9,11}
        };
        fillTiles(bricks, Tile.BRICK);

        int[][] steel = {
            {5,6},{7,6},{10,3},{10,9}
        };
        fillTiles(steel, Tile.STEEL);

        int[][] bushes = {
            {3,6},{4,6},{5,3},{5,9},{7,3},{7,9}
        };
        fillTiles(bushes, Tile.BUSH);

        putBase();
    }

    private void loadStageTwo() {
        clearMap();

        int[][] bricks = {
            {1,2},{1,3},{1,9},{1,10},
            {2,2},{2,5},{2,6},{2,7},{2,10},
            {3,5},{3,7},
            {4,1},{4,2},{4,10},{4,11},
            {6,1},{6,3},{6,5},{6,7},{6,9},{6,11},
            {7,1},{7,3},{7,9},{7,11},
            {9,2},{9,3},{9,9},{9,10},
            {10,4},{10,8}
        };
        fillTiles(bricks, Tile.BRICK);

        int[][] steel = {
            {3,3},{3,9},{5,5},{5,7},{8,6},{10,1},{10,11}
        };
        fillTiles(steel, Tile.STEEL);

        int[][] bushes = {
            {1,6},{2,6},{3,6},{8,2},{8,3},{8,9},{8,10}
        };
        fillTiles(bushes, Tile.BUSH);

        int[][] water = {
            {5,1},{5,2},{5,10},{5,11}
        };
        fillTiles(water, Tile.WATER);

        putBase();
    }

    private void loadStageThree() {
        clearMap();

        int[][] bricks = {
            {1,1},{1,2},{1,4},{1,8},{1,10},{1,11},
            {2,4},{2,6},{2,8},
            {3,2},{3,3},{3,4},{3,8},{3,9},{3,10},
            {5,1},{5,2},{5,5},{5,7},{5,10},{5,11},
            {6,2},{6,5},{6,7},{6,10},
            {7,2},{7,3},{7,9},{7,10},
            {8,4},{8,5},{8,7},{8,8},
            {9,1},{9,3},{9,9},{9,11},
            {10,1},{10,5},{10,7},{10,11}
        };
        fillTiles(bricks, Tile.BRICK);

        int[][] steel = {
            {2,2},{2,10},{4,6},{6,6},{8,6},{10,3},{10,9}
        };
        fillTiles(steel, Tile.STEEL);

        int[][] bushes = {
            {3,6},{4,2},{4,10},{7,6},{9,5},{9,7}
        };
        fillTiles(bushes, Tile.BUSH);

        int[][] water = {
            {4,4},{4,8},{6,4},{6,8}
        };
        fillTiles(water, Tile.WATER);

        putBase();
    }

    private void fillTiles(int[][] positions, int value) {
        for (int i = 0; i < positions.length; i++) {
            int r = positions[i][0];
            int c = positions[i][1];

            if (r >= 0 && r < ROWS && c >= 0 && c < COLS) {
                map[r][c] = value;
            }
        }
    }

    public boolean isBaseDestroyed() {
        return baseDestroyed;
    }

    public boolean isPassableForTank(int x, int y, int size) {
        if (x < 0 || y < 0 || x + size > COLS * TILE_SIZE || y + size > ROWS * TILE_SIZE) {
            return false;
        }

        int leftCol = x / TILE_SIZE;
        int rightCol = (x + size - 1) / TILE_SIZE;
        int topRow = y / TILE_SIZE;
        int bottomRow = (y + size - 1) / TILE_SIZE;

        for (int r = topRow; r <= bottomRow; r++) {
            for (int c = leftCol; c <= rightCol; c++) {
                if (!isTilePassableForTank(map[r][c])) {
                    return false;
                }
            }
        }

        return true;
    }

    private boolean isTilePassableForTank(int tile) {
        return tile == Tile.EMPTY || tile == Tile.BUSH;
    }

    public boolean hitTileAtPixel(int x, int y, boolean fromPlayer, int playerStarLevel) {
        if (x < 0 || y < 0 || x >= COLS * TILE_SIZE || y >= ROWS * TILE_SIZE) {
            return true;
        }

        int row = y / TILE_SIZE;
        int col = x / TILE_SIZE;
        int tile = map[row][col];

        if (tile == Tile.EMPTY || tile == Tile.BUSH || tile == Tile.WATER) {
            return false;
        }

        if (tile == Tile.BRICK) {
            map[row][col] = Tile.EMPTY;
            return true;
        }

        if (tile == Tile.STEEL) {
            if (fromPlayer && playerStarLevel >= 3) {
                map[row][col] = Tile.EMPTY;
            }
            return true;
        }

        if (tile == Tile.BASE) {
            baseDestroyed = true;
            return true;
        }

        return false;
    }

    public void startBaseProtection() {
        if (!baseProtected) {
            for (int i = 0; i < savedBaseValues.length; i++) {
                savedBaseValues[i] = map[savedBaseRows[i]][savedBaseCols[i]];
            }
        }

        baseProtected = true;

        for (int i = 0; i < savedBaseValues.length; i++) {
            map[savedBaseRows[i]][savedBaseCols[i]] = Tile.STEEL;
        }
    }

    public void stopBaseProtection() {
        if (!baseProtected) {
            return;
        }

        baseProtected = false;

        for (int i = 0; i < savedBaseValues.length; i++) {
            map[savedBaseRows[i]][savedBaseCols[i]] = savedBaseValues[i];
        }
    }

    public int[][] copyMap() {
        int[][] copy = new int[ROWS][COLS];

        for (int r = 0; r < ROWS; r++) {
            for (int c = 0; c < COLS; c++) {
                copy[r][c] = map[r][c];
            }
        }

        return copy;
    }

    private boolean loadCustomMap() {
        File file = new File("data/custom_map.txt");

        if (!file.exists()) {
            return false;
        }

        try {
            BufferedReader reader = new BufferedReader(new FileReader(file));

            for (int r = 0; r < ROWS; r++) {
                String line = reader.readLine();
                if (line == null) {
                    reader.close();
                    return false;
                }

                String[] parts = line.split(" ");
                if (parts.length < COLS) {
                    reader.close();
                    return false;
                }

                for (int c = 0; c < COLS; c++) {
                    map[r][c] = Integer.parseInt(parts[c]);
                }
            }

            reader.close();
            map[12][6] = Tile.BASE;
            return true;
        }
        catch (Exception e) {
            return false;
        }
    }

    public static void saveCustomMap(int[][] customMap) throws Exception {
        File dataFolder = new File("data");
        if (!dataFolder.exists()) {
            dataFolder.mkdir();
        }

        PrintWriter writer = new PrintWriter(new FileWriter("data/custom_map.txt"));

        for (int r = 0; r < ROWS; r++) {
            for (int c = 0; c < COLS; c++) {
                writer.print(customMap[r][c]);
                if (c < COLS - 1) {
                    writer.print(" ");
                }
            }
            writer.println();
        }

        writer.close();
    }

    public void drawBushes(Graphics g) {
        for (int r = 0; r < ROWS; r++) {
            for (int c = 0; c < COLS; c++) {
                if (map[r][c] == Tile.BUSH) {
                    int x = c * TILE_SIZE;
                    int y = r * TILE_SIZE;
                    g.setColor(new Color(30, 140, 45));
                    g.fillOval(x + 2, y + 2, 15, 15);
                    g.fillOval(x + 12, y + 4, 16, 16);
                    g.fillOval(x + 5, y + 14, 20, 14);
                }
            }
        }
    }

    public void draw(Graphics g) {
        for (int r = 0; r < ROWS; r++) {
            for (int c = 0; c < COLS; c++) {
                int tile = map[r][c];
                int x = c * TILE_SIZE;
                int y = r * TILE_SIZE;

                if (tile == Tile.EMPTY) {
                    g.setColor(Color.BLACK);
                    g.fillRect(x, y, TILE_SIZE, TILE_SIZE);
                }
                else if (tile == Tile.BRICK) {
                    g.setColor(new Color(170, 85, 30));
                    g.fillRect(x, y, TILE_SIZE, TILE_SIZE);
                    g.setColor(Color.BLACK);
                    g.drawLine(x, y + 10, x + TILE_SIZE, y + 10);
                    g.drawLine(x, y + 21, x + TILE_SIZE, y + 21);
                    g.drawLine(x + 16, y, x + 16, y + TILE_SIZE);
                }
                else if (tile == Tile.STEEL) {
                    g.setColor(Color.LIGHT_GRAY);
                    g.fillRect(x, y, TILE_SIZE, TILE_SIZE);
                    g.setColor(Color.DARK_GRAY);
                    g.drawRect(x + 3, y + 3, TILE_SIZE - 6, TILE_SIZE - 6);
                }
                else if (tile == Tile.BUSH) {
                    g.setColor(Color.BLACK);
                    g.fillRect(x, y, TILE_SIZE, TILE_SIZE);
                    g.setColor(new Color(30, 140, 45));
                    g.fillOval(x + 2, y + 2, 15, 15);
                    g.fillOval(x + 12, y + 4, 16, 16);
                    g.fillOval(x + 5, y + 14, 20, 14);
                }
                else if (tile == Tile.WATER) {
                    g.setColor(new Color(20, 80, 160));
                    g.fillRect(x, y, TILE_SIZE, TILE_SIZE);
                    g.setColor(Color.WHITE);
                    g.drawLine(x + 5, y + 10, x + 20, y + 10);
                    g.drawLine(x + 12, y + 22, x + 28, y + 22);
                }
                else if (tile == Tile.BASE) {
                    g.setColor(Color.BLACK);
                    g.fillRect(x, y, TILE_SIZE, TILE_SIZE);
                    g.setColor(Color.YELLOW);
                    g.fillOval(x + 6, y + 6, 20, 20);
                    g.setColor(Color.BLACK);
                    g.drawString("E", x + 12, y + 22);
                }
            }
        }
    }
}
