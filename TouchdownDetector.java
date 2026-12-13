/**
 * TouchdownDetector class
 * Pure logic (no GUI / no Swing) that decides whether a player rectangle has
 * entered the right-side end zone. Kept separate from GamePanel so it can be
 * unit-tested with JUnit.
 *
 * @author Purdue CS
 * @version April 10, 2026
 */
class TouchdownDetector {

    // Sideline inset - must match the margin used to draw the field.
    public static final int MARGIN = 30;

    // Width of the right-side end zone - must match the field rendering.
    public static final int END_ZONE_WIDTH = 80;

    /*
     * Returns true once the player's CENTER crosses into the end zone (and is
     * still within the field vertically). Using the center (instead of the
     * leading edge) lets the player move smoothly into the end zone before the
     * touchdown is registered.
     */
    public static boolean isTouchdown(double playerX, double playerY,
            int playerW, int playerH, int frameW, int frameH) {
        int endZoneLeft = frameW - MARGIN - END_ZONE_WIDTH;
        int fieldTop = MARGIN;
        int fieldBottom = frameH - MARGIN;

        double centerX = playerX + playerW / 2.0;
        double centerY = playerY + playerH / 2.0;

        boolean horizontallyInEndZone = centerX >= endZoneLeft;
        boolean verticallyInField = centerY >= fieldTop && centerY <= fieldBottom;

        return horizontallyInEndZone && verticallyInField;
    }
}
