/**
 * MudPatch class
 * Pure logic (no GUI / no Swing) representing a rectangular mud region on the
 * field. Provides an overlap test against a player rectangle so it can be
 * unit-tested with JUnit.
 *
 * @author Purdue CS
 * @version April 10, 2026
 */
class MudPatch {

    private final double x;
    private final double y;
    private final double width;
    private final double height;

    public MudPatch(double x, double y, double width, double height) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
    }

    public double getX() {
        return this.x;
    }

    public double getY() {
        return this.y;
    }

    public double getWidth() {
        return this.width;
    }

    public double getHeight() {
        return this.height;
    }

    /*
     * Returns true if the player rectangle (axis-aligned) overlaps this mud
     * patch. Standard AABB intersection test, kept GUI-independent.
     */
    public boolean overlaps(double playerX, double playerY,
            double playerW, double playerH) {
        return playerX < this.x + this.width
                && playerX + playerW > this.x
                && playerY < this.y + this.height
                && playerY + playerH > this.y;
    }
}
