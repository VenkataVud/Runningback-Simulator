import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * LevelTimesBoard class
 * Pure logic (no GUI / no Swing) that records, for each level separately, the
 * player name and the elapsed time at which a level's touchdown was scored.
 * Records are ranked fastest-first and only the top 10 per level are retained.
 * Failed and skipped levels never record (the caller only records a genuine
 * level-completing touchdown). Kept separate from GamePanel so it can be
 * unit-tested with JUnit.
 *
 * @author Purdue CS
 * @version April 10, 2026
 */
class LevelTimesBoard {

    // Maximum number of records retained per level
    public static final int TOP_N = 10;

    // A single completed-level time entry
    static class TimeRecord {
        private final int level;
        private final String playerName;
        private final long timeMs;

        TimeRecord(int level, String playerName, long timeMs) {
            this.level = level;
            this.playerName = playerName;
            this.timeMs = timeMs;
        }

        public int getLevel() {
            return level;
        }

        public String getPlayerName() {
            return playerName;
        }

        public long getTimeMs() {
            return timeMs;
        }
    }

    // Records kept separately per level, each list sorted fastest-first.
    private final Map<Integer, List<TimeRecord>> byLevel = new HashMap<>();

    /*
     * Record a completed level time. Inserts then re-sorts by time (fastest
     * first) and trims to the top TOP_N. Returns true if the new record was
     * retained in the top 10, false if it was slower than all of them.
     */
    public boolean addRecord(int level, String playerName, long timeMs) {
        List<TimeRecord> list = byLevel.computeIfAbsent(level, k -> new ArrayList<>());
        TimeRecord rec = new TimeRecord(level, playerName, timeMs);
        list.add(rec);
        list.sort(Comparator.comparingLong(r -> r.timeMs));
        if (list.size() > TOP_N) {
            list.remove(list.size() - 1);
        }
        // Identity is preserved (TimeRecord does not override equals), so this
        // tells us whether our new record survived the trim.
        return list.contains(rec);
    }

    // Top records (fastest-first) for a level; empty if none.
    public List<TimeRecord> getTop(int level) {
        List<TimeRecord> list = byLevel.get(level);
        if (list == null) {
            return Collections.emptyList();
        }
        return Collections.unmodifiableList(new ArrayList<>(list));
    }

    // Number of records currently retained for a level.
    public int size(int level) {
        List<TimeRecord> list = byLevel.get(level);
        return list == null ? 0 : list.size();
    }

    // Best (fastest) record for a level, or null if none.
    public TimeRecord getBest(int level) {
        List<TimeRecord> list = byLevel.get(level);
        return (list == null || list.isEmpty()) ? null : list.get(0);
    }

    // The set of levels that currently have at least one record.
    public java.util.Set<Integer> levels() {
        return byLevel.keySet();
    }
}
