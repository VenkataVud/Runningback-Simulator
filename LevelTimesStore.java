import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;

/**
 * LevelTimesStore class
 * Pure logic (no GUI / no Swing) that persists each level's leaderboard (player
 * names, rankings, and elapsed times) to local text files - one file per level
 * -
 * and loads them back into a LevelTimesBoard. Missing or unreadable files are
 * handled gracefully (simply treated as no records). Kept separate from
 * GamePanel so it can be unit-tested with JUnit.
 *
 * @author Purdue CS
 * @version April 10, 2026
 */
class LevelTimesStore {

    // File name pattern per level: leaderboard_level_<n>.txt
    private static final String PREFIX = "leaderboard_level_";
    private static final String SUFFIX = ".txt";

    // Field separator within a line: name|timeMs
    private static final char SEP = '|';

    // Directory holding the per-level text files
    private final String directory;

    // Default store writes/reads in the current working directory
    public LevelTimesStore() {
        this(".");
    }

    // Allow a custom directory (useful for JUnit tests with a temp dir)
    public LevelTimesStore(String directory) {
        this.directory = directory;
    }

    private File fileFor(int level) {
        return new File(directory, PREFIX + level + SUFFIX);
    }

    /*
     * Save each level's top records to its own text file (one "name|timeMs" line
     * per record, already fastest-first). Missing directories are created.
     * Returns true if all files were written; false on any I/O error (never
     * throws). A board with no levels simply writes nothing and returns true.
     */
    public boolean save(LevelTimesBoard board) {
        try {
            File dir = new File(directory);
            if (!dir.exists()) {
                dir.mkdirs();
            }
            for (int level : board.levels()) {
                try (BufferedWriter writer = new BufferedWriter(
                        new FileWriter(fileFor(level)))) {
                    for (LevelTimesBoard.TimeRecord rec : board.getTop(level)) {
                        String name = sanitize(rec.getPlayerName());
                        writer.write(name + SEP + rec.getTimeMs());
                        writer.newLine();
                    }
                }
            }
            return true;
        } catch (IOException e) {
            // Persisting is best-effort; a failure must not crash the game.
            return false;
        }
    }

    /*
     * Load every leaderboard_level_<n>.txt file in the directory into a fresh
     * LevelTimesBoard. Missing files / an unreadable directory yield an empty
     * board; malformed lines are skipped.
     */
    public LevelTimesBoard load() {
        LevelTimesBoard board = new LevelTimesBoard();
        File dir = new File(directory);
        File[] files = dir.listFiles((d, name) -> name.startsWith(PREFIX)
                && name.endsWith(SUFFIX));
        if (files == null) {
            return board;
        }
        for (File f : files) {
            int level = parseLevel(f.getName());
            if (level < 0) {
                continue;
            }
            try (BufferedReader reader = new BufferedReader(new FileReader(f))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    if (line.isEmpty()) {
                        continue;
                    }
                    int idx = line.lastIndexOf(SEP);
                    if (idx < 0) {
                        continue;
                    }
                    String name = line.substring(0, idx);
                    long timeMs;
                    try {
                        timeMs = Long.parseLong(line.substring(idx + 1).trim());
                    } catch (NumberFormatException nfe) {
                        continue;
                    }
                    board.addRecord(level, name, timeMs);
                }
            } catch (IOException e) {
                // Skip unreadable file gracefully
            }
        }
        return board;
    }

    // Extract the level number from a file name like leaderboard_level_2.txt
    private int parseLevel(String fileName) {
        try {
            int start = PREFIX.length();
            int end = fileName.length() - SUFFIX.length();
            if (end <= start) {
                return -1;
            }
            return Integer.parseInt(fileName.substring(start, end));
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    // Keep names single-line and free of the field separator.
    private String sanitize(String name) {
        if (name == null) {
            return "";
        }
        return name.replace("\n", " ").replace("\r", " ").replace(SEP, '/');
    }
}
