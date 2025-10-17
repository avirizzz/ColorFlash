import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.util.Random;

public class ColorFlash extends JFrame {
    private JPanel colorDisplayPanel;
    private JButton redButton, greenButton, blueButton, yellowButton;
    private JButton startButton;
    private JLabel scoreLabel, highScoreLabel, reactionLabel, roundLabel, statusLabel;
    
    private int score = 0;
    private int highScore = 0;
    private int round = 0;
    private long startTime;
    private Color currentColor;
    private boolean gameActive = false;
    private boolean waitingForColor = false;
    private int baseDelay = 2000;
    private Random random;
    private javax.swing.Timer delayTimer;
    private javax.swing.Timer nextRoundTimer;
    
    private static final String HIGH_SCORE_FILE = "colorflash_highscore.txt";
    
    // Game colors
    private final Color GAME_RED = new Color(255, 50, 50);
    private final Color GAME_GREEN = new Color(50, 255, 50);
    private final Color GAME_BLUE = new Color(50, 150, 255);
    private final Color GAME_YELLOW = new Color(255, 255, 50);
    private final Color NEUTRAL_COLOR = new Color(40, 40, 50);
    private final Color DARK_BG = new Color(20, 20, 28);
    private final Color PANEL_BG = new Color(30, 30, 40);
    
    private final Color[] GAME_COLORS = {GAME_RED, GAME_GREEN, GAME_BLUE, GAME_YELLOW};
    
    public ColorFlash() {
        random = new Random();
        
        setTitle("ColorFlash - Speed Matching Game");
        setSize(700, 800);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        getContentPane().setBackground(DARK_BG);
        
        loadHighScore();
        initComponents();
        updateScoreDisplay();
    }
    
