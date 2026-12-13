import java.awt.*;

/**
 * Chaser class
 * A smaller, faster defender that actively chases the player. Reuses the same
 * tackle/reset contract as the linemen (Defender). No new collision logic.
 *
 * @author Purdue CS
 * @version April 10, 2026
 */
class Chaser implements Defender {

    // Top-left position and starting position (for downs resets)
    private double x;
    private double y;
    private double startX;
    private final double startY;

    // Rectangle size (smaller than both the player and the linemen)
    private final int width = 30;
    private final int height = 30;

    // Chase speed - faster than the patrolling linemen (3)
    private final int chaseSpeed = 4;

    // Current chase target (the player's position), set each step by the GUI
    private double targetX;
    private double targetY;

    // Whether the chaser is frozen due to a tackle
    private boolean tackled = false;

    // Speed scaling for later levels (1.0 = normal)
    private double speedMult = 1.0;

    // Opponent uniform for this level (default Cowboys; set by the GUI per level)
    private Team team = Team.COWBOYS;

    @Override
    public void setTeam(Team team) {
        this.team = team;
    }

    // Non-linemen (chasers) are slowed 20% and their pursuit is delayed at the
    // start of each down so the player gets a brief head start.
    private static final double SPEED_FACTOR = 0.8; // 20% slower
    private static final int PURSUIT_DELAY_FRAMES = 16; // ~1s at 64ms/frame
    private int pursuitDelay = PURSUIT_DELAY_FRAMES;

    // When true the chaser is in mud and moves at 50% speed
    private boolean inMud = false;

    // ---- Run-cycle animation state (cosmetic only) ----
    private double animLastX = Double.NaN;
    private double animLastY = Double.NaN;
    private int animTick = 0;

    public Chaser(int x, int y) {
        this.x = x;
        this.y = y;
        this.startX = x;
        this.startY = y;
        this.targetX = x;
        this.targetY = y;
    }

    // Update the position being chased (the player)
    public void setChaseTarget(double tx, double ty) {
        this.targetX = tx;
        this.targetY = ty;
    }

    // Draws the chaser in the current opponent's uniform with a run-cycle
    // animation (cosmetic; the width/height rectangle is still the hitbox)
    @Override
    public void draw(Graphics2D g, double x, double y, int frameW, int frameH) {
        // Detect motion from the requested position vs the previous frame
        boolean moving = !Double.isNaN(animLastX)
                && (Math.abs(x - animLastX) > 0.001 || Math.abs(y - animLastY) > 0.001);
        animLastX = x;
        animLastY = y;
        if (moving) {
            animTick++;
        }

        this.x = x;
        this.y = y;

        // Keep the entire chaser inside the field so it never spawns or moves
        // off-screen (e.g. when the formation shifts near the sideline/end zone).
        int margin = TouchdownDetector.MARGIN;
        this.x = Math.max(margin, Math.min(this.x, frameW - margin - width));
        this.y = Math.max(margin, Math.min(this.y, frameH - margin - height));

        FootballUniform.draw(g, this.x, this.y, width, height, team);

        // Alternate arms/legs only while actively chasing (freeze when tackled or
        // stationary). swing of 0 is the neutral standing pose.
        int swing = 0;
        if (moving && !tackled) {
            swing = ((animTick / 5) % 2 == 0) ? 1 : -1;
        }
        FootballUniform.drawRunLimbs(g, this.x, this.y, width, height, swing);
    }

    // Move toward the player one step using the GUI-independent chase logic
    @Override
    public void step() {
        if (!tackled) {
            // Hold pursuit for ~1 second at the start of each down
            if (pursuitDelay > 0) {
                pursuitDelay--;
                return;
            }
            double mudFactor = inMud ? 0.5 : 1.0;
            double effSpeed = Math.max(1, chaseSpeed * speedMult * SPEED_FACTOR * mudFactor);
            this.x = Chase.stepToward(this.x, targetX, effSpeed);
            this.y = Chase.stepToward(this.y, targetY, effSpeed);
        }
    }

    // Toggle the mud slow-down (50% speed while in mud)
    @Override
    public void setInMud(boolean inMud) {
        this.inMud = inMud;
    }

    @Override
    public void setSpeedMultiplier(double mult) {
        this.speedMult = mult;
    }

    @Override
    public void setPosition(double x, double y) {
        this.x = x;
        this.y = y;
    }

    @Override
    public void shiftOrigin(double dx) {
        this.startX += dx;
    }

    @Override
    public double getStartX() {
        return this.startX;
    }

    @Override
    public double getX() {
        return this.x;
    }

    @Override
    public double getY() {
        return this.y;
    }

    @Override
    public int getWidth() {
        return this.width;
    }

    @Override
    public int getHeight() {
        return this.height;
    }

    @Override
    public boolean isTackled() {
        return this.tackled;
    }

    @Override
    public void setTackled(boolean tackled) {
        this.tackled = tackled;
    }

    @Override
    public void resetPosition() {
        this.x = startX;
        this.y = startY;
        this.tackled = false;
        // Re-arm the start-of-down pursuit delay
        this.pursuitDelay = PURSUIT_DELAY_FRAMES;
    }
}
