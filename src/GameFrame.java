import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;

public class GameFrame extends JFrame {
    private GamePanel gamePanel;
    private boolean useCustomMap;

    public GameFrame() {
        super("CSE212 project");
        useCustomMap = false;

        setJMenuBar(createMenuBar());
        showStartScreen();

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setVisible(true);
    }

    private void showStartScreen() {
        if (gamePanel!= null) {
            gamePanel.stopGameThread();
            gamePanel= null;
        }

        JPanel startPanel = new JPanel(new BorderLayout(10, 10));

        JLabel titleLabel = new JLabel("BATTLE CITY", SwingConstants.CENTER);
        titleLabel.setFont(new Font("SERİF", Font.BOLD, 36));

        JLabel subtitleLabel = new JLabel("CSE212 Term Project", SwingConstants.CENTER);
        subtitleLabel.setFont(new Font("SERİF", Font.PLAIN, 18));

        JPanel topPanel = new JPanel(new GridLayout(2, 1));
        topPanel.add(titleLabel);
        topPanel.add(subtitleLabel);

        JPanel buttonPanel = new JPanel(new GridLayout(7, 1, 8, 8));

        JButton newGameButton = new JButton("New Game");
        JButton mapEditorButton = new JButton("Map Editor");
        JButton optionsButton = new JButton("Option");
        JButton highScoresButton = new JButton("High Score");
        JButton helpButton = new JButton("Help");
        JButton aboutButton = new JButton("About");
        JButton exitButton = new JButton("QUİT");

        newGameButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent event) {
                startGame();
            }
        });

        mapEditorButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent event) {
                new MapEditorFrame();
            }
        });

        optionsButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent event) {
                showOptions();
            }
        });

        highScoresButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent event) {
                showHighScores();
            }
        });

        helpButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent event) {
                showHelp();
            }
        });

        aboutButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent event) {
                showAbout();
            }
        });

        exitButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent event) {
                System.exit(0);
            }
        });

        buttonPanel.add(newGameButton);
        buttonPanel.add(mapEditorButton);
        buttonPanel.add(optionsButton);
        buttonPanel.add(highScoresButton);
        buttonPanel.add(helpButton);
        buttonPanel.add(aboutButton);
        buttonPanel.add(exitButton);

        JPanel centerPanel = new JPanel(new BorderLayout());
        centerPanel.add(buttonPanel, BorderLayout.CENTER);

        startPanel.add(topPanel, BorderLayout.NORTH);
        startPanel.add(centerPanel, BorderLayout.CENTER);

        setContentPane(startPanel);
        setSize(500, 520);
        setLocationRelativeTo(null);
        revalidate();
        repaint();
    }

    private void startGame() {
        gamePanel = new GamePanel();
        gamePanel.setUseCustomMap(useCustomMap);
        gamePanel.newGame();

        JPanel gameContainer = new JPanel(new BorderLayout());
        gameContainer.add(gamePanel, BorderLayout.CENTER);
        gameContainer.add(createBottomPanel(), BorderLayout.SOUTH);

        setContentPane(gameContainer);
        setLocationRelativeTo(null);
        revalidate();
        repaint();
        
        //ai kullandım bu kısımda bilmiyordum
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                gamePanel.requestFocusInWindow();
            }
        });
    }

    private JPanel createBottomPanel() {
        JPanel panel = new JPanel();
        JButton pauseButton = new JButton("Pause/resume");
        JButton menuButton = new JButton("Main menu");

        pauseButton.setFocusable(false);
        menuButton.setFocusable(false);

        pauseButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent event) {
                if (gamePanel != null) {
                    gamePanel.togglePause();
                }
            }
        });

        menuButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent event) {
                showStartScreen();
            }
        });

        panel.add(pauseButton);
        panel.add(menuButton);
        return panel;
    }

    private JMenuBar createMenuBar() {
        JMenuBar menuBar = new JMenuBar();

        JMenu gameMenu = new JMenu("Game");
        JMenu toolsMenu = new JMenu("Tools");
        JMenu helpMenu = new JMenu("Help");

        JMenuItem newGameItem = new JMenuItem("New Game");
        JMenuItem mapEditorItem = new JMenuItem("Map Editor");
        JMenuItem optionsItem = new JMenuItem("Option");
        JMenuItem highScoresItem = new JMenuItem("High Score");
        JMenuItem helpItem = new JMenuItem("Help");
        JMenuItem aboutItem = new JMenuItem("About");
        JMenuItem exitItem = new JMenuItem("Exit");

        newGameItem.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent event) {
                startGame();
            }
        });

        mapEditorItem.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent event) {
                new MapEditorFrame();
            }
        });

        optionsItem.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent event) {
                showOptions();
            }
        });

        highScoresItem.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent event) {
                showHighScores();
            }
        });

        helpItem.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent event) {
                showHelp();
            }
        });

        aboutItem.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent event) {
                showAbout();
            }
        });

        exitItem.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent event) {
                System.exit(0);
            }
        });

        gameMenu.add(newGameItem);
        gameMenu.add(highScoresItem);
        gameMenu.add(exitItem);

        toolsMenu.add(mapEditorItem);
        toolsMenu.add(optionsItem);

        helpMenu.add(helpItem);
        helpMenu.add(aboutItem);

        menuBar.add(gameMenu);
        menuBar.add(toolsMenu);
        menuBar.add(helpMenu);

        return menuBar;
    }

    private void showHighScores() {
        JTextArea area = new JTextArea(ScoreManager.getTopTenText());
        area.setEditable(false);
        JOptionPane.showMessageDialog(this, area, "High Score", JOptionPane.INFORMATION_MESSAGE);

        if (gamePanel != null) {
            gamePanel.requestFocusInWindow();
        }
    }

    private void showOptions() {
        String message;

        if (useCustomMap) {
            message = "Custom map is currently on.\n do you want to turn it off?";
        }
        else {
            message = "Custom map is currently off.\n do you want to turn it on for Level 1?";
        }

        int answer = JOptionPane.showConfirmDialog(this,message,"Options",JOptionPane.YES_NO_OPTION);

        if (answer == JOptionPane.YES_OPTION) {
            useCustomMap=!useCustomMap;
            if (gamePanel!=null) {
                gamePanel.setUseCustomMap(useCustomMap);
            }
        }

        if (gamePanel!=null) {
            gamePanel.requestFocusInWindow();
        }
    }

    private void showHelp() {
        String text = "How to Play\n\n" +
                "W:Move Up\n" +
                "S:Move Down\n" +
                "A:Move Left\n" +
                "D:Move Right\n" +
                "SPACE:Fire\n" +
                "P:Pause/resume\n\n" +
                "Goal:Destroy 20 enemy tanks in each level and protect your base.\n" +
                "Brick walls can be destroyed by bullets.\n" +
                "Steel walls can be destroyed only after collecting 3 stars.\n" +
                "Bushes hide tanks. Water blocks tanks move.\n\n" +
                "Power-ups:\n" +
                "1UP:extra life\n" +
                "Star:stronger player tank\n" +
                "Bomb:destroys visible enemies\n" +
                "Clock:freezes enemies\n" +
                "Shovel:protects the base with steel walls\n" +
                "Shield:makes player invulnerable for a short time";

        JTextArea area = new JTextArea(text);
        area.setEditable(false);
        JOptionPane.showMessageDialog(this,area,"Help",JOptionPane.PLAIN_MESSAGE);

        if (gamePanel!=null) {
            gamePanel.requestFocusInWindow();
        }
    }

    private void showAbout() {
        String text = "Battle City / Tank 1990 Project\n\n" +
                "Name:Erdal\n" +
                "Surname:OZBEY\n" +
                "School Number:20230702060\n" +
                "Course:CSE212";
        JOptionPane.showMessageDialog(this,text,"About", JOptionPane.PLAIN_MESSAGE);

        if (gamePanel !=null) {
            gamePanel.requestFocusInWindow();//klavye tekrar oyunu kontrol etsin 
        }
    }
}
