import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;

public class MapEditorFrame extends JFrame {

    private int[][] editorMap;
    private int selectedTile;
    private EditorPanel editorPanel;

    public MapEditorFrame() {
        super("Map Editor");

        selectedTile = Tile.BRICK;
        editorMap = new int[WallMap.ROWS][WallMap.COLS];
        createDefaultEditorMap();

        editorPanel = new EditorPanel();
        JPanel buttonPanel = new JPanel();

        JButton emptyButton = new JButton("Empty");
        JButton brickButton = new JButton("Brick");
        JButton steelButton = new JButton("Steel");
        JButton bushButton = new JButton("Bush");
        JButton waterButton = new JButton("Water");
        JButton saveButton = new JButton("Save Map");
        JButton closeButton = new JButton("Close");

        buttonPanel.add(emptyButton);
        buttonPanel.add(brickButton);
        buttonPanel.add(steelButton);
        buttonPanel.add(bushButton);
        buttonPanel.add(waterButton);
        buttonPanel.add(saveButton);
        buttonPanel.add(closeButton);

        emptyButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent event) {
                selectedTile = Tile.EMPTY;
            }
        });
        brickButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent event) {
                selectedTile = Tile.BRICK;
            }
        });
        steelButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent event) {
                selectedTile = Tile.STEEL;
            }
        });
        bushButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent event) {
                selectedTile = Tile.BUSH;
            }
        });
        waterButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent event) {
                selectedTile = Tile.WATER;
            }
        });
        saveButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent event) {
                saveMap();
            }
        });
        closeButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent event) {
                dispose();
            }
        });
        setLayout(new BorderLayout());
        add(editorPanel, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);

        setSize(1000, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setVisible(true);
    }

    
    private void createDefaultEditorMap() {
        for (int row = 0; row < WallMap.ROWS; row++) {
            for (int col = 0; col < WallMap.COLS; col++) {
                editorMap[row][col] = Tile.EMPTY;
            }
        }
        editorMap[12][6] = Tile.BASE;
        editorMap[11][5] = Tile.BRICK;
        editorMap[11][6] = Tile.BRICK;
        editorMap[11][7] = Tile.BRICK;
        editorMap[12][5] = Tile.BRICK;
        editorMap[12][7] = Tile.BRICK;
    }
    private void saveMap() {
        try {
            editorMap[12][6] = Tile.BASE;
            WallMap.saveCustomMap(editorMap);
            JOptionPane.showMessageDialog(this, "Map saved.");
        }
        catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Map could not be saved.");
        }
    }

    private class EditorPanel extends JPanel implements MouseListener {
        public EditorPanel() {
            addMouseListener(this);
        }
        public void paintComponent(Graphics g) {
            super.paintComponent(g);
            for (int row = 0; row < WallMap.ROWS; row++) {
                for (int col = 0; col < WallMap.COLS; col++) {
                    int x = col * WallMap.TILE_SIZE;
                    int y = row * WallMap.TILE_SIZE;
                    
                    drawTile(g, editorMap[row][col], x, y);
                    g.setColor(Color.DARK_GRAY);
                    g.drawRect(x, y, WallMap.TILE_SIZE, WallMap.TILE_SIZE);
                }
            }
        }

        private void drawTile(Graphics g, int tile, int x, int y) {
            if (tile == Tile.EMPTY) {
                g.setColor(Color.BLACK);
            }
            else if (tile == Tile.BRICK) {
                g.setColor(Color.ORANGE);
            }
            else if (tile == Tile.STEEL) {
                g.setColor(Color.LIGHT_GRAY);
            }
            else if (tile == Tile.BUSH) {
                g.setColor(Color.GREEN);
            }
            else if (tile == Tile.WATER) {
                g.setColor(Color.BLUE);
            }
            else if (tile == Tile.BASE) {
                g.setColor(Color.YELLOW);
            }
            g.fillRect(x, y, WallMap.TILE_SIZE, WallMap.TILE_SIZE);
        }

        public void mouseClicked(MouseEvent event) {
            int col = event.getX() / WallMap.TILE_SIZE;
            int row = event.getY() / WallMap.TILE_SIZE;

            if (row >= 0 && row < WallMap.ROWS &&
                col >= 0 && col < WallMap.COLS) {
                if (row == 12 && col == 6) {
                    editorMap[row][col] = Tile.BASE;
                }
                else {
                    editorMap[row][col] = selectedTile;
                }
                repaint();
            }
        }

        public void mousePressed(MouseEvent event) {
        }

        public void mouseReleased(MouseEvent event) {
        }

        public void mouseEntered(MouseEvent event) {
        }

        public void mouseExited(MouseEvent event) {
        }
    }
}