    private void initComponents() {
        JPanel mainPanel = new JPanel(new BorderLayout(20, 20));
        mainPanel.setBackground(DARK_BG);
        mainPanel.setBorder(new EmptyBorder(30, 30, 30, 30));
        
        // Top Panel - Title and Scores
        JPanel topPanel = new JPanel();
        topPanel.setLayout(new BoxLayout(topPanel, BoxLayout.Y_AXIS));
        topPanel.setBackground(DARK_BG);
        
        JLabel titleLabel = new JLabel("COLOR FLASH");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 48));
        titleLabel.setForeground(new Color(100, 200, 255));
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        JPanel scorePanel = new JPanel(new GridLayout(1, 2, 30, 0));
        scorePanel.setBackground(DARK_BG);
        scorePanel.setMaximumSize(new Dimension(500, 80));
        
        // Score box
        JPanel scoreBox = new JPanel();
        scoreBox.setLayout(new BoxLayout(scoreBox, BoxLayout.Y_AXIS));
        scoreBox.setBackground(PANEL_BG);
        scoreBox.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(new Color(80, 80, 100), 2),
            new EmptyBorder(10, 15, 10, 15)
        ));
        
        JLabel scoreTitleLabel = new JLabel("SCORE");
        scoreTitleLabel.setFont(new Font("Arial", Font.BOLD, 12));
        scoreTitleLabel.setForeground(Color.LIGHT_GRAY);
        scoreTitleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        scoreLabel = new JLabel("0");
        scoreLabel.setFont(new Font("Arial", Font.BOLD, 32));
        scoreLabel.setForeground(new Color(100, 255, 100));
        scoreLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        scoreBox.add(scoreTitleLabel);
        scoreBox.add(Box.createRigidArea(new Dimension(0, 5)));
        scoreBox.add(scoreLabel);
        
        // High score box
        JPanel highScoreBox = new JPanel();
        highScoreBox.setLayout(new BoxLayout(highScoreBox, BoxLayout.Y_AXIS));
        highScoreBox.setBackground(PANEL_BG);
        highScoreBox.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(new Color(80, 80, 100), 2),
            new EmptyBorder(10, 15, 10, 15)
        ));
        
        JLabel highScoreTitleLabel = new JLabel("HIGH SCORE");
        highScoreTitleLabel.setFont(new Font("Arial", Font.BOLD, 12));
        highScoreTitleLabel.setForeground(Color.LIGHT_GRAY);
        highScoreTitleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        highScoreLabel = new JLabel("0");
        highScoreLabel.setFont(new Font("Arial", Font.BOLD, 32));
        highScoreLabel.setForeground(new Color(100, 255, 100));
        highScoreLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        highScoreBox.add(highScoreTitleLabel);
        highScoreBox.add(Box.createRigidArea(new Dimension(0, 5)));
        highScoreBox.add(highScoreLabel);
        
        scorePanel.add(scoreBox);
        scorePanel.add(highScoreBox);
        
        topPanel.add(titleLabel);
        topPanel.add(Box.createRigidArea(new Dimension(0, 20)));
        topPanel.add(scorePanel);
        
        // Center Panel - Game Area
        JPanel centerPanel = new JPanel(new BorderLayout(15, 15));
        centerPanel.setBackground(DARK_BG);
        
        // Status and Round Info
        JPanel infoPanel = new JPanel(new GridLayout(3, 1, 0, 10));
        infoPanel.setBackground(DARK_BG);
        
        roundLabel = new JLabel("Round: 0", SwingConstants.CENTER);
        roundLabel.setFont(new Font("Arial", Font.BOLD, 20));
        roundLabel.setForeground(Color.WHITE);
        
        statusLabel = new JLabel("Press START to begin!", SwingConstants.CENTER);
        statusLabel.setFont(new Font("Arial", Font.BOLD, 18));
        statusLabel.setForeground(new Color(100, 200, 255));
        
        reactionLabel = new JLabel("Reaction: --- ms", SwingConstants.CENTER);
        reactionLabel.setFont(new Font("Arial", Font.PLAIN, 16));
        reactionLabel.setForeground(Color.LIGHT_GRAY);
        
        infoPanel.add(roundLabel);
        infoPanel.add(statusLabel);
        infoPanel.add(reactionLabel);
        
        // Color Display Panel
        colorDisplayPanel = new JPanel();
        colorDisplayPanel.setBackground(NEUTRAL_COLOR);
        colorDisplayPanel.setPreferredSize(new Dimension(400, 300));
        colorDisplayPanel.setBorder(new LineBorder(new Color(80, 80, 100), 5));
        
        JPanel glowWrapper = new JPanel(new GridBagLayout());
        glowWrapper.setBackground(DARK_BG);
        glowWrapper.add(colorDisplayPanel);
        
        centerPanel.add(infoPanel, BorderLayout.NORTH);
        centerPanel.add(glowWrapper, BorderLayout.CENTER);
        
        // Start Button
        startButton = new JButton("START GAME");
        startButton.setFont(new Font("Arial", Font.BOLD, 24));
        startButton.setPreferredSize(new Dimension(200, 60));
        startButton.setBackground(new Color(50, 150, 50));
        startButton.setForeground(Color.WHITE);
        startButton.setFocusPainted(false);
        startButton.setBorder(new LineBorder(new Color(100, 255, 100), 3));
        startButton.addActionListener(e -> startGame());
        
        JPanel startPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        startPanel.setBackground(DARK_BG);
        startPanel.add(startButton);
        
        centerPanel.add(startPanel, BorderLayout.SOUTH);
        
        // Bottom Panel - Color Buttons
        JPanel buttonPanel = new JPanel(new GridLayout(2, 2, 20, 20));
        buttonPanel.setBackground(DARK_BG);
        buttonPanel.setBorder(new EmptyBorder(20, 50, 20, 50));
        
        redButton = createColorButton("RED", GAME_RED);
        greenButton = createColorButton("GREEN", GAME_GREEN);
        blueButton = createColorButton("BLUE", GAME_BLUE);
        yellowButton = createColorButton("YELLOW", GAME_YELLOW);
        
        redButton.addActionListener(e -> checkAnswer(GAME_RED, "RED"));
        greenButton.addActionListener(e -> checkAnswer(GAME_GREEN, "GREEN"));
        blueButton.addActionListener(e -> checkAnswer(GAME_BLUE, "BLUE"));
        yellowButton.addActionListener(e -> checkAnswer(GAME_YELLOW, "YELLOW"));
        
        buttonPanel.add(redButton);
        buttonPanel.add(greenButton);
        buttonPanel.add(blueButton);
        buttonPanel.add(yellowButton);
        
        setColorButtonsEnabled(false);
        
        // Add all panels
        mainPanel.add(topPanel, BorderLayout.NORTH);
        mainPanel.add(centerPanel, BorderLayout.CENTER);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);
        
        add(mainPanel);
    }
    
    private JButton createColorButton(String text, Color color) {
        JButton button = new JButton(text);
        button.setFont(new Font("Arial", Font.BOLD, 24));
        button.setPreferredSize(new Dimension(150, 100));
        button.setBackground(color);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorder(new LineBorder(color.brighter(), 4));
        
        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                if (button.isEnabled()) {
                    button.setBackground(color.brighter());
                }
            }
            
            @Override
            public void mouseExited(MouseEvent e) {
                if (button.isEnabled()) {
                    button.setBackground(color);
                }
            }
        });
        
        return button;
    }
    
    private void setColorButtonsEnabled(boolean enabled) {
        redButton.setEnabled(enabled);
        greenButton.setEnabled(enabled);
        blueButton.setEnabled(enabled);
        yellowButton.setEnabled(enabled);
        
        if (!enabled) {
            redButton.setBackground(GAME_RED.darker().darker());
            greenButton.setBackground(GAME_GREEN.darker().darker());
            blueButton.setBackground(GAME_BLUE.darker().darker());
            yellowButton.setBackground(GAME_YELLOW.darker().darker());
        } else {
            redButton.setBackground(GAME_RED);
            greenButton.setBackground(GAME_GREEN);
            blueButton.setBackground(GAME_BLUE);
            yellowButton.setBackground(GAME_YELLOW);
        }
    }
    
    private void startGame() {
        if (gameActive) return;
        
        score = 0;
        round = 0;
        baseDelay = 2000;
        updateScoreDisplay();
        
        startButton.setEnabled(false);
        startButton.setText("PLAYING...");
        startButton.setBackground(new Color(100, 100, 100));
        
        statusLabel.setText("Get Ready!");
        statusLabel.setForeground(new Color(255, 200, 50));
        reactionLabel.setText("Reaction: --- ms");
        
        gameActive = true;
        nextRound();
    }
    
    private void nextRound() {
        if (!gameActive) return;
        
        round++;
        roundLabel.setText("Round: " + round);
        waitingForColor = true;
        
        colorDisplayPanel.setBackground(NEUTRAL_COLOR);
        setColorButtonsEnabled(false);
        
        statusLabel.setText("Watch the box...");
        statusLabel.setForeground(new Color(150, 150, 200));
        
        int delay = Math.max(500, baseDelay - (round * 100));
        
        if (delayTimer != null && delayTimer.isRunning()) {
            delayTimer.stop();
        }
        
        delayTimer = new javax.swing.Timer(delay, e -> {
            showColor();
            ((javax.swing.Timer)e.getSource()).stop();
        });
        delayTimer.setRepeats(false);
        delayTimer.start();
    }
    
    private void showColor() {
        if (!gameActive) return;
        
        waitingForColor = false;
        
        int colorIndex = random.nextInt(GAME_COLORS.length);
        currentColor = GAME_COLORS[colorIndex];
        
        colorDisplayPanel.setBackground(currentColor);
        colorDisplayPanel.setBorder(new LineBorder(currentColor.brighter(), 8));
        
        startTime = System.currentTimeMillis();
        setColorButtonsEnabled(true);
        
        statusLabel.setText("CLICK THE MATCHING COLOR!");
        statusLabel.setForeground(Color.WHITE);
        
        javax.swing.Timer borderTimer = new javax.swing.Timer(200, e -> {
            colorDisplayPanel.setBorder(new LineBorder(new Color(80, 80, 100), 5));
            ((javax.swing.Timer)e.getSource()).stop();
        });
        borderTimer.setRepeats(false);
        borderTimer.start();
    }
    
    private void checkAnswer(Color selectedColor, String colorName) {
        if (!gameActive || waitingForColor) return;
        
        long reactionTime = System.currentTimeMillis() - startTime;
        
        if (delayTimer != null && delayTimer.isRunning()) {
            delayTimer.stop();
        }
        
        setColorButtonsEnabled(false);
        
        if (selectedColor.equals(currentColor)) {
            int points = calculatePoints(reactionTime);
            score += points;
            
            reactionLabel.setText(String.format("Reaction: %d ms (+%d points)", reactionTime, points));
            reactionLabel.setForeground(new Color(100, 255, 100));
            
            statusLabel.setText("CORRECT! +" + points + " points");
            statusLabel.setForeground(new Color(100, 255, 100));
            
            if (score > highScore) {
                highScore = score;
                saveHighScore();
            }
            
            updateScoreDisplay();
            flashScreen(new Color(50, 255, 50, 50));
            
            if (nextRoundTimer != null && nextRoundTimer.isRunning()) {
                nextRoundTimer.stop();
            }
            
            nextRoundTimer = new javax.swing.Timer(1500, e -> {
                nextRound();
                ((javax.swing.Timer)e.getSource()).stop();
            });
            nextRoundTimer.setRepeats(false);
            nextRoundTimer.start();
            
        } else {
            gameActive = false;
            
            reactionLabel.setText(String.format("Reaction: %d ms", reactionTime));
            reactionLabel.setForeground(new Color(255, 100, 100));
            
            statusLabel.setText("WRONG! Game Over!");
            statusLabel.setForeground(new Color(255, 100, 100));
            
            colorDisplayPanel.setBackground(NEUTRAL_COLOR);
            flashScreen(new Color(255, 50, 50, 50));
            
            startButton.setEnabled(true);
            startButton.setText("PLAY AGAIN");
            startButton.setBackground(new Color(50, 150, 50));
            
            javax.swing.Timer dialogTimer = new javax.swing.Timer(1000, e -> {
                showGameOverDialog();
                ((javax.swing.Timer)e.getSource()).stop();
            });
            dialogTimer.setRepeats(false);
            dialogTimer.start();
        }
    }
    
    private int calculatePoints(long reactionTime) {
        if (reactionTime < 300) return 100;
        else if (reactionTime < 500) return 75;
        else if (reactionTime < 800) return 50;
        else if (reactionTime < 1200) return 30;
        else return 20;
    }
    
    private void flashScreen(Color flashColor) {
        Color originalBg = getContentPane().getBackground();
        getContentPane().setBackground(flashColor);
        
        javax.swing.Timer flashTimer = new javax.swing.Timer(150, e -> {
            getContentPane().setBackground(originalBg);
            ((javax.swing.Timer)e.getSource()).stop();
        });
        flashTimer.setRepeats(false);
        flashTimer.start();
    }
    
    private void showGameOverDialog() {
        String message = String.format(
            "Game Over!\n\nFinal Score: %d\nRounds Completed: %d\nHigh Score: %d\n\nPlay again?",
            score, round - 1, highScore
        );
        
        int result = JOptionPane.showConfirmDialog(this,
            message,
            "Game Over",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.INFORMATION_MESSAGE);
        
        if (result == JOptionPane.YES_OPTION) {
            startGame();
        }
    }
    
    private void updateScoreDisplay() {
        scoreLabel.setText(String.valueOf(score));
        highScoreLabel.setText(String.valueOf(highScore));
    }
    
    private void saveHighScore() {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(HIGH_SCORE_FILE))) {
            writer.write(String.valueOf(highScore));
        } catch (IOException e) {
            System.err.println("Error saving high score: " + e.getMessage());
        }
    }
    
    private void loadHighScore() {
        File file = new File(HIGH_SCORE_FILE);
        if (!file.exists()) return;
        
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line = reader.readLine();
            if (line != null) {
                highScore = Integer.parseInt(line.trim());
            }
        } catch (IOException | NumberFormatException e) {
            highScore = 0;
        }
    }
    
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                    if ("Nimbus".equals(info.getName())) {
                        UIManager.setLookAndFeel(info.getClassName());
                        break;
                    }
                }
            } catch (Exception e) {
                // Use default look and feel
            }
            
            ColorFlash game = new ColorFlash();
            game.setVisible(true);
        });
    }
}