import javax.swing.*;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;

/**
 * GamePanel class
 * A class that extends JPanel
 * Constructor sets background color, initializes the sprite array, and starts
 * an animation timer
 *
 * @author Purdue CS
 * @version April 10, 2026
 */

class GamePanel extends JPanel {
    // A list that contains the sprites to be animated
    private final ArrayList<Sprite> sprites;

    // Tracks which keys are currently held down for continuous movement
    private final Set<Integer> keysPressed = new HashSet<>();

    // Mud patches placed on the field (slow the player when overlapped)
    private final ArrayList<MudPatch> mudPatches = new ArrayList<>();

    // Tracks the four downs per level (GUI-independent logic)
    private final DownsTracker downs = new DownsTracker();

    // True once a fourth-down tackle ends the game
    private boolean gameOver = false;

    // True once the final level's touchdown wins the game
    private boolean gameWon = false;

    // Current level (1 = Regular Season, 2 = Playoffs, 3 = Super Bowl)
    private int level = 1;

    // True once the player has skipped any level (disqualifies leaderboard entry)
    private boolean skipUsed = false;

    // Records completed wins that are leaderboard-eligible (no skips)
    private final Leaderboard leaderboard = new Leaderboard();

    // Per-level fastest completion times (name + elapsed time), top 10 each
    private LevelTimesBoard levelTimes = new LevelTimesBoard();

    // True after a level-completing touchdown, while paused at the interstitial
    // (the timer keeps running but stepGame returns until the player continues).
    private boolean touchdownHold = false;

    // True while the pre-level transition screen is shown. stepGame returns early,
    // so the countdown does not start until the player clicks Continue (or ENTER).
    private boolean introHold = false;

    // Buttons shown on the post-touchdown interstitial (Leaderboard / Continue)
    private JButton leaderboardButton;
    private JButton continueButton;

    // Continue button shown on the pre-level transition screen
    private JButton introContinueButton;

    // Opens the leaderboard screen; wired by Main to swap the frame content.
    private Runnable onOpenLeaderboard;

    // Persists each level's leaderboard to local text files (loaded at startup)
    private final LevelTimesStore timesStore = new LevelTimesStore();

    public static final int MAX_LEVEL = 3;

    // Frame interval (ms) for the game timer, and the per-level 2:00 countdown
    private static final int FRAME_MS = 64;
    private static final int LEVEL_TIME_MS = 120000; // 2:00

    // Per-level countdown (GUI-independent logic). Runs between downs and stops
    // on a touchdown; the game is lost when it reaches 0:00.
    private GameClock clock = new GameClock(LEVEL_TIME_MS);

    // Opponent abbreviation per level (1 = NYG vs DAL, 2 = vs SF, 3 = vs KC)
    private String opponent() {
        return (level == 1) ? "DAL" : (level == 2) ? "SF" : "KC";
    }

    // Player name entered on the title screen (shown on the HUD)
    private final String playerName;

    public GamePanel(Color color, String playerName) {
        sprites = new ArrayList<>();
        setFocusable(true);
        setBackground(color);
        this.playerName = (playerName == null) ? "" : playerName.trim();

        // Use absolute positioning so the interstitial buttons can be placed
        setLayout(null);

        // Load any previously saved per-level leaderboards (missing files are fine)
        this.levelTimes = timesStore.load();

        // Build the starting level
        loadLevel(1);

        // Create (hidden) post-touchdown interstitial buttons
        initTouchdownButtons();

        // Run the game step, then repaint, on a set interval
        new Timer(FRAME_MS, e -> {
            stepGame();
            repaint();
        }).start();
    }

    // Populate sprites and mud patches for a level; higher levels add more,
    // faster defenders and more mud, reusing the existing sprite classes.
    private void loadLevel(int lvl) {
        this.level = lvl;
        sprites.clear();
        mudPatches.clear();
        gameOver = false;
        // Fresh 2:00 countdown for every level
        this.clock = new GameClock(LEVEL_TIME_MS);

        // Player near the left side, centered vertically (all levels)
        sprites.add(new Player(100, 280));

        // Five teammate blockers forming the offensive line, spaced across the
        // field vertically so the line covers the top, middle, and bottom lanes.
        sprites.add(new Blocker(190, 110));
        sprites.add(new Blocker(190, 200));
        sprites.add(new Blocker(190, 290));
        sprites.add(new Blocker(190, 380));
        sprites.add(new Blocker(190, 470));

        if (lvl == 1) {
            // Mud patches
            mudPatches.add(new MudPatch(200, 150, 70, 50));
            mudPatches.add(new MudPatch(380, 360, 70, 50));
            mudPatches.add(new MudPatch(520, 220, 70, 50));

            // Linemen
            sprites.add(new Lineman(250, 60, 60, 230));
            sprites.add(new Lineman(250, 280, 280, 380));
            sprites.add(new Lineman(250, 430, 430, 570));

            // Chasers
            sprites.add(new Chaser(450, 150));
            sprites.add(new Chaser(550, 400));
        } else if (lvl == 2) {
            // Playoffs mud relocated to the edges: hugs the top and bottom
            // sidelines and avoids the middle of the field, opening a cleaner
            // central running lane than in earlier levels.
            mudPatches.add(new MudPatch(110, 45, 70, 50));
            mudPatches.add(new MudPatch(360, 55, 70, 50));
            mudPatches.add(new MudPatch(610, 48, 70, 50));
            mudPatches.add(new MudPatch(200, 500, 70, 50));
            mudPatches.add(new MudPatch(520, 492, 70, 50));

            // Level 2: more and faster linemen
            Lineman l1 = new Lineman(250, 60, 60, 200);
            Lineman l2 = new Lineman(250, 230, 230, 350);
            Lineman l3 = new Lineman(250, 380, 380, 570);
            Lineman l4 = new Lineman(330, 90, 60, 280);
            Lineman l5 = new Lineman(330, 330, 330, 560);
            for (Lineman l : new Lineman[] { l1, l2, l3, l4, l5 }) {
                l.setSpeedMultiplier(1.5);
                sprites.add(l);
            }

            // Level 2: more and faster chasers
            Chaser c1 = new Chaser(450, 150);
            Chaser c2 = new Chaser(550, 400);
            Chaser c3 = new Chaser(420, 60);
            Chaser c4 = new Chaser(520, 520);
            // Chasers (non-linemen) are dialed back slightly in the Playoffs.
            for (Chaser c : new Chaser[] { c1, c2, c3, c4 }) {
                c.setSpeedMultiplier(1.3);
                sprites.add(c);
            }
        } else {
            // Level 3 (Super Bowl): most mud
            mudPatches.add(new MudPatch(200, 150, 70, 50));
            mudPatches.add(new MudPatch(380, 360, 70, 50));
            mudPatches.add(new MudPatch(520, 220, 70, 50));
            mudPatches.add(new MudPatch(300, 240, 70, 50));
            mudPatches.add(new MudPatch(450, 470, 70, 50));
            mudPatches.add(new MudPatch(600, 120, 70, 50));
            mudPatches.add(new MudPatch(260, 480, 70, 50));

            // Level 3: most and fastest linemen
            Lineman l1 = new Lineman(250, 60, 60, 200);
            Lineman l2 = new Lineman(250, 230, 230, 350);
            Lineman l3 = new Lineman(250, 380, 380, 570);
            Lineman l4 = new Lineman(330, 90, 60, 280);
            Lineman l5 = new Lineman(330, 330, 330, 560);
            Lineman l6 = new Lineman(410, 130, 60, 320);
            Lineman l7 = new Lineman(410, 360, 360, 570);
            for (Lineman l : new Lineman[] { l1, l2, l3, l4, l5, l6, l7 }) {
                l.setSpeedMultiplier(2.0);
                sprites.add(l);
            }

            // Level 3: most and fastest chasers
            Chaser c1 = new Chaser(450, 150);
            Chaser c2 = new Chaser(550, 400);
            Chaser c3 = new Chaser(420, 60);
            Chaser c4 = new Chaser(520, 520);
            Chaser c5 = new Chaser(600, 250);
            Chaser c6 = new Chaser(480, 320);
            // Chasers (non-linemen) are slowed further in the Super Bowl so the
            // bigger, faster offensive line can engage them.
            for (Chaser c : new Chaser[] { c1, c2, c3, c4, c5, c6 }) {
                c.setSpeedMultiplier(1.4);
                sprites.add(c);
            }
        }

        // Assign the opponent uniform to every defender for this level:
        // Cowboys (L1), 49ers (L2), Chiefs (L3). Cosmetic only.
        Team defTeam = defenderTeam();
        for (Sprite s : sprites) {
            if (s instanceof Defender) {
                ((Defender) s).setTeam(defTeam);
            }
        }

        // Show the pre-level transition screen before this level begins; the game
        // (and its countdown) stays paused until the player continues.
        introHold = true;
        showIntroButtons(true);
    }

    // Opponent uniform for the current level (matches opponent() abbreviations)
    private Team defenderTeam() {
        return (level == 1) ? Team.COWBOYS : (level == 2) ? Team.NINERS : Team.CHIEFS;
    }

    // Stage name shown on the transition screen for the current level.
    private String stageName() {
        return (level == 1) ? "Regular Season"
                : (level == 2) ? "Playoffs" : "Super Bowl";
    }

    // Matchup shown on the transition screen (full team names) for this level.
    private String matchupName() {
        return (level == 1) ? "New York Giants  vs.  Dallas Cowboys"
                : (level == 2) ? "New York Giants  vs.  San Francisco 49ers"
                        : "New York Giants  vs.  Kansas City Chiefs";
    }

    // Advance from a level-1 touchdown to the next level, or win after the last
    private void handleTouchdownProgression(Player player) {
        // This branch only runs on a genuine level-completing touchdown, so it
        // records the elapsed time for THIS level (skipped/failed levels never
        // get here and are therefore excluded).
        long elapsedMs = LEVEL_TIME_MS - clock.getRemainingMs();
        levelTimes.addRecord(level, playerName, elapsedMs);
        // Persist so rankings/times survive closing and reopening the game
        timesStore.save(levelTimes);

        // Pause at the touchdown so the player can view the leaderboard or
        // continue. The actual level advance / win is deferred to resumeFromTouchdown
        // so existing mechanics (downs reset, records, skip exclusion) are preserved.
        touchdownHold = true;
        showTouchdownButtons(true);
    }

    // Resume normal progression after the post-touchdown interstitial.
    private void resumeFromTouchdown() {
        touchdownHold = false;
        showTouchdownButtons(false);
        if (level < MAX_LEVEL) {
            downs.reset();
            loadLevel(level + 1);
        } else {
            gameWon = true;
            // A clean (un-skipped) win is recorded on the leaderboard
            leaderboard.recordWin(level, skipUsed);
        }
        requestFocusInWindow();
    }

    // Build the hidden interstitial buttons (mouse-only; never steal key focus).
    private void initTouchdownButtons() {
        leaderboardButton = new JButton("Leaderboard");
        continueButton = new JButton("Continue");
        introContinueButton = new JButton("Continue");
        for (JButton b : new JButton[] { leaderboardButton, continueButton,
                introContinueButton }) {
            b.setFocusable(false);
            b.setVisible(false);
            add(b);
        }
        leaderboardButton.setBounds(245, 330, 150, 42);
        continueButton.setBounds(415, 330, 150, 42);
        introContinueButton.setBounds(325, 380, 150, 42);
        leaderboardButton.addActionListener(e -> {
            if (onOpenLeaderboard != null) {
                onOpenLeaderboard.run();
            }
        });
        continueButton.addActionListener(e -> resumeFromTouchdown());
        introContinueButton.addActionListener(e -> resumeFromIntro());

        // A level was already loaded (in the constructor) and is waiting at its
        // transition screen; reveal the matching button now that it exists.
        showTouchdownButtons(touchdownHold);
        showIntroButtons(introHold);
    }

    // Resume play after the pre-level transition; the countdown starts here.
    private void resumeFromIntro() {
        introHold = false;
        showIntroButtons(false);
        requestFocusInWindow();
    }

    private void showIntroButtons(boolean visible) {
        if (introContinueButton != null) {
            introContinueButton.setVisible(visible);
        }
    }

    private void showTouchdownButtons(boolean visible) {
        if (leaderboardButton != null) {
            leaderboardButton.setVisible(visible);
            continueButton.setVisible(visible);
        }
    }

    // Wire the navigation callback and expose live data for the leaderboard view.
    public void setOnOpenLeaderboard(Runnable r) {
        this.onOpenLeaderboard = r;
    }

    public LevelTimesBoard getLevelTimes() {
        return levelTimes;
    }

    public int getLevel() {
        return level;
    }

    // Skip ahead one level (or straight to the victory screen on the last level).
    // Resets downs and rebuilds positions; marks the run as skipped.
    private void skipLevel() {
        skipUsed = true;
        if (level < MAX_LEVEL) {
            downs.reset();
            loadLevel(level + 1);
        } else {
            gameWon = true;
        }
    }

    // One game step: move defenders and player (blocked by teammates), then
    // handle tackles/downs.
    private void stepGame() {
        if (gameOver || gameWon || touchdownHold || introHold) {
            return;
        }
        Player player = getPlayer();

        // Advance the countdown; it keeps running between downs and ends the game
        // at 0:00. (It effectively stops on a touchdown because that branch either
        // resets the clock for the next level or ends the game with a win.)
        clock.tick(FRAME_MS);
        if (clock.isExpired()) {
            gameOver = true;
            return;
        }

        // Give any chasing defenders the player's current position as a target
        if (player != null) {
            for (Sprite s : sprites) {
                if (s instanceof Chaser) {
                    ((Chaser) s).setChaseTarget(player.getX(), player.getY());
                }
            }
        }

        // Move blockers first (slow pursuit of nearest defender within range) so
        // they remain a known solid obstacle for the defender/player validation.
        java.util.ArrayList<Defender> defenders = new java.util.ArrayList<>();
        for (Sprite s : sprites) {
            if (s instanceof Defender) {
                defenders.add((Defender) s);
            }
        }
        for (Sprite s : sprites) {
            if (s instanceof Blocker) {
                Blocker b = (Blocker) s;
                double bx = b.getX();
                double by = b.getY();
                b.step(defenders);
                // Blockers never end a step overlapping a defender (stay solid)
                for (Defender d : defenders) {
                    if (CollisionDetector.rectanglesOverlap(b.getX(), b.getY(),
                            b.getWidth(), b.getHeight(),
                            d.getX(), d.getY(), d.getWidth(), d.getHeight())) {
                        b.setPosition(bx, by);
                        break;
                    }
                }
            }
        }

        // Update each defender's mud state (slowed 50% while overlapping mud,
        // restored on exit). Done before moving so this frame reflects the mud.
        for (Sprite s : sprites) {
            if (s instanceof Defender) {
                Defender d = (Defender) s;
                boolean touchingMud = false;
                for (MudPatch m : mudPatches) {
                    if (m.overlaps(d.getX(), d.getY(), d.getWidth(), d.getHeight())) {
                        touchingMud = true;
                        break;
                    }
                }
                d.setInMud(touchingMud);
            }
        }

        // Move defenders; undo the step if a blocker would be passed through
        for (Sprite s : sprites) {
            if (s instanceof Defender) {
                Defender d = (Defender) s;
                double px = d.getX();
                double py = d.getY();
                d.step();
                if (overlapsBlocker(d.getX(), d.getY(), d.getWidth(), d.getHeight())) {
                    d.setPosition(px, py);
                }
            }
        }

        // Move the player; undo the move if a blocker would be passed through
        if (player != null) {
            double px = player.getX();
            double py = player.getY();
            updatePlayerMovement();
            if (overlapsBlocker(player.getX(), player.getY(),
                    player.getWidth(), player.getHeight())) {
                player.setPosition(px, py);
            }
        }

        checkTackles();

        // A runner driven past a sideline is down by rule: register a tackle so the
        // existing down logic runs. The runner's horizontal position is left as-is,
        // so the yards gained this play are preserved as the new line of scrimmage.
        checkOutOfBounds(player);

        // A tackle advances the down; resume at the new line of scrimmage, or end
        // the game
        if (player != null && player.isTackled()) {
            boolean endsGame = downs.recordTackle();
            if (endsGame) {
                gameOver = true;
            } else {
                startNextDown(player);
            }
            return;
        }

        // A touchdown advances to the next level (or wins after the final level)
        if (player != null && player.isTouchdown()) {
            downs.reset();
            handleTouchdownProgression(player);
        }
    }

    // True if the given rectangle overlaps any teammate blocker
    private boolean overlapsBlocker(double x, double y, int w, int h) {
        for (Sprite s : sprites) {
            if (s instanceof Blocker) {
                Blocker b = (Blocker) s;
                if (CollisionDetector.rectanglesOverlap(x, y, w, h,
                        b.getX(), b.getY(), b.getWidth(), b.getHeight())) {
                    return true;
                }
            }
        }
        return false;
    }

    // Begin the next down at the tackle spot. The tackle location becomes the new
    // line of scrimmage: the offensive line (blockers) is placed on it, the
    // running back (player) a short distance behind them, and the defenders are
    // repositioned relative to that line. The whole formation is translated rigidly
    // (preserving the hand-tuned gaps, so no new overlaps) and then clamped so that
    // every sprite stays on the field (no out-of-bounds spawns).
    private void startNextDown(Player player) {
        final int fieldW = getWidth();
        final int margin = TouchdownDetector.MARGIN;

        // Offensive line anchor = the most-forward blocker's origin (the line of
        // scrimmage the formation is built around). The running back starts behind
        // it by the existing formation gap.
        double lineOrigin = player.getStartX();
        for (Sprite s : sprites) {
            if (s instanceof Blocker) {
                lineOrigin = Math.max(lineOrigin, ((Blocker) s).getStartX());
            }
        }
        double rbBehindLine = lineOrigin - player.getStartX();

        // Ball spot = the runner's forward-progress point (the center of the
        // tackled player), which is the natural place to spot the ball. The
        // previous version used the player's left edge, so the offense quietly
        // surrendered about half a body-width of hard-earned yards after every
        // tackle, which made the line of scrimmage feel like it slipped backward.
        double ballSpot = player.getX() + player.getWidth() / 2.0;

        // Clamp the new line of scrimmage so the down never begins on an instant
        // touchdown (keep the RB short of the end zone) and never spawns the RB
        // off the back sideline (the player is the leftmost sprite in the shift).
        double maxLos = fieldW - margin - TouchdownDetector.END_ZONE_WIDTH
                - rbBehindLine - player.getWidth();
        double minLos = margin + rbBehindLine + player.getWidth();
        double targetLos = Math.max(minLos, Math.min(ballSpot, maxLos));

        // Shift so the offensive line lands exactly on the spotted line of
        // scrimmage. targetLos is already bounded by the end-zone and back-sideline
        // clamps above, so the offense (player + blockers) is always fully in bounds,
        // and the offense is translated rigidly (uniform shift preserves its gaps).
        double dx = targetLos - lineOrigin;
        for (Sprite s : sprites) {
            if (s instanceof Player) {
                ((Player) s).shiftOrigin(dx);
            } else if (s instanceof Blocker) {
                ((Blocker) s).shiftOrigin(dx);
            }
        }

        // Defenders also move by the same dx to preserve their relative formation,
        // but are then clamped to the field independently. This is the smoothness
        // fix: previously a single rigid shift over the WHOLE formation was clamped
        // by the deepest defender, so as the offense advanced toward the goal line
        // the defenders hit the front sideline and dragged the spotted line backward
        // (losing earned yards). Now the offense reaches the tackle spot exactly and
        // the defense simply compresses toward the end zone instead. Offense and
        // defense each shift rigidly, so neither can introduce internal overlaps.
        for (Sprite s : sprites) {
            if (s instanceof Defender) {
                Defender d = (Defender) s;
                d.shiftOrigin(dx);
                double hi = fieldW - margin - d.getWidth();
                double cur = d.getStartX();
                double clamped = Math.max(margin, Math.min(cur, hi));
                if (clamped != cur) {
                    d.shiftOrigin(clamped - cur);
                }
            }
        }

        resetPositions();
    }

    // Reset player and defenders to their start positions for the next down
    private void resetPositions() {
        for (Sprite s : sprites) {
            if (s instanceof Player) {
                ((Player) s).resetPosition();
            } else if (s instanceof Defender) {
                ((Defender) s).resetPosition();
            }
        }
    }

    // The current player sprite, if any
    private Player getPlayer() {
        for (Sprite s : sprites) {
            if (s instanceof Player) {
                return (Player) s;
            }
        }
        return null;
    }

    // Out-of-bounds rule: if the runner has stepped past a top or bottom sideline,
    // treat it as a tackle. Detection uses the model position BEFORE the paint pass
    // clamps it back inside the field (Player.draw re-clamps every frame), so this
    // must run inside stepGame right after movement. Reuses the existing down flow
    // (startNextDown keys off the unchanged player.getX()), preserving gained
    // yardage; defenders never leave the field so they can never trigger this.
    private void checkOutOfBounds(Player player) {
        if (player == null || player.isTackled() || player.isTouchdown()) {
            return;
        }
        int margin = TouchdownDetector.MARGIN;
        double fieldTop = margin;
        double fieldBottom = getHeight() - margin;
        boolean pastTop = player.getY() < fieldTop;
        boolean pastBottom = player.getY() + player.getHeight() > fieldBottom;
        if (pastTop || pastBottom) {
            player.setTackled(true);
        }
    }

    // Register a tackle when the player overlaps a defender (GUI-independent test)
    private void checkTackles() {
        for (Sprite s : sprites) {
            if (s instanceof Player) {
                Player p = (Player) s;
                if (p.isTackled() || p.isTouchdown()) {
                    continue;
                }
                for (Sprite d : sprites) {
                    if (d instanceof Defender) {
                        Defender def = (Defender) d;
                        if (CollisionDetector.rectanglesOverlap(
                                p.getX(), p.getY(), p.getWidth(), p.getHeight(),
                                def.getX(), def.getY(), def.getWidth(), def.getHeight())) {
                            p.setTackled(true);
                            def.setTackled(true);
                            break;
                        }
                    }
                }
            }
        }
    }

