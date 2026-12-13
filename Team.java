import java.awt.Color;

/**
 * Team enum
 *
 * Holds the uniform color palettes for each NFL team represented in the game,
 * used by {@link FootballUniform} to draw recognizable jerseys, helmets and
 * pants. This is purely visual data; it carries no gameplay state.
 *
 * Offense (running back + offensive line) always wears the Giants palette.
 * Defenders wear Cowboys (Level 1), 49ers (Level 2), or Chiefs (Level 3).
 *
 * @author Purdue CS
 * @version April 10, 2026
 */
enum Team {

    // New York Giants: blue helmet/jersey, red stripe, grey pants, white number
    GIANTS(
            new Color(0x0B, 0x22, 0x65), // helmet (royal blue)
            new Color(0xA7, 0x19, 0x30), // helmet stripe (giant red)
            new Color(0x0B, 0x22, 0x65), // jersey (royal blue)
            new Color(0xA7, 0x19, 0x30), // shoulder trim (red)
            new Color(0xA5, 0xAC, 0xAF), // pants (silver-grey)
            Color.WHITE), // number

    // Dallas Cowboys: navy helmet with a white star, white jersey, silver pants
    COWBOYS(
            new Color(0x04, 0x1E, 0x42), // helmet (navy)
            Color.WHITE, // helmet stripe (silver-white)
            new Color(0xF2, 0xF2, 0xF2), // jersey (white)
            new Color(0x04, 0x1E, 0x42), // shoulder trim (navy)
            new Color(0xA5, 0xAC, 0xAF), // pants (silver)
            new Color(0x04, 0x1E, 0x42)), // number (navy)

    // San Francisco 49ers: red helmet/jersey, gold trim, white pants
    NINERS(
            new Color(0xAA, 0x00, 0x00), // helmet (scarlet)
            new Color(0xD7, 0xA2, 0x2A), // helmet stripe (gold)
            new Color(0xAA, 0x00, 0x00), // jersey (scarlet)
            new Color(0xD7, 0xA2, 0x2A), // shoulder trim (gold)
            Color.WHITE, // pants (white)
            Color.WHITE), // number (white)

    // Kansas City Chiefs: white helmet with a red arrowhead, red jersey, gold trim
    CHIEFS(
            Color.WHITE, // helmet (white)
            new Color(0xE3, 0x18, 0x37), // helmet stripe (red)
            new Color(0xE3, 0x18, 0x37), // jersey (red)
            new Color(0xFF, 0xB8, 0x1C), // shoulder trim (gold)
            Color.WHITE, // pants (white)
            Color.WHITE); // number (white)

    final Color helmet;
    final Color helmetStripe;
    final Color jersey;
    final Color shoulderTrim;
    final Color pants;
    final Color number;

    Team(Color helmet, Color helmetStripe, Color jersey,
            Color shoulderTrim, Color pants, Color number) {
        this.helmet = helmet;
        this.helmetStripe = helmetStripe;
        this.jersey = jersey;
        this.shoulderTrim = shoulderTrim;
        this.pants = pants;
        this.number = number;
    }
}
