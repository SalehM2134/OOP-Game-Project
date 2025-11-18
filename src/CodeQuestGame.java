import game.core.*;
import game.execution.*;
import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.*;
import java.util.List;

/**
 * 🎮 Code Quest - Programming Adventure Game
 * Integrates dynamic code execution with visual gameplay
 */
public class CodeQuestGame extends JPanel implements KeyListener {

    // ========== PLAYER ==========
    private int x = 250;
    private int y = 360;

    // ========== IMAGES ==========
    private BufferedImage backgroundImage;
    private BufferedImage playerImage;
    private int playerWidth = 15;
    private int playerHeight = 15;

    // ========== NPCs ==========
    private List<BufferedImage> npcImages = new ArrayList<>();
    private List<Point> npcPositions = new ArrayList<>();
    private int npcWidth = 20;
    private int npcHeight = 20;
    private int[][] npcCoords = {
            {400, 600, 0}, // NPC1 - Red - Mission 1
            {100, 700, 0}, // NPC2 - Green - Mission 2
            {350, 200, 0}, // NPC3 - Yellow - Mission 3
            {100, 200, 0}  // NPC4 - Blue - Mission 4
    };
    private List<Integer> npcZ = new ArrayList<>();

    // ========== MISSION SYSTEM ==========
    private MissionManager missionManager;
    private MissionValidator validator;
    private boolean[] npcCompleted = new boolean[4];

    // ========== UI COMPONENTS ==========
    private boolean showTextbox = false;
    private String textboxText = "";
    private JFrame frameRef;
    private JPanel inputPanel;
    private JTextArea inputArea;
    private JButton submitButton;
    private JLabel statusLabel;
    private boolean inputVisible = false;
    private int currentNpcIndex = -1;

    // ========== GAME STATE ==========
    private boolean gameWon = false;

    // ========== CONSTRUCTOR ==========
    public CodeQuestGame() {
        this(null, null);
    }

    public CodeQuestGame(String backgroundPath, String playerPath) {
        System.out.println("╔════════════════════════════════════════╗");
        System.out.println("║  🎮 CODE QUEST - Starting Game...    ║");
        System.out.println("╚════════════════════════════════════════╝\n");

        // Initialize mission system
        missionManager = new MissionManager();
        validator = new MissionValidator();

        System.out.println("✓ Mission system initialized");
        System.out.println("✓ Total missions: " + missionManager.getTotalMissions());

        loadImages(backgroundPath, playerPath);
        setupUI();

        System.out.println("\n🎮 Game ready! Use arrow keys to move.\n");
    }

    // ========== SETUP UI ==========
    private void setupUI() {
        JFrame frame = new JFrame("🎮 Code Quest - Programming Adventure");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLayout(new BorderLayout());

        // Game panel
        this.setPreferredSize(new Dimension(512, 768));
        this.setBackground(Color.BLACK);
        frame.add(this, BorderLayout.CENTER);

        // Status bar (top)
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(new Color(40, 40, 40));
        topPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        statusLabel = new JLabel("🎯 Move to NPC1 (red) to start Mission 1!");
        statusLabel.setForeground(Color.WHITE);
        statusLabel.setFont(new Font("Arial", Font.BOLD, 14));
        topPanel.add(statusLabel, BorderLayout.CENTER);

        frame.add(topPanel, BorderLayout.NORTH);

        // Code input panel (bottom)
        createInputPanel();
        frame.add(inputPanel, BorderLayout.SOUTH);

        frameRef = frame;
        frame.addKeyListener(this);
        frame.pack();
        frame.setResizable(false);
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);