    // Apply movement to any Player sprites while the corresponding key is held
    private void updatePlayerMovement() {
        for (Sprite s : sprites) {
            if (s instanceof Player) {
                Player p = (Player) s;
                if (keysPressed.contains(KeyEvent.VK_UP)) {
                    p.moveUp();
                }
                if (keysPressed.contains(KeyEvent.VK_DOWN)) {
                    p.moveDown();
                }
                if (keysPressed.contains(KeyEvent.VK_LEFT)) {
                    p.moveLeft();
                }
                if (keysPressed.contains(KeyEvent.VK_RIGHT)) {
                    p.moveRight();
                }
                // Detect a touchdown using the GUI-independent logic
                if (!p.isTouchdown() && TouchdownDetector.isTouchdown(
                        p.getX(), p.getY(), p.getWidth(), p.getHeight(),
                        getWidth(), getHeight())) {
                    p.setTouchdown(true);
                }
                // Apply mud slowdown using the GUI-independent overlap test
                boolean touchingMud = false;
                for (MudPatch m : mudPatches) {
                    if (m.overlaps(p.getX(), p.getY(), p.getWidth(), p.getHeight())) {
                        touchingMud = true;
                        break;
                    }
                }
                p.setInMud(touchingMud);
            }
        }
    }

    // Reset all gameplay state and return to the start of Level 1.
    private void restart() {
        gameOver = false;
        gameWon = false;
        skipUsed = false;
        downs.reset();
        keysPressed.clear();
        loadLevel(1);
    }

    // Set up key listeners so movement happens while a key is held and stops on
    // release
    public void addKeyListener() {
        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                // After a win or a loss, ENTER (or R) restarts from Level 1
                if ((gameOver || gameWon)
                        && (e.getKeyCode() == KeyEvent.VK_ENTER
                                || e.getKeyCode() == KeyEvent.VK_R)) {
                    restart();
                    return;
                }
                // At the pre-level transition, ENTER starts the level (countdown)
                if (introHold && e.getKeyCode() == KeyEvent.VK_ENTER) {
                    resumeFromIntro();
                    return;
                }
                // At the post-touchdown interstitial, ENTER continues the game
                if (touchdownHold && e.getKeyCode() == KeyEvent.VK_ENTER) {
                    resumeFromTouchdown();
                    return;
                }
                // While playing, N skips to the next level (or the victory screen
                // if already on the last level). Skipped runs cannot be recorded.
                if (!gameOver && !gameWon && !touchdownHold && !introHold
                        && e.getKeyCode() == KeyEvent.VK_N) {
                    skipLevel();
                    return;
                }
                keysPressed.add(e.getKeyCode());
            }

