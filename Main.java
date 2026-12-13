import javax.swing.*;
import java.awt.*;

/**
 * Main class
 * Creates the SwingUtilities invoke later
 * Shows a football-themed title screen (player name input, Start button,
 * arrow-key controls, instructions, and a Leaderboard button). The game timer
 * only starts when gameplay begins (Start). Provides navigation between the
 * title screen, the game, and the per-level leaderboard screen.
 *
 * @author Purdue CS
 * @version April 10, 2026
 */

public class Main {

    // Main method for the program
    public static void main(String[] args) {
        // Run the GUI
        createGUI();
    }

    /*
     * Declares the invokeLater()
     * Sets up the JFrame and shows the title screen first; the GamePanel (and its
     * countdown timer) is only created once the player presses Start.
     */
    private static void createGUI() {
        SwingUtilities.invokeLater(() -> {
            // Initialize JFrame
            JFrame frame = new JFrame("Runningback Simulator");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setSize(800, 600);
            frame.setLocationRelativeTo(null);

            // Shared store so the title screen can show previously saved times
            showTitleScreen(frame, new LevelTimesStore());

            frame.setVisible(true);
        });
    }

    // Swap the frame's content pane to a given screen and refresh it
    private static void swapTo(JFrame frame, JComponent screen) {
        frame.setContentPane(screen);
        frame.revalidate();
        frame.repaint();
    }

    // Football-themed title screen with name input, Start/Leaderboard buttons,
    // and instructions
    private static void showTitleScreen(JFrame frame, LevelTimesStore store) {
        JPanel title = new JPanel(new BorderLayout());
        title.setBackground(Color.decode("#2f7a30"));

        // Title banner
        JLabel heading = new JLabel("RUNNINGBACK SIMULATOR", SwingConstants.CENTER);
        heading.setForeground(Color.WHITE);
        heading.setFont(new Font("SansSerif", Font.BOLD, 40));
        heading.setBorder(BorderFactory.createEmptyBorder(24, 10, 8, 10));
        title.add(heading, BorderLayout.NORTH);

        // Instructions
        String rules = "<html><div style='text-align:center;'>"
                + "<b>HOW TO PLAY</b><br/><br/>"
                + "Move the runningback with the <b>ARROW KEYS</b>.<br/><br/>"
                + "<b>Two-Minute Drill:</b> You have a 2:00 countdown per stage. "
                + "Beat the clock - if it hits 0:00, you lose.<br/><br/>"
                + "<b>Four Downs:</b> Reach the end zone for a touchdown. Each tackle "
                + "uses a down; a 4th-down tackle ends the game.<br/><br/>"
                + "<b>Blockers:</b> Your blue teammates slow defenders but block you "
                + "too - weave around them.<br/><br/>"
                + "<b>Mud:</b> Brown patches cut your (and defenders') speed in half.<br/><br/>"
                + "<b>Three Stages:</b> Regular Season, Playoffs, then the Super Bowl - "
                + "each adds more, faster defenders.<br/><br/>"
                + "Press <b>N</b> to skip a stage (no leaderboard record) and "
                + "<b>ENTER</b> to restart after a win or loss."
                + "</div></html>";
        JLabel instructions = new JLabel(rules, SwingConstants.CENTER);
        instructions.setForeground(Color.WHITE);
        instructions.setFont(new Font("SansSerif", Font.PLAIN, 14));
        title.add(instructions, BorderLayout.CENTER);

        // Name input + Start + Leaderboard buttons
        JPanel south = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 18));
        south.setOpaque(false);
        JLabel nameLabel = new JLabel("Player name:");
        nameLabel.setForeground(Color.WHITE);
        nameLabel.setFont(new Font("SansSerif", Font.BOLD, 16));
        JTextField nameField = new JTextField(12);
        nameField.setFont(new Font("SansSerif", Font.PLAIN, 16));
        JButton start = new JButton("Start");
        start.setFont(new Font("SansSerif", Font.BOLD, 16));
        JButton leaderboardBtn = new JButton("Leaderboard");
        leaderboardBtn.setFont(new Font("SansSerif", Font.BOLD, 16));

        south.add(nameLabel);
        south.add(nameField);
        south.add(start);
        south.add(leaderboardBtn);
        title.add(south, BorderLayout.SOUTH);

        // Start action: swap to the GamePanel, which starts the timer now
        Runnable begin = () -> {
            String name = nameField.getText().trim();
            GamePanel panel = new GamePanel(Color.decode("#2f7a30"), name);
            panel.addKeyListener();
            // Let the in-game interstitial open the leaderboard and return here
            panel.setOnOpenLeaderboard(() -> {
                LeaderboardPanel lb = new LeaderboardPanel(
                        panel.getLevelTimes(), panel.getLevel(),
                        () -> {
                            swapTo(frame, panel);
                            panel.requestFocusInWindow();
                        });
                swapTo(frame, lb);
            });
            swapTo(frame, panel);
            panel.requestFocusInWindow();
        };
        start.addActionListener(e -> begin.run());

        // Leaderboard action: load saved times and show them, returning to title
        leaderboardBtn.addActionListener(e -> {
            LevelTimesBoard board = store.load();
            LeaderboardPanel lb = new LeaderboardPanel(board, 1,
                    () -> swapTo(frame, title));
            swapTo(frame, lb);
        });

        // ENTER also starts the game from the title screen
        frame.getRootPane().setDefaultButton(start);

        // Attach the title screen to the window
        swapTo(frame, title);

        // Return focus to the name field so typing works immediately
        nameField.requestFocusInWindow();
    }
}
