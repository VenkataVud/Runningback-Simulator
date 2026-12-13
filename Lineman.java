import java.awt.*;

/**
 * Lineman class
 * A defensive lineman drawn as a solid red rectangle, larger than the player.
 * Automatically patrols up and down within a limited vertical area at a speed
 * slower than the player. No tackling, collisions, or chasing yet.
 *
 * @author Purdue CS
 * @version April 10, 2026
 */
class Lineman implements Defender {

    // Top-left position and starting position (for downs resets)
    private double x;
    private double y;
    private double startX;
    private final double startY;

    // Rectangle size (larger than the player's 40x40)
    private final int width = 60;
    private final int height = 60;

    // Patrol speed - slower than the player's normal speed (5)
    private final int patrolSpeed = 3;

    // Patrol area (y bounds within which the lineman moves up and down)
    private final double topBound;
    private final double bottomBound;

    // Extra vertical patrol range so linemen move more freely (clamped to field)
    private static final int PATROL_BOOST = 40;
    private static final int FIELD_TOP = TouchdownDetector.MARGIN;
    private static final int FIELD_BOTTOM = 570;

    // +1 = moving down, -1 = moving up
    private final int[] direction = { 1 };

    // Whether the lineman is frozen due to a tackle
    private boolean tackled = false;

    // ---- Run-cycle animation state (cosmetic only) ----
    // Tracks the previous requested position to detect motion and a tick counter
    // for the alternating arm/leg pose. No effect on the hitbox or patrol logic.
    private double animLastX = Double.NaN;
    private double animLastY = Double.NaN;
    private int animTick = 0;

    // Speed scaling for later levels (1.0 = normal)
    private double speedMult = 1.0;

    // Opponent uniform for this level (default Cowboys; set by the GUI per level)
    private Team team = Team.COWBOYS;

    @Override
    public void setTeam(Team team) {
        this.team = team;
    }

    // When true the lineman is in mud and moves at 50% speed
    private boolean inMud = false;

    public Lineman(int x, int y, int topBound, int bottomBound) {
        this.x = x;
        this.y = y;
        this.startX = x;
        this.startY = y;
        // Widen the patrol range, but keep it clamped inside the field
        this.topBound = Math.max(FIELD_TOP, topBound - PATROL_BOOST);
        this.bottomBound = Math.min(FIELD_BOTTOM, bottomBound + PATROL_BOOST);
    }

    // Restore the lineman to its starting position for the next down
    public void resetPosition() {
        this.x = startX;
        this.y = startY;
        this.tackled = false;
        this.direction[0] = 1;
    }

    // Draws the lineman in the current opponent's uniform with a run-cycle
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

        FootballUniform.draw(g, this.x, this.y, width, height, team);

        // Alternate arms/legs only while actively patrolling (freeze when tackled
        // or stationary). swing of 0 is the neutral standing pose.
        int swing = 0;
        if (moving && !tackled) {
            swing = ((animTick / 5) % 2 == 0) ? 1 : -1;
        }
        FootballUniform.drawRunLimbs(g, this.x, this.y, width, height, swing);
    }

    // Advance the patrol one step; only patrol while not tackled
    @Override
    public void step() {
        if (!tackled) {
            double mudFactor = inMud ? 0.5 : 1.0;
            int effSpeed = Math.max(1, (int) Math.round(patrolSpeed * speedMult * mudFactor));
            this.y = Patrol.step(this.y, effSpeed, height, topBound, bottomBound, direction);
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

    public boolean isTackled() {
        return this.tackled;
    }

    public void setTackled(boolean tackled) {
        this.tackled = tackled;
    }

    @Override
    public double getX() {
        return this.x;
    }

    @Override
    public double getY() {
        return this.y;
    }

    public int getWidth() {
        return this.width;
    }

    public int getHeight() {
        return this.height;
    }
}
