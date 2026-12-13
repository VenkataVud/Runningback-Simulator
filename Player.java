import java.awt.*;

/**
 * Player class
 * Represents the player as a solid blue rectangle.
 * Stores x and y coordinates so movement can be implemented later.
 *
 * @author Purdue CS
 * @version April 10, 2026
 */
class Player implements Sprite {

    // Player position and starting position (for downs resets)
    private double x;
    private double y;
    private double startX;
    private final double startY;

    // Rectangle size
    private final int width = 40;
    private final int height = 40;

    // Field margin (sideline inset) used to keep the player inside the field
    private static final int MARGIN = 30;

    // Movement speed (pixels per update): base value, halved while in mud
    private static final int SPEED_NORMAL = 5;
    private static final int SPEED_MUD = 2;
    private int speed = SPEED_NORMAL;

    // Whether a touchdown has been scored (freezes movement)
    private boolean touchdown = false;

    // Whether the player is currently standing in a mud patch
    private boolean inMud = false;

    // Whether the player has been tackled (freezes movement)
    private boolean tackled = false;

    // ---- Run-cycle animation state (cosmetic only) ----
    // Tracks the previous requested position to detect motion, and a tick counter
    // that drives the alternating arm/leg pose. None of this affects the hitbox.
    private double animLastX = Double.NaN;
    private double animLastY = Double.NaN;
    private int animTick = 0;

    public Player(int x, int y) {
        this.x = x;
        this.y = y;
        this.startX = x;
        this.startY = y;
    }

    // Restore the player to its starting position for the next down / level
    public void resetPosition() {
        this.x = startX;
        this.y = startY;
        this.tackled = false;
        this.touchdown = false;
        this.inMud = false;
        this.speed = SPEED_NORMAL;
    }

    // Movement methods - update position so movement can be applied each frame.
    // When a touchdown has occurred, movement is stopped.
    public void moveUp() {
        if (!touchdown && !tackled) {
            this.y -= speed;
        }
    }

    public void moveDown() {
        if (!touchdown && !tackled) {
            this.y += speed;
        }
    }

    public void moveLeft() {
        if (!touchdown && !tackled) {
            this.x -= speed;
        }
    }

    public void moveRight() {
        if (!touchdown && !tackled) {
            this.x += speed;
        }
    }

    public boolean isTackled() {
        return this.tackled;
    }

    public void setTackled(boolean tackled) {
        this.tackled = tackled;
    }

    // Set the position (used to undo movement blocked by a teammate blocker)
    public void setPosition(double x, double y) {
        this.x = x;
        this.y = y;
    }

    // Shift the down's origin (line of scrimmage) for this sprite by dx
    public void shiftOrigin(double dx) {
        this.startX += dx;
    }

    // Current down origin (line of scrimmage)
    public double getStartX() {
        return this.startX;
    }

    // Accessors used by touchdown detection
    public int getWidth() {
        return this.width;
    }

    public int getHeight() {
        return this.height;
    }

    public boolean isTouchdown() {
        return this.touchdown;
    }

    public void setTouchdown(boolean touchdown) {
        this.touchdown = touchdown;
    }

    public boolean isInMud() {
        return this.inMud;
    }

    // Toggle mud slowdown: half speed while in mud, normal speed otherwise
    public void setInMud(boolean inMud) {
        this.inMud = inMud;
        this.speed = inMud ? SPEED_MUD : SPEED_NORMAL;
    }