        System.out.println("✓ Game window created");
    }

    // ========== CREATE INPUT PANEL ==========
    private void createInputPanel() {
        inputPanel = new JPanel(new BorderLayout());
        inputPanel.setBackground(new Color(30, 30, 30));
        inputPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JLabel titleLabel = new JLabel("💻 Write Your Code Here:");
        titleLabel.setForeground(Color.CYAN);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 16));
        titleLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 5, 0));
        inputPanel.add(titleLabel, BorderLayout.NORTH);

        inputArea = new JTextArea(12, 72);
        inputArea.setFont(new Font("Consolas", Font.PLAIN, 14));
        inputArea.setTabSize(4);
        inputArea.setLineWrap(true);
        inputArea.setWrapStyleWord(true);
        inputArea.setBackground(new Color(45, 45, 45));
        inputArea.setForeground(new Color(200, 255, 200));
        inputArea.setCaretColor(Color.WHITE);
        inputArea.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Color.CYAN, 2),
                BorderFactory.createEmptyBorder(5, 5, 5, 5)
        ));

        JScrollPane scroll = new JScrollPane(inputArea);
        scroll.setPreferredSize(new Dimension(500, 240));
        inputPanel.add(scroll, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.setBackground(new Color(30, 30, 30));

        submitButton = new JButton("🚀 Submit Code");
        submitButton.setFont(new Font("Arial", Font.BOLD, 14));
        submitButton.setBackground(new Color(0, 150, 255));
        submitButton.setForeground(Color.WHITE);
        submitButton.setFocusPainted(false);
        submitButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        submitButton.addActionListener(e -> submitCode());

        buttonPanel.add(submitButton);
        inputPanel.add(buttonPanel, BorderLayout.SOUTH);

        inputPanel.setVisible(false);
    }

    // ========== LOAD IMAGES ==========
    private void loadImages(String backgroundPath, String playerPath) {
        System.out.println("\n📁 Loading assets...");

        // Load background
        if (backgroundPath != null) {
            try {
                backgroundImage = ImageIO.read(new File(backgroundPath));
            } catch (IOException e) {
                backgroundImage = null;
            }
        }

        if (backgroundImage == null) {
            String[] bgCandidates = {"assets/background.jpg", "assets/background.png",
                    "levels/assets/background.jpg", "levels/assets/background.png"};
            for (String p : bgCandidates) {
                try {
                    File f = new File(p);
                    if (f.exists()) {
                        backgroundImage = ImageIO.read(f);
                        if (backgroundImage != null) {
                            System.out.println("  ✓ Background: " + f.getPath());
                            break;
                        }
                    }
                } catch (IOException ignored) {
                }
            }
        }

        if (backgroundImage == null) {
            System.out.println("  ⚠ Background not found (using black)");
        }

        // Load player
        if (playerPath != null) {
            try {
                playerImage = ImageIO.read(new File(playerPath));
            } catch (IOException e) {
                playerImage = null;
            }
        }

        if (playerImage == null) {
            String[] playerCandidates = {"assets/player.png", "levels/assets/player.png"};
            for (String p : playerCandidates) {
                try {
                    File f = new File(p);
                    if (f.exists()) {
                        playerImage = ImageIO.read(f);
                        if (playerImage != null) {
                            System.out.println("  ✓ Player: " + f.getPath());
                            break;
                        }
                    }
                } catch (IOException ignored) {
                }
            }
        }

        if (playerImage == null) {
            System.out.println("  ⚠ Player not found (using red square)");
        }

        // Load NPCs
        for (int i = 1; i <= 4; i++) {
            String p = "levels/assets/NPC" + i + ".jpg";
            File f = new File(p);
            if (f.exists()) {
                try {
                    BufferedImage img = ImageIO.read(f);
                    if (img != null) {
                        npcImages.add(img);
                        int[] coords = npcCoords[i - 1];
                        npcPositions.add(new Point(coords[0], coords[1]));
                        npcZ.add(coords.length >= 3 ? coords[2] : 0);
                        System.out.println("  ✓ NPC" + i + " at (" + coords[0] + "," + coords[1] + ")");
                    }
                } catch (IOException ignored) {
                }
            } else {
                System.out.println("  ⚠ NPC" + i + " not found");
            }
        }
    }

    // ========== PAINT COMPONENT ==========
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        // Background
        if (backgroundImage != null) {
            g.drawImage(backgroundImage, 0, 0, getWidth(), getHeight(), this);
        } else {
            g.setColor(Color.BLACK);
            g.fillRect(0, 0, getWidth(), getHeight());
        }

        // Draw NPCs
        drawNPCs(g);

        // Draw player
        if (playerImage != null) {
            g.drawImage(playerImage, x, y, playerWidth, playerHeight, this);
        } else {
            g.setColor(Color.RED);
            g.fillRect(x, y, playerWidth, playerHeight);
        }

        // Textbox
        if (showTextbox) {
            drawTextbox(g);
        }

        // Win screen
        if (gameWon) {
            drawWinScreen(g);
        }
    }

    // ========== DRAW NPCs ==========
    private void drawNPCs(Graphics g) {
        List<Integer> indices = new ArrayList<>();
        for (int i = 0; i < npcImages.size(); i++) indices.add(i);
        indices.sort((a, b) -> {
            int za = a < npcZ.size() ? npcZ.get(a) : 0;
            int zb = b < npcZ.size() ? npcZ.get(b) : 0;
            return Integer.compare(za, zb);
        });

        for (int idx : indices) {
            BufferedImage img = npcImages.get(idx);
            Point pos = npcPositions.get(idx);

            if (npcCompleted[idx]) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.3f));
                g2.drawImage(img, pos.x, pos.y, npcWidth, npcHeight, this);
                g2.dispose();

                g.setColor(Color.GREEN);
                g.setFont(new Font("Arial", Font.BOLD, 20));
                g.drawString("✓", pos.x + npcWidth / 2 - 6, pos.y - 2);
            } else {
                g.drawImage(img, pos.x, pos.y, npcWidth, npcHeight, this);

                if (idx == missionManager.getCurrentMissionIndex()) {
                    g.setColor(Color.YELLOW);
                    Graphics2D g2 = (Graphics2D) g;
                    g2.setStroke(new BasicStroke(2));
                    g2.drawRect(pos.x - 2, pos.y - 2, npcWidth + 4, npcHeight + 4);
                }
            }
        }
    }

    // ========== DRAW TEXTBOX ==========
    private void drawTextbox(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        String[] lines = textboxText != null ? textboxText.split("\\n") : new String[0];
        FontMetrics fm = g2.getFontMetrics();
        int lineHeight = fm.getHeight();
        int padding = 12;
        int boxW = Math.min(getWidth() - 20, 400);
        int boxH = Math.max(60, lineHeight * lines.length + padding * 2);
        int bx = 10;
        int by = getHeight() - boxH - 10;

        g2.setColor(new Color(0, 0, 0, 200));
        g2.fillRoundRect(bx, by, boxW, boxH, 12, 12);

        g2.setColor(Color.CYAN);
        g2.setStroke(new BasicStroke(2));
        g2.drawRoundRect(bx, by, boxW, boxH, 12, 12);

        g2.setColor(Color.WHITE);
        g2.setFont(g2.getFont().deriveFont(Font.BOLD, 13f));
        fm = g2.getFontMetrics();

        for (int i = 0; i < lines.length; i++) {
            int textY = by + padding + (i + 1) * lineHeight - fm.getDescent();
            g2.drawString(lines[i], bx + 10, textY);
        }

        g2.dispose();
    }

    // ========== DRAW WIN SCREEN ==========
    private void drawWinScreen(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();

        g2.setColor(new Color(0, 0, 0, 180));
        g2.fillRect(0, 0, getWidth(), getHeight());

        g2.setColor(Color.YELLOW);
        g2.setFont(new Font("Arial", Font.BOLD, 40));
        FontMetrics fm = g2.getFontMetrics();

        String title = "🎉 CONGRATULATIONS! 🎉";
        int titleX = (getWidth() - fm.stringWidth(title)) / 2;
        g2.drawString(title, titleX, getHeight() / 2 - 40);

        g2.setColor(Color.WHITE);
        g2.setFont(new Font("Arial", Font.PLAIN, 24));
        fm = g2.getFontMetrics();

        String sub1 = "You completed all 4 missions!";
        int sub1X = (getWidth() - fm.stringWidth(sub1)) / 2;
        g2.drawString(sub1, sub1X, getHeight() / 2 + 20);

        String sub2 = "You are a Code Quest Master! 🏆";
        int sub2X = (getWidth() - fm.stringWidth(sub2)) / 2;
        g2.drawString(sub2, sub2X, getHeight() / 2 + 60);

        g2.dispose();
    }

    // ========== KEY PRESSED ==========
    @Override
    public void keyPressed(KeyEvent e) {
        if (gameWon) return;

        int key = e.getKeyCode();

        if (key == KeyEvent.VK_UP || key == KeyEvent.VK_W) y -= 10;
        if (key == KeyEvent.VK_DOWN || key == KeyEvent.VK_S) y += 10;
        if (key == KeyEvent.VK_LEFT || key == KeyEvent.VK_A) x -= 10;
        if (key == KeyEvent.VK_RIGHT || key == KeyEvent.VK_D) x += 10;

        x = Math.max(0, Math.min(x, getWidth() - playerWidth));
        y = Math.max(0, Math.min(y, getHeight() - playerHeight));

        checkCollisions();
        repaint();
    }

    // ========== CHECK COLLISIONS ==========
    private void checkCollisions() {
        Rectangle playerRect = new Rectangle(x, y, playerWidth, playerHeight);

        for (int i = 0; i < npcPositions.size(); i++) {
            if (npcCompleted[i]) continue;
            if (i != missionManager.getCurrentMissionIndex()) continue;

            Point npcPos = npcPositions.get(i);
            Rectangle npcRect = new Rectangle(npcPos.x, npcPos.y, npcWidth, npcHeight);

            if (playerRect.intersects(npcRect)) {
                showMissionDialog(i);
                return;
            }
        }

        if (!inputVisible) {
            showTextbox = false;
        }
    }

    // ========== SHOW MISSION DIALOG ==========
    private void showMissionDialog(int npcIndex) {
        currentNpcIndex = npcIndex;
        Mission mission = missionManager.getCurrentMission();

        if (mission != null) {
            showTextbox = true;
            textboxText = "📜 " + mission.getNpcName() + ":\n\n" + mission.getDescription();

            if (!inputVisible) {
                showInputPanel(mission);
            }
        }
    }

    // ========== SHOW INPUT PANEL ==========
    private void showInputPanel(Mission mission) {
        inputVisible = true;
        inputPanel.setVisible(true);

        String placeholder = String.format("""
                public void %s() {
                    // TODO: Write your code here
                    // 💡 Hint: %s
                
                }
                """, mission.getRequiredMethodName(), mission.getHint());

        inputArea.setText(placeholder);
        inputArea.setCaretPosition(placeholder.indexOf("TODO:"));

        SwingUtilities.invokeLater(() -> inputArea.requestFocusInWindow());
        updateStatusLabel();
    }

    // ========== SUBMIT CODE ==========
    private void submitCode() {
        if (currentNpcIndex < 0) return;

        String playerCode = inputArea.getText().trim();
        Mission mission = missionManager.getCurrentMission();

        if (mission == null) return;

        System.out.println("\n" + "=".repeat(60));
        System.out.println("🔍 Validating Mission " + mission.getId() + ": " + mission.getTitle());
        System.out.println("=".repeat(60));

        // ⭐ USE YOUR EXECUTION ENGINE! ⭐
        MissionValidator.ValidationResult result = validator.validate(playerCode, mission);

        if (result.isSuccess()) {
            System.out.println("✅ SUCCESS!");
            System.out.println(result.getFeedback());

            npcCompleted[currentNpcIndex] = true;
            missionManager.completeCurrentMission();

            inputVisible = false;
            inputPanel.setVisible(false);
            inputArea.setText("");
            currentNpcIndex = -1;
            showTextbox = true;
            textboxText = "✅ Mission Complete!\n\n" +
                    mission.getNpcName() + " is satisfied!\n" +
                    "Move to the next NPC!";

            if (missionManager.allMissionsCompleted()) {
                gameWon = true;
                System.out.println("\n🎉🎉🎉 ALL MISSIONS COMPLETED! 🎉🎉🎉\n");
            }

            updateStatusLabel();
            SwingUtilities.invokeLater(() -> frameRef.requestFocusInWindow());

        } else {
            System.out.println("❌ FAILED");
            System.out.println(result.getFeedback());

            JOptionPane.showMessageDialog(
                    frameRef,
                    result.getFeedback(),
                    "❌ Mission Failed - Try Again!",
                    JOptionPane.ERROR_MESSAGE
            );
        }

        repaint();
    }

    // ========== UPDATE STATUS LABEL ==========
    private void updateStatusLabel() {
        if (gameWon) {
            statusLabel.setText("🎉 GAME COMPLETE! You're a Code Quest Master!");
        } else {
            Mission current = missionManager.getCurrentMission();
            if (current != null) {
                statusLabel.setText(String.format(
                        "🎯 Mission %d/%d: %s - Find %s!",
                        current.getId(),
                        missionManager.getTotalMissions(),
                        current.getTitle(),
                        current.getNpcName()
                ));
            }
        }
    }

    @Override
    public void keyReleased(KeyEvent e) {
    }

    @Override
    public void keyTyped(KeyEvent e) {
    }

    // ========== MAIN METHOD ==========
    public static void main(String[] args) {
        String bg = null;
        String player = null;
        if (args != null && args.length >= 1) bg = args[0];
        if (args != null && args.length >= 2) player = args[1];

        String finalBg = bg;
        String finalPlayer = player;
        SwingUtilities.invokeLater(() -> new CodeQuestGame(finalBg, finalPlayer));
    }
}