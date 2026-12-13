/**
 * CollisionDetector class
 * Pure logic (no GUI / no Swing) for axis-aligned rectangle overlap. Kept
 * separate from the GUI so it can be unit-tested with JUnit.
 *
 * @author Purdue CS
 * @version April 10, 2026
 */
class CollisionDetector {

    /*
     * Returns true if two axis-aligned rectangles overlap.
     */
    public static boolean rectanglesOverlap(double x1, double y1, double w1, double h1,
            double x2, double y2, double w2, double h2) {
        return x1 < x2 + w2
                && x1 + w1 > x2
                && y1 < y2 + h2
                && y1 + h1 > y2;
    }
}
