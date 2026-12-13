/**
 * GameClock class
 * Pure logic (no GUI / no Swing) implementing a simple countdown clock for a
 * level. It can be ticked by a delta, reset, queried for expiry, and formatted
 * as an NFL-style "M:SS" string. Kept separate from GamePanel so it can be
 * unit-tested with JUnit.
 *
 * @author Purdue CS
 * @version April 10, 2026
 */
class GameClock {

    // Remaining time in milliseconds
    private long remainingMs;

    public GameClock(long totalMs) {
        this.remainingMs = totalMs;
    }

    // Advance the clock by the given number of milliseconds (never below zero)
    public void tick(long deltaMs) {
        this.remainingMs -= deltaMs;
        if (this.remainingMs < 0) {
            this.remainingMs = 0;
        }
    }

    // True once the clock has run all the way down to 0:00
    public boolean isExpired() {
        return this.remainingMs <= 0;
    }

    // Reset the clock to the given total duration
    public void reset(long totalMs) {
        this.remainingMs = totalMs;
    }

    public long getRemainingMs() {
        return this.remainingMs;
    }

    // Format as "M:SS" (e.g. 120000ms -> "2:00", 65000ms -> "1:05")
    public String format() {
        long totalSeconds = this.remainingMs / 1000;
        long minutes = totalSeconds / 60;
        long seconds = totalSeconds % 60;
        return minutes + ":" + (seconds < 10 ? "0" : "") + seconds;
    }
}
