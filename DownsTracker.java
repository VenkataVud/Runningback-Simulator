/**
 * DownsTracker class
 * Pure logic (no GUI / no Swing) that tracks the four-downs-per-level rule.
 * Each tackle advances the down; a tackle on fourth down ends the game.
 * Kept separate from the GUI so it can be unit-tested with JUnit.
 *
 * @author Purdue CS
 * @version April 10, 2026
 */
class DownsTracker {

    public static final int MAX_DOWNS = 4;

    private int down = 1;
    private boolean gameOver = false;

    // Current down (1-4)
    public int getDown() {
        return this.down;
    }

    // True once a tackle on fourth down has occurred
    public boolean isGameOver() {
        return this.gameOver;
    }

    /*
     * Records a tackle. Returns true if this tackle ends the game
     * (fourth-down tackle); otherwise the down advances by one.
     */
    public boolean recordTackle() {
        if (this.down >= MAX_DOWNS) {
            this.gameOver = true;
            return true;
        }
        this.down++;
        return false;
    }

    // Resets to 1st down (e.g. for a new level or after a touchdown)
    public void reset() {
        this.down = 1;
        this.gameOver = false;
    }
}