    // Draws the running back in a Giants #44 uniform carrying a football, with a
    // simple run-cycle animation. Clamped to the field; the clamped rectangle is
    // still the exact collision box (animation is purely cosmetic).
    @Override
    public void draw(Graphics2D g, double x, double y, int frameW, int frameH) {
        // Detect motion by comparing the requested position to the previous frame.
        boolean moving = !Double.isNaN(animLastX)
                && (Math.abs(x - animLastX) > 0.001 || Math.abs(y - animLastY) > 0.001);
        animLastX = x;
        animLastY = y;
        if (moving) {
            animTick++;
        }

        this.x = x;
        this.y = y;

        // Keep the entire rectangle within the field boundaries (incl. end zone)
        double minX = MARGIN;
        double minY = MARGIN;
        double maxX = frameW - MARGIN - width;
        double maxY = frameH - MARGIN - height;
        this.x = Math.max(minX, Math.min(this.x, maxX));
        this.y = Math.max(minY, Math.min(this.y, maxY));

        // Draw the running back in a New York Giants uniform with jersey #44.
        FootballUniform.draw(g, this.x, this.y, width, height, Team.GIANTS, "44");

        // Running animation: alternate arms and legs. Freeze to a neutral stance
        // when the RB is not moving (also holds still when tackled or scored).
        int swing = 0;
        if (moving && !tackled && !touchdown) {
            swing = ((animTick / 5) % 2 == 0) ? 1 : -1;
        }
        drawRunLimbs(g, swing);
        drawFootball(g);
    }

    // Alternating arms/legs for the run cycle. swing is -1, 0, or +1 and offsets
    // the leading/trailing limbs; 0 renders the neutral standing pose. Drawn
    // inside the collision box, so hitboxes are unchanged.
    private void drawRunLimbs(Graphics2D g, int swing) {
        Object oldAA = g.getRenderingHint(RenderingHints.KEY_ANTIALIASING);
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON);
        double left = this.x;
        double top = this.y;
        Color skin = new Color(0xc6, 0x86, 0x5a);
        Color cleat = new Color(0x20, 0x20, 0x20);

        // ---- Legs ----
        double legTop = top + height * 0.72;
        double legW = width * 0.16;
        double legH = height * 0.28;
        // Two legs split from the center; swing pushes one forward, one backward.
        double legA = left + width * 0.30 + swing * width * 0.12;
        double legB = left + width * 0.54 - swing * width * 0.12;
        g.setColor(skin);
        g.fillRect((int) legA, (int) legTop, (int) legW, (int) legH);
        g.fillRect((int) legB, (int) legTop, (int) legW, (int) legH);
        // Cleats at the feet
        g.setColor(cleat);
        g.fillRect((int) legA, (int) (legTop + legH), (int) (legW + width * 0.05), 3);
        g.fillRect((int) legB, (int) (legTop + legH), (int) (legW + width * 0.05), 3);

        // ---- Arms ----
        double armTop = top + height * 0.36;
        double armW = width * 0.13;
        double armH = height * 0.24;
        // Trailing arm pumps back on one phase, forward on the other.
        double armBack = left + width * 0.02;
        double armBackY = armTop + swing * height * 0.06;
        g.setColor(skin);
        g.fillRect((int) armBack, (int) armBackY, (int) armW, (int) armH);
        // Leading (ball) arm stays forward to cradle the football.
        double armFwd = left + width * 0.78;
        g.fillRect((int) armFwd, (int) (armTop - height * 0.02),
                (int) armW, (int) armH);

        if (oldAA != null) {
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, oldAA);
        }
    }

    // A football tucked in front of the runner's torso (inside the hitbox).
    private void drawFootball(Graphics2D g) {
        Object oldAA = g.getRenderingHint(RenderingHints.KEY_ANTIALIASING);
        Object oldStroke = g.getStroke();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON);
        double left = this.x;
        double top = this.y;
        double bw = width * 0.42;
        double bh = height * 0.26;
        double bx = left + width * 0.50;
        double by = top + height * 0.46;

        // Ball body
        g.setColor(new Color(0x8b, 0x45, 0x13));
        g.fill(new java.awt.geom.Ellipse2D.Double(bx, by, bw, bh));
        // White laces / stripes
        g.setColor(Color.WHITE);
        g.setStroke(new java.awt.BasicStroke(Math.max(1f, (float) (width * 0.04))));
        g.drawLine((int) (bx + bw * 0.30), (int) (by + bh * 0.5),
                (int) (bx + bw * 0.70), (int) (by + bh * 0.5));

        g.setStroke((java.awt.Stroke) oldStroke);
        if (oldAA != null) {
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, oldAA);
        }
    }

    @Override
    public double getX() {
        return this.x;
    }

    @Override
    public double getY() {
        return this.y;
    }
}