            @Override
            public void keyReleased(KeyEvent e) {
                keysPressed.remove(e.getKeyCode());
            }
        });
    }

    // Method to add sprites to the game panel
    public void addSprite(Sprite s) {
        this.sprites.add(s);
    }

    // Method that loops through all sprites and draws them every time repaint is
    // called by the timer
    protected void paintComponent(Graphics g) {
        // This super call is required!
        super.paintComponent(g);

        Graphics2D g2d = (Graphics2D) g;
        int w = getWidth();
        int h = getHeight();

        // ---- Retro pixel-art field ----
        // Field margins. These cosmetic values intentionally mirror the
        // gameplay constants (TouchdownDetector.MARGIN / END_ZONE_WIDTH) so the
        // rendered boundaries match the collision boundaries exactly (no gameplay
        // or hitbox change).
        int margin = TouchdownDetector.MARGIN;
        int fieldLeft = margin;
        int fieldRight = w - margin;
        int fieldTop = margin;
        int fieldBottom = h - margin;
        int endZoneWidth = TouchdownDetector.END_ZONE_WIDTH;
        int endZoneLeft = fieldRight - endZoneWidth;

        // Crisp (non anti-aliased) rendering for the retro pixel-art style.
        Object oldAA = g2d.getRenderingHint(RenderingHints.KEY_ANTIALIASING);
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_OFF);

        // Alternating mown-grass stripes
        drawGrassStripes(g2d, fieldLeft, fieldTop, fieldRight, fieldBottom);

        // Narrow out-of-bounds grass apron beyond the top and bottom sidelines
        drawSidelineApron(g2d, margin, w, h);

        // Team-colored end zone on the right (defender of this level)
        drawEndZone(g2d, endZoneLeft, fieldTop, endZoneWidth, fieldBottom, opponent());

        // Yard lines + hash marks + pixel yard numbers
        int yardSpacing = (endZoneLeft - fieldLeft) / 10;
        drawYardLines(g2d, fieldLeft, fieldTop, fieldBottom, endZoneLeft, yardSpacing);
        drawHashMarks(g2d, fieldLeft, fieldTop, fieldBottom, endZoneLeft, yardSpacing);
        drawYardNumbers(g2d, fieldLeft, fieldTop, fieldBottom, endZoneLeft, yardSpacing);

        g2d.setColor(Color.WHITE);

        // White sidelines (the boundary rectangle of the field)
        g2d.setStroke(new BasicStroke(3));
        g2d.drawRect(fieldLeft, fieldTop, fieldRight - fieldLeft, fieldBottom - fieldTop);

        // Bold goal line separating the end zone from the field
        g2d.setStroke(new BasicStroke(4));
        g2d.drawLine(endZoneLeft, fieldTop, endZoneLeft, fieldBottom);

        // Textured mud patches drawn on top of the field, under the sprites
        for (MudPatch m : mudPatches) {
            drawMudPatch(g2d, m);
        }

        // Restore the prior anti-aliasing setting for sprites/HUD.
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                oldAA != null ? oldAA : RenderingHints.VALUE_ANTIALIAS_DEFAULT);

        // Loop through sprites and call draw on each
        for (Sprite s : sprites) {
            s.draw(g2d, s.getX(), s.getY(), w, h);
        }

        // NFL-style scoreboard banner across the top (while playing)
        if (!gameOver && !gameWon) {
            // Player name (top-left corner, away from the centered scoreboard bar)
            if (!playerName.isEmpty()) {
                g2d.setColor(Color.WHITE);
                g2d.setFont(new Font("SansSerif", Font.BOLD, 16));
                g2d.drawString(playerName, margin,
                        fieldTop - 8 < 20 ? 20 : fieldTop - 8);
            }
            String levelName = (level == 1) ? "Regular Season"
                    : (level == 2) ? "Playoffs" : "Super Bowl";
            String board = "NYG 21-" + opponent() + " 27    4TH    Down "
                    + downs.getDown() + "/" + DownsTracker.MAX_DOWNS + "    "
                    + levelName + "    " + clock.format();

            g2d.setFont(new Font("Monospaced", Font.BOLD, 16));
            FontMetrics fmBoard = g2d.getFontMetrics();
            int barW = fmBoard.stringWidth(board) + 24;
            int barH = fmBoard.getHeight() + 6;
            int barX = (w - barW) / 2;
            int barY = 2;

            // Dark scoreboard background with a thin border
            g2d.setColor(new Color(15, 23, 42));
            g2d.fillRect(barX, barY, barW, barH);
            g2d.setColor(new Color(148, 163, 184));
            g2d.setStroke(new BasicStroke(2));
            g2d.drawRect(barX, barY, barW, barH);

            // Scoreboard text
            g2d.setColor(Color.WHITE);
            g2d.drawString(board, barX + 12, barY + 3 + fmBoard.getAscent());
        }

        // Pre-level transition screen: show the stage and matchup, await Continue.
        // Drawn last so it fully covers the freshly loaded field until the player
        // proceeds; the countdown has not started yet (stepGame is gated).
        if (introHold && !gameOver && !gameWon && !touchdownHold) {
            g2d.setColor(new Color(0, 0, 0, 225));
            g2d.fillRect(0, 0, w, h);

            g2d.setColor(new Color(0xE3, 0x18, 0x37)); // stage accent
            g2d.setFont(new Font("SansSerif", Font.BOLD, 56));
            FontMetrics fmStage = g2d.getFontMetrics();
            String stage = stageName();
            g2d.drawString(stage, (w - fmStage.stringWidth(stage)) / 2, h / 2 - 70);

            g2d.setColor(Color.WHITE);
            g2d.setFont(new Font("SansSerif", Font.BOLD, 26));
            FontMetrics fmMatch = g2d.getFontMetrics();
            String match = matchupName();
            g2d.drawString(match, (w - fmMatch.stringWidth(match)) / 2, h / 2 - 10);

            g2d.setFont(new Font("SansSerif", Font.PLAIN, 18));
            FontMetrics fmHint = g2d.getFontMetrics();
            String hint = "Press ENTER or click Continue to kick off.";
            g2d.drawString(hint, (w - fmHint.stringWidth(hint)) / 2, h / 2 + 30);
        }

        // Post-touchdown interstitial: prompt to view leaderboard or continue
        if (touchdownHold && !gameOver && !gameWon) {
            g2d.setColor(Color.WHITE);
            g2d.setFont(new Font("SansSerif", Font.BOLD, 52));
            FontMetrics fmTd = g2d.getFontMetrics();
            String td = "TOUCHDOWN!";
            g2d.drawString(td, (w - fmTd.stringWidth(td)) / 2, h / 2 - 90);

            g2d.setFont(new Font("SansSerif", Font.BOLD, 20));
            FontMetrics fmHint = g2d.getFontMetrics();
            String hint = "View the leaderboard or continue to the next stage.";
            g2d.drawString(hint, (w - fmHint.stringWidth(hint)) / 2, h / 2 - 40);
        }

        // Full-screen victory overlay after the final level's touchdown
        if (gameWon) {
            // Dim the entire field behind the victory message
            g2d.setColor(new Color(0, 0, 0, 200));
            g2d.fillRect(0, 0, w, h);

            // Celebratory gold banner
            g2d.setColor(new Color(255, 215, 0));
            g2d.setFont(new Font("SansSerif", Font.BOLD, 64));
            FontMetrics fmTitle = g2d.getFontMetrics();
            String title = "VICTORY!";
            g2d.drawString(title, (w - fmTitle.stringWidth(title)) / 2, h / 2 - 40);

            // Sub-message
            g2d.setColor(Color.WHITE);
            g2d.setFont(new Font("SansSerif", Font.BOLD, 28));
            FontMetrics fmSub = g2d.getFontMetrics();
            String sub = "You won the Super Bowl!";
            g2d.drawString(sub, (w - fmSub.stringWidth(sub)) / 2, h / 2 + 10);

            // Footer
            g2d.setFont(new Font("SansSerif", Font.PLAIN, 18));
            FontMetrics fmFoot = g2d.getFontMetrics();
            String foot = "Press ENTER to play again";
            g2d.drawString(foot, (w - fmFoot.stringWidth(foot)) / 2, h / 2 + 50);
        }
        // Full-screen defeat overlay on a fourth-down tackle
        else if (gameOver) {
            // Dim the entire field behind the defeat message
            g2d.setColor(new Color(0, 0, 0, 200));
            g2d.fillRect(0, 0, w, h);

            // Red banner
            g2d.setColor(new Color(220, 53, 69));
            g2d.setFont(new Font("SansSerif", Font.BOLD, 64));
            FontMetrics fmTitle = g2d.getFontMetrics();
            String title = "GAME OVER";
            g2d.drawString(title, (w - fmTitle.stringWidth(title)) / 2, h / 2 - 40);

            // Sub-message
            g2d.setColor(Color.WHITE);
            g2d.setFont(new Font("SansSerif", Font.BOLD, 28));
            FontMetrics fmSub = g2d.getFontMetrics();
            String sub = "Stopped on downs - you were defeated!";
            g2d.drawString(sub, (w - fmSub.stringWidth(sub)) / 2, h / 2 + 10);

            // Footer
            g2d.setFont(new Font("SansSerif", Font.PLAIN, 18));
            FontMetrics fmFoot = g2d.getFontMetrics();
            String foot = "Press ENTER to try again";
            g2d.drawString(foot, (w - fmFoot.stringWidth(foot)) / 2, h / 2 + 50);
        }
        // Show a TACKLED! message when the player is tackled (not on game over)
        else {
            for (Sprite s : sprites) {
                if (s instanceof Player && ((Player) s).isTackled()) {
                    g2d.setColor(Color.WHITE);
                    g2d.setFont(new Font("SansSerif", Font.BOLD, 48));
                    FontMetrics fm = g2d.getFontMetrics();
                    String msg = "TACKLED!";
                    int tx = (w - fm.stringWidth(msg)) / 2;
                    int ty = h / 2;
                    g2d.drawString(msg, tx, ty);
                    break;
                }
            }
        }

        // Show a TOUCHDOWN! message when the player has scored (unless game won)
        for (Sprite s : (!gameWon && !touchdownHold) ? sprites : new ArrayList<Sprite>()) {
            if (s instanceof Player && ((Player) s).isTouchdown()) {
                g2d.setColor(Color.WHITE);
                g2d.setFont(new Font("SansSerif", Font.BOLD, 48));
                FontMetrics fm = g2d.getFontMetrics();
                String msg = "TOUCHDOWN!";
                int tx = (w - fm.stringWidth(msg)) / 2;
                int ty = h / 2;
                g2d.drawString(msg, tx, ty);
                break;
            }
        }
    }

    // ---- Retro pixel-art field drawing helpers (cosmetic only) -------------

    // A narrow strip of out-of-bounds grass beyond each sideline (top and bottom),
    // drawn just outside the field box and textured to read as separate from the
    // mown playing surface. Cosmetic only - no effect on collision/detection.
    private void drawSidelineApron(Graphics2D g, int margin, int w, int h) {
        Color apron = Color.decode("#215a23"); // darker out-of-bounds grass
        Color blade = Color.decode("#2c7230"); // faint lighter blades
        int band = margin; // apron width (narrow)
        for (int side = 0; side < 2; side++) {
            int by = (side == 0) ? 0 : h - band;
            g.setColor(apron);
            g.fillRect(0, by, w, band);
            // Retro vertical blade ticks along the apron
            g.setColor(blade);
            for (int x = 6; x < w; x += 14) {
                g.fillRect(x, by + 4, 3, band - 8);
            }
        }
        // Emphasize the sidelines the apron borders
        g.setColor(Color.WHITE);
        g.setStroke(new BasicStroke(3));
        g.drawLine(0, margin, w, margin);
        g.drawLine(0, h - margin, w, h - margin);
    }

    // Alternating vertical mown-grass stripes across the whole playing area.
    private void drawGrassStripes(Graphics2D g, int left, int top, int right, int bottom) {
        final int stripe = 16; // pixel stripe width for the retro look
        Color a = Color.decode("#358a37");
        Color b = Color.decode("#2f7a30");
        for (int i = 0; left + i * stripe < right; i++) {
            g.setColor((i % 2 == 0) ? a : b);
            int x = left + i * stripe;
            int wpx = Math.min(stripe, right - x);
            g.fillRect(x, top, wpx, bottom - top);
        }
    }

    // Team-colored end zone with the defending team's abbreviation and a pixel
    // pylon at the goal line.
    private void drawEndZone(Graphics2D g, int ezLeft, int top, int ezWidth,
            int bottom, String abbr) {
        Color base = endZoneColor(abbr);
        g.setColor(base);
        g.fillRect(ezLeft, top, ezWidth, bottom - top);
        // Darker inner band for depth
        g.setColor(darker(base, 0.78));
        g.fillRect(ezLeft + 6, top + 6, ezWidth - 12, bottom - top - 12);
        // Re-draw lighter stripes so the end zone still reads as grass
        g.setColor(base);
        final int stripe = 16;
        for (int i = 0; ezLeft + 6 + i * stripe < ezLeft + ezWidth - 6; i += 2) {
            int x = ezLeft + 6 + i * stripe;
            int wpx = Math.min(stripe, ezLeft + ezWidth - 6 - x);
            if (wpx > 0) {
                g.fillRect(x, top + 6, wpx, bottom - top - 12);
            }
        }
        // Vertically stacked abbreviation letters in a contrasting tone
        g.setColor(contrastFor(base));
        g.setFont(new Font("Monospaced", Font.BOLD, 26));
        FontMetrics fm = g.getFontMetrics();
        int cx = ezLeft + ezWidth / 2;
        int startY = (bottom - top) / 2 - (abbr.length() - 1) * (fm.getHeight() / 2);
        int cy = top + startY;
        for (int i = 0; i < abbr.length(); i++) {
            String ch = String.valueOf(abbr.charAt(i));
            g.drawString(ch, cx - fm.stringWidth(ch) / 2, cy + fm.getAscent());
            cy += fm.getHeight();
        }
        // Orange pixel pylon at the near corner of the goal line
        g.setColor(new Color(0xff, 0x8c, 0x00));
        g.fillRect(ezLeft - 2, top, 6, 14);
    }

    // Team lines: evenly spaced vertical yard lines across the field.
    private void drawYardLines(Graphics2D g, int left, int top, int bottom,
            int ezLeft, int yardSpacing) {
        g.setColor(Color.WHITE);
        g.setStroke(new BasicStroke(2));
        for (int i = 1; i < 10; i++) {
            int x = left + i * yardSpacing;
            g.drawLine(x, top, x, bottom);
        }
    }

    // Hash marks: short tick rows just inside each yard line near both sidelines.
    private void drawHashMarks(Graphics2D g, int left, int top, int bottom,
            int ezLeft, int yardSpacing) {
        g.setColor(Color.WHITE);
        g.setStroke(new BasicStroke(2));
        int inset = 22; // distance of the hash rows from each sideline
        int tick = 8; // horizontal length of each hash mark
        for (int i = 1; i < 10; i++) {
            int x = left + i * yardSpacing;
            // top hash row
            g.drawLine(x - tick / 2, top + inset, x + tick / 2, top + inset);
            // bottom hash row
            g.drawLine(x - tick / 2, bottom - inset, x + tick / 2, bottom - inset);
        }
    }

    // Yard numbers in a blocky retro font, counting down to the goal line from
    // both directions (classic 10-20-...-50-...-20-10 numbering).
    private void drawYardNumbers(Graphics2D g, int left, int top, int bottom,
            int ezLeft, int yardSpacing) {
        g.setFont(new Font("Monospaced", Font.BOLD, 14));
        FontMetrics fm = g.getFontMetrics();
        for (int i = 1; i < 10; i++) {
            int x = left + i * yardSpacing;
            int label = Math.min(i * 10, (10 - i) * 10);
            String text = String.valueOf(label);
            int tw = fm.stringWidth(text);
            // Place a number near both sidelines, rotated-free, facing inward
            g.setColor(new Color(235, 235, 235));
            g.drawString(text, x - tw / 2, top + 16 + fm.getAscent() - 10);
            g.drawString(text, x - tw / 2, bottom - 8);
        }
    }

    // A textured mud "splotch": an irregular organic blob (still drawn inside the
    // same bounding box the collision logic uses), with a dark rim, soil body,
    // deterministic speckles, and a wet sheen.
    private void drawMudPatch(Graphics2D g, MudPatch m) {
        final int mx = (int) m.getX();
        final int my = (int) m.getY();
        final int mw = (int) m.getWidth();
        final int mh = (int) m.getHeight();
        final double cx = mx + mw / 2.0;
        final double cy = my + mh / 2.0;
        final int seed = mx * 7 + my * 13;
        final int lobes = 11;

        // Build an irregular closed outline by wiggling the radius around an
        // ellipse. The wiggle is a deterministic function of the patch position,
        // so each splotch has a stable, unique shape that never flickers.
        java.awt.geom.Path2D.Double blob = new java.awt.geom.Path2D.Double();
        for (int k = 0; k < lobes; k++) {
            double ang = 2 * Math.PI * k / lobes;
            double jitter = 0.72 + 0.28 * pseudo(seed, k);
            double px = cx + (mw / 2.0) * jitter * Math.cos(ang);
            double py = cy + (mh / 2.0) * jitter * Math.sin(ang);
            if (k == 0) {
                blob.moveTo(px, py);
            } else {
                blob.lineTo(px, py);
            }
        }
        blob.closePath();

        java.awt.geom.Area area = new java.awt.geom.Area(blob);
        java.awt.Shape prevClip = g.getClip();

        // Dark rim + body
        g.setColor(new Color(0x4a, 0x30, 0x18));
        g.fill(area);

        // Lighter soil body: the same splotch shrunk toward its center leaves a rim.
        java.awt.geom.AffineTransform shrink = java.awt.geom.AffineTransform.getTranslateInstance(cx, cy);
        shrink.scale(0.82, 0.82);
        shrink.translate(-cx, -cy);
        java.awt.geom.Area inner = area.createTransformedArea(shrink);
        g.setColor(new Color(0x65, 0x43, 0x21));
        g.fill(inner);

        // Speckles, clipped to the soil body so they stay inside the splotch.
        g.setClip(inner);
        final int cell = 5;
        for (int sy = my; sy < my + mh; sy += cell) {
            for (int sx = mx; sx < mx + mw; sx += cell) {
                int n = (int) (pseudo(seed + 991, sx * 31 + sy * 17) * 100);
                if (n < 22) {
                    g.setColor(new Color(0x3a, 0x27, 0x14)); // dark fleck
                } else if (n < 46) {
                    g.setColor(new Color(0x8a, 0x63, 0x3a)); // light fleck
                } else {
                    continue;
                }
                g.fillRect(sx, sy, 2, 2);
            }
        }

        // A subtle wet sheen highlight near the upper-left of the splotch.
        g.setColor(new Color(0x9c, 0x7a, 0x4d));
        g.fillRect((int) (cx - mw * 0.18), (int) (cy - mh * 0.22),
                Math.max(3, mw / 7), 3);

        g.setClip(prevClip);
    }

    // Small deterministic hash -> [0,1). Stable for a given (seed, k) so the mud
    // renders identically on every frame.
    private double pseudo(int seed, int k) {
        int h = seed * 1103515245 + k * 12345 + 12345;
        h ^= (h >>> 13);
        h *= 0x5bd1e995;
        h ^= (h >>> 15);
        return ((h & 0x7fffffff) % 1000) / 1000.0;
    }

    // Map a 3-letter abbreviation to its end-zone base color.
    private Color endZoneColor(String abbr) {
        switch (abbr) {
            case "DAL":
                return new Color(0x04, 0x1e, 0x42); // navy
            case "SF":
                return new Color(0xaa, 0x00, 0x00); // scarlet
            case "KC":
                return new Color(0xe3, 0x18, 0x37); // red
            default:
                return Color.decode("#1f5a22");
        }
    }

    // A readable text color for a given background (white on dark, black on light).
    private Color contrastFor(Color bg) {
        double lum = (0.299 * bg.getRed() + 0.587 * bg.getGreen() + 0.114 * bg.getBlue()) / 255.0;
        return lum > 0.6 ? Color.BLACK : Color.WHITE;
    }

    // Multiply a color by a factor (<1 darkens), for the end-zone depth band.
    private Color darker(Color c, double f) {
        return new Color(
                Math.max(0, (int) (c.getRed() * f)),
                Math.max(0, (int) (c.getGreen() * f)),
                Math.max(0, (int) (c.getBlue() * f)));
    }

}
