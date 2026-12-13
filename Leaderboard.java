import java.util.ArrayList;
import java.util.List;

/**
 * Leaderboard class
 * Pure logic (no GUI / no Swing) that records completed-game results. A win is
 * only eligible for a leaderboard entry if no levels were skipped during that
 * run. Kept separate from GamePanel so it can be unit-tested with JUnit.
 *
 * @author Purdue CS
 * @version April 10, 2026
 */
class Leaderboard {

    // A single recorded win
    static class Entry {
        final int level;

        Entry(int level) {
            this.level = level;
        }

        int getLevel() {
            return level;
        }
    }

    private final List<Entry> entries = new ArrayList<>();

    /*
     * Record a win for the given final level. If skipUsed is true the run
     * bypassed one or more levels and is therefore NOT eligible for a record,
     * so nothing is stored and false is returned. Otherwise the entry is stored
     * and true is returned.
     */
    public boolean recordWin(int level, boolean skipUsed) {
        if (skipUsed) {
            return false;
        }
        entries.add(new Entry(level));
        return true;
    }

    // Number of leaderboard entries currently stored
    public int size() {
        return entries.size();
    }

    // The entry at index i (for inspection / testing)
    public Entry get(int i) {
        return entries.get(i);
    }
}
