/**
 * Defender interface
 * Common contract for any defensive sprite (linemen, chasers) so tackle and
 * reset logic in the GUI can treat them uniformly.
 *
 * @author Purdue CS
 * @version April 10, 2026
 */
public interface Defender extends Sprite {

    int getWidth();

    int getHeight();

    boolean isTackled();

    void setTackled(boolean tackled);

    void resetPosition();

    // Advance this defender's own movement for one game step
    void step();

    // Scale this defender's speed (used to make defenders faster in later levels)
    void setSpeedMultiplier(double mult);

    // Set the position (used to undo movement blocked by a teammate blocker)
    void setPosition(double x, double y);

    // Shift this defender's down origin (line of scrimmage) by dx
    void shiftOrigin(double dx);

    // This defender's down origin (line of scrimmage) x - used to clamp the
    // formation so nothing is repositioned off the field after a tackle
    double getStartX();

    // Set the opponent uniform/team for this level (cosmetic only)
    void setTeam(Team team);

    // Toggle the mud state (defenders slow down by 50% while in mud)
    void setInMud(boolean inMud);
}
