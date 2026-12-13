import javax.swing.*;
import java.awt.*;
import java.util.List;

/**
 * LeaderboardPanel class
 * A football-themed screen that shows the saved per-level leaderboards. The
 * user
 * can switch between the three levels via tabs and sees the top 10 entries
 * (rank, player name, completion time) for the selected level, plus a Return
 * button. It only reads data from a LevelTimesBoard (no file access of its
 * own).
 *
 * @author Purdue CS
 * @version April 10, 2026
 */
class LeaderboardPanel extends JPanel {

    private final LevelTimesBoard board;
    private int selectedLevel;

    // Level tab buttons
    private final JButton[] tabs = new JButton[GamePanel.MAX_LEVEL + 1];

    private JButton returnButton;

    // Returns to the screen that opened this leaderboard
    private final Runnable onReturn;

    public LeaderboardPanel(LevelTimesBoard board, int initialLevel, Runnable onReturn) {
        this.board = board;
        this.selectedLevel = (initialLevel >= 1 && initialLevel <= GamePanel.MAX_LEVEL)
                ? initialLevel
                : 1;
        this.onReturn = onReturn;

        setLayout(null);
        setBackground(Color.decode("#2f7a30"));
        setFocusable(true);

        buildTabs();

        returnButton = new JButton("Return");
        returnButton.setFocusable(false);
        returnButton.setFont(new Font("SansSerif", Font.BOLD, 16));
        returnButton.setBounds(340, 520, 120, 42);
        returnButton.addActionListener(e -> {
            if (onReturn != null) {
                onReturn.run();
            }
        });
        add(returnButton);
    }

    // Create the three level tab buttons across the top
    private void buildTabs() {
        String[] names = { "Regular Season", "Playoffs", "Super Bowl" };
        int startX = 80;
        int gap = 185;
        for (int lvl = 1; lvl <= GamePanel.MAX_LEVEL; lvl++) {
            final int level = lvl;
            JButton tab = new JButton(names[lvl - 1]);
            tab.setFocusable(false);
            tab.setOpaque(true);
            tab.setFont(new Font("SansSerif", Font.BOLD, 15));
            // Dark text so the label is readable on the button's light background
            tab.setForeground(Color.BLACK);
            tab.setBounds(startX + (lvl - 1) * gap, 70, 170, 40);
            tab.addActionListener(e -> {
                selectedLevel = level;
                repaint();
            });
            tabs[lvl] = tab;
            add(tab);
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        int w = getWidth();

        // Header
        g2d.setColor(Color.WHITE);
        g2d.setFont(new Font("SansSerif", Font.BOLD, 36));
        FontMetrics fmH = g2d.getFontMetrics();
        String title = "LEADERBOARD";
        g2d.drawString(title, (w - fmH.stringWidth(title)) / 2, 50);

        // Highlight the active tab (gold when selected) with dark, readable text
        String[] stage = { "Regular Season", "Playoffs", "Super Bowl" };
        for (int lvl = 1; lvl <= GamePanel.MAX_LEVEL; lvl++) {
            boolean active = lvl == selectedLevel;
            tabs[lvl].setBackground(active
                    ? new Color(255, 215, 0)
                    : new Color(203, 213, 225));
            tabs[lvl].setForeground(Color.BLACK);
            tabs[lvl].setFont(new Font("SansSerif",
                    active ? Font.BOLD : Font.PLAIN, 15));
        }

        // Subtitle: current stage name
        g2d.setFont(new Font("SansSerif", Font.PLAIN, 18));
        FontMetrics fmS = g2d.getFontMetrics();
        String sub = "Stage: " + stage[selectedLevel - 1];
        g2d.drawString(sub, (w - fmS.stringWidth(sub)) / 2, 140);

        // Table header
        int colRank = 160;
        int colName = 240;
        int colTime = 560;
        int rowY = 200;
        g2d.setColor(new Color(15, 23, 42));
        g2d.fillRect(colRank - 20, rowY - 26, (colTime + 160) - (colRank - 20), 34);
        g2d.setColor(Color.WHITE);
        g2d.setFont(new Font("SansSerif", Font.BOLD, 18));
        g2d.drawString("Rank", colRank, rowY);
        g2d.drawString("Player", colName, rowY);
        g2d.drawString("Time", colTime, rowY);

        // Rows
        List<LevelTimesBoard.TimeRecord> rows = board.getTop(selectedLevel);
        g2d.setFont(new Font("Monospaced", Font.PLAIN, 18));
        if (rows.isEmpty()) {
            g2d.drawString("-- No records yet for this stage --", colName, rowY + 40);
        } else {
            int y = rowY + 40;
            for (int i = 0; i < rows.size(); i++) {
                LevelTimesBoard.TimeRecord r = rows.get(i);
                String rank = (i + 1) + ".";
                String name = r.getPlayerName().isEmpty() ? "(anonymous)"
                        : r.getPlayerName();
                g2d.drawString(rank, colRank, y);
                g2d.drawString(name, colName, y);
                g2d.drawString(formatTime(r.getTimeMs()), colTime, y);
                y += 30;
            }
        }
    }

    // Format an elapsed millisecond value as "M:SS.mmm"
    private String formatTime(long ms) {
        long totalSeconds = ms / 1000;
        long minutes = totalSeconds / 60;
        long seconds = totalSeconds % 60;
        long millis = ms % 1000;
        return minutes + ":" + (seconds < 10 ? "0" : "") + seconds + "."
                + String.format("%03d", millis);
    }
}
