/**
 * Patrol class
 * Pure logic (no GUI / no Swing) for up/down patrolling movement. Decides the
 * next position and direction of a moving object that bounces between a top
 * and bottom bound, so it can be unit-tested with JUnit.
 *
 * @author Purdue CS
 * @version April 10, 2026
 */
class Patrol {

    /**
     * Returns true when a rectangle of the given height, placed at newY, would
     * cross either the top or bottom of its patrol area.
     */
    public static boolean shouldReverse(double newY, double height,
            double topBound, double bottomBound) {
        return newY <= topBound || (newY + height) >= bottomBound;
    }

    /**
     * Applies one patrol step. Returns the new y coordinate and writes the
     * (possibly flipped) direction back into direction[0].
     * direction: +1 = moving down, -1 = moving up.
     */
    public static double step(double y, int speed, double height,
            double topBound, double bottomBound, int[] direction) {
        double newY = y + speed * direction[0];
        if (shouldReverse(newY, height, topBound, bottomBound)) {
            direction[0] = -direction[0];
            newY = y + speed * direction[0];
        }
        return newY;
    }
}
