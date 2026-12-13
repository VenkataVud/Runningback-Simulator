/**
 * Chase class
 * Pure logic (no GUI / no Swing) for tracking movement: move a coordinate one
 * step toward a target. Kept separate from the GUI so it can be unit-tested
 * with JUnit.
 *
 * @author Purdue CS
 * @version April 10, 2026
 */
class Chase {

    /*
     * Returns the next value moving current toward target by at most `speed`.
     */
    public static double stepToward(double current, double target, double speed) {
        double diff = target - current;
        if (Math.abs(diff) <= speed) {
            return target;
        }
        return current + Math.signum(diff) * speed;
    }
}
