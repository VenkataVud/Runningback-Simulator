import java.awt.*;

/**
 * Blocker class
 * A teammate drawn as a cornflower-blue rectangle that slowly moves toward a
 * nearby defender (within a limited range of its home position) but acts as a
 * solid obstacle: the player and defenders cannot pass through it. The
 * blocking check itself reuses CollisionDetector (GUI-independent).
 *
 * @author Purdue CS
 * @version April 10, 2026
 */
class Blocker implements Sprite {

    // Current position and home position (home shifts with the line of scrimmage)
    private double x;
    private double y;
    private double startX;
    private final double startY;

    // Rectangle size
    private final int width = 40;
    private final int height = 40;

    // Slow pursuit speed and limits (smaller than defender speeds); the ranges
    // are widened so blockers engage and move more freely. MAX_RANGE_FROM_HOME is
    // intentionally large upfield so the offensive line can drive further ahead of
    // the ball rather than being tethered tightly to the line of scrimmage.
    // Speed raised so blockers can actively engage and wall off defenders rather
    // than creeping at the slowest pace.
    private static final int BLOCKER_SPEED = 3;
    private static final int ACTIVATION_RANGE = 320;
    private static final int MAX_RANGE_FROM_HOME = 220;

    public Blocker(int x, int y) {
        this.x = x;
        this.y = y;
        this.startX = x;
        this.startY = y;
    }

    // Slowly move toward the nearest defender, staying within a limited range of
    // home. The solid-obstacle behavior is enforced by the caller, which moves
    // blockers before validating defender/player steps against them.
    public void step(java.util.ArrayList<Defender> defenders) {
        Defender nearest = null;
        double nearestDist = Double.MAX_VALUE;
        for (Defender d : defenders) {
            double dist = Math.hypot(d.getX() - this.x, d.getY() - this.y);
            if (dist < nearestDist) {
                nearestDist = dist;
                nearest = d;
            }
        }
        if (nearest == null || nearestDist > ACTIVATION_RANGE) {
            return; // no defender close enough to pursue
        }

        // Proposed one-step move toward the nearest defender
        double nx = Chase.stepToward(this.x, nearest.getX(), BLOCKER_SPEED);
        double ny = Chase.stepToward(this.y, nearest.getY(), BLOCKER_SPEED);

        // Only accept the move if it stays within the limited range of home
        if (Math.hypot(nx - this.startX, ny - this.startY) <= MAX_RANGE_FROM_HOME) {
            this.x = nx;
            this.y = ny;
        }
    }

    @Override
    public void draw(Graphics2D g, double x, double y, int frameW, int frameH) {
        // Offensive lineman drawn in a New York Giants uniform (cosmetic only).
        FootballUniform.draw(g, this.x, this.y, width, height, Team.GIANTS);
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

    // Set the position (used to undo a step that would overlap a defender)
    public void setPosition(double x, double y) {
        this.x = x;
        this.y = y;
    }

    // Move the home position with the line of scrimmage and snap back to it so the
    // blocker starts the next down from a fresh formation spot.
    public void shiftOrigin(double dx) {
        this.startX += dx;
        this.x = this.startX;
        this.y = this.startY;
    }

    // Current down origin (the spot on the offensive line for this blocker)
    public double getStartX() {
        return this.startX;
    }
}
