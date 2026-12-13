import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;

/**
 * FootballUniform
 *
 * Pure rendering helper (no game state) that draws a small, recognizable
 * football player - helmet, jersey with a number, and pants - scaled to fit a
 * given bounding box. The box passed in is exactly the sprite's existing
 * collision rectangle, so drawing a uniform never changes hitboxes, positions,
 * or gameplay; it only replaces the flat colored rectangles previously drawn.
 *
 * @author Purdue CS
 * @version April 10, 2026
 */
final class FootballUniform {

    private FootballUniform() {
    }

    /*
     * Draw a uniform into (x, y, w, h) for the given team. The layout is
     * proportion-based so it scales cleanly across the player (40x40), the
     * larger linemen (60x60), and the small chasers (30x30):
     * - top ~ helmet
     * - middle ~ jersey + number + shoulder pads
     * - bottom ~ pants
     */
    static void draw(Graphics2D g, double x, double y, int w, int h, Team team) {
        render(g, x, y, w, h, team, numberFor(team));
    }

    // Overload with an explicit jersey number (used by the running back's #44),
    // independent of the team's default number. Cosmetic only.
    static void draw(Graphics2D g, double x, double y, int w, int h, Team team,
            String number) {
        render(g, x, y, w, h, team, number);
    }

    private static void render(Graphics2D g, double x, double y, int w, int h,
            Team team, String number) {
        Object oldAA = g.getRenderingHint(RenderingHints.KEY_ANTIALIASING);
        Object oldStroke = g.getStroke();
        Object oldFont = g.getFont();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON);

        double left = x;
        double right = x + w;
        double top = y;
        double bottom = y + h;
        double cx = x + w / 2.0;

        // ---- Pants (bottom band) ----
        double pantsTop = top + h * 0.66;
        g.setColor(team.pants);
        g.fill(new RoundRectangle2D.Double(left + w * 0.12, pantsTop,
                w * 0.76, bottom - pantsTop, w * 0.18, w * 0.18));
        // thin inseam stripe for definition
        g.setColor(team.jersey);
        g.fillRect((int) (cx - Math.max(1, w * 0.03)), (int) (pantsTop + 1),
                Math.max(1, (int) (w * 0.06)), (int) Math.max(1, bottom - pantsTop - 2));

        // ---- Jersey (middle band) with shoulder pads ----
        double jerseyTop = top + h * 0.30;
        double jerseyBottom = pantsTop + 1;
        g.setColor(team.jersey);
        g.fill(new RoundRectangle2D.Double(left + w * 0.04, jerseyTop,
                w * 0.92, jerseyBottom - jerseyTop, w * 0.22, w * 0.22));
        // sleeves at the shoulders (slightly darker trim color)
        g.setColor(team.shoulderTrim);
        double sleeveH = (jerseyBottom - jerseyTop) * 0.55;
        g.fill(new RoundRectangle2D.Double(left, jerseyTop + (jerseyBottom - jerseyTop) * 0.08,
                w * 0.16, sleeveH, w * 0.12, w * 0.12));
        g.fill(new RoundRectangle2D.Double(right - w * 0.16,
                jerseyTop + (jerseyBottom - jerseyTop) * 0.08,
                w * 0.16, sleeveH, w * 0.12, w * 0.12));

        // number on the chest, sized to the box
        drawNumber(g, cx, (jerseyTop + jerseyBottom) / 2.0,
                w, h, team, number);

        // ---- Helmet (top dome) ----
        double helmetD = w * 0.5; // helmet diameter scaled to width
        double helmetCX = cx;
        double helmetCY = top + helmetD / 2.0 + h * 0.02;
        g.setColor(team.helmet);
        g.fill(new Ellipse2D.Double(helmetCX - helmetD / 2.0, helmetCY - helmetD / 2.0,
                helmetD, helmetD));
        // center stripe down the helmet
        g.setColor(team.helmetStripe);
        g.fill(new RoundRectangle2D.Double(helmetCX - helmetD * 0.08,
                helmetCY - helmetD / 2.0, helmetD * 0.16, helmetD,
                helmetD * 0.16, helmetD * 0.16));
        // team emblem on the side of the helmet
        drawHelmetEmblem(g, helmetCX + helmetD * 0.22, helmetCY,
                helmetD * 0.22, team);

        // facemask (grey grid over the front of the helmet)
        g.setColor(new Color(0x70, 0x70, 0x70));
        g.setStroke(new BasicStroke(Math.max(1f, (float) (w * 0.03))));
        double fmTop = helmetCY - helmetD * 0.05;
        double fmBot = helmetCY + helmetD * 0.28;
        g.drawLine((int) (helmetCX + helmetD * 0.12), (int) fmTop,
                (int) (helmetCX + helmetD * 0.12), (int) fmBot);
        g.drawLine((int) (helmetCX + helmetD * 0.30), (int) fmTop,
                (int) (helmetCX + helmetD * 0.30), (int) fmBot);
        g.drawLine((int) (helmetCX + helmetD * 0.05), (int) (fmTop + (fmBot - fmTop) * 0.5),
                (int) (helmetCX + helmetD * 0.38), (int) (fmTop + (fmBot - fmTop) * 0.5));

        // Restore prior graphics settings so field rendering is unaffected.
        g.setStroke((java.awt.Stroke) oldStroke);
        g.setFont((Font) oldFont);
        if (oldAA != null) {
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, oldAA);
        }
    }

    /*
     * Alternating arms/legs for a run cycle, scaled to any sprite box. swing is
     * -1, 0, or +1 and offsets the leading/trailing limbs; 0 renders a neutral
     * standing pose. Drawn inside (x,y,w,h) so it never affects the hitbox.
     * Cosmetic only - mirrors the running back's animation for defenders.
     */
    static void drawRunLimbs(Graphics2D g, double x, double y, int w, int h, int swing) {
        Object oldAA = g.getRenderingHint(RenderingHints.KEY_ANTIALIASING);
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON);
        Color skin = new Color(0xc6, 0x86, 0x5a);
        Color cleat = new Color(0x20, 0x20, 0x20);

        // ---- Legs ----
        double legTop = y + h * 0.72;
        double legW = w * 0.16;
        double legH = h * 0.28;
        double legA = x + w * 0.30 + swing * w * 0.12;
        double legB = x + w * 0.54 - swing * w * 0.12;
        g.setColor(skin);
        g.fillRect((int) legA, (int) legTop, (int) legW, (int) legH);
        g.fillRect((int) legB, (int) legTop, (int) legW, (int) legH);
        // Cleats at the feet
        g.setColor(cleat);
        g.fillRect((int) legA, (int) (legTop + legH), (int) (legW + w * 0.05), 3);
        g.fillRect((int) legB, (int) (legTop + legH), (int) (legW + w * 0.05), 3);

        // ---- Arms ----
        double armTop = y + h * 0.36;
        double armW = w * 0.13;
        double armH = h * 0.24;
        // Trailing arm pumps forward/back depending on the phase.
        double armBack = x + w * 0.02;
        double armBackY = armTop + swing * h * 0.06;
        g.setColor(skin);
        g.fillRect((int) armBack, (int) armBackY, (int) armW, (int) armH);
        // Leading arm pumps opposite the trailing one.
        double armFwd = x + w * 0.78;
        double armFwdY = armTop - swing * h * 0.06;
        g.fillRect((int) armFwd, (int) armFwdY, (int) armW, (int) armH);

        if (oldAA != null) {
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, oldAA);
        }
    }

    // Draw the jersey number; only when the box is large enough to be legible.
    private static void drawNumber(Graphics2D g, double cx, double cy,
            int w, int h, Team team, String number) {
        if (w < 34) {
            return; // too small for a clean digit (keeps chasers tidy)
        }
        int fontSize = (int) Math.max(8, w * 0.34);
        g.setColor(team.number);
        g.setFont(new Font("SansSerif", Font.BOLD, fontSize));
        String label = number;
        java.awt.FontMetrics fm = g.getFontMetrics();
        int tx = (int) (cx - fm.stringWidth(label) / 2.0);
        int ty = (int) (cy + fm.getAscent() / 2.0 - 1);
        g.drawString(label, tx, ty);
    }

    // A representative jersey number per team (purely cosmetic).
    private static String numberFor(Team team) {
        switch (team) {
            case GIANTS:
                return "1";
            case COWBOYS:
                return "88";
            case NINERS:
                return "80";
            case CHIEFS:
                return "15";
            default:
                return "0";
        }
    }

    // Small team emblem drawn on the side of the helmet.
    private static void drawHelmetEmblem(Graphics2D g, double cx, double cy,
            double r, Team team) {
        if (team == Team.COWBOYS) {
            // white five-point star
            g.setColor(Color.WHITE);
            g.fill(star(cx, cy, r, 5));
        } else if (team == Team.CHIEFS) {
            // red arrowhead triangle
            g.setColor(new Color(0xE3, 0x18, 0x37));
            Path2D p = new Path2D.Double();
            p.moveTo(cx, cy + r);
            p.lineTo(cx - r, cy - r);
            p.lineTo(cx + r, cy - r);
            p.closePath();
            g.fill(p);
        } else if (team == Team.NINERS) {
            // gold "SF"-style oval accent
            g.setColor(new Color(0xD7, 0xA2, 0x2A));
            g.fill(new Ellipse2D.Double(cx - r * 0.8, cy - r * 0.6, r * 1.6, r * 1.2));
        }
        // Giants use the red helmet stripe already drawn; no extra emblem needed.
    }

    // Build a five-point star polygon centered at (cx, cy) with outer radius r.
    private static Path2D star(double cx, double cy, double r, int points) {
        Path2D star = new Path2D.Double();
        double inner = r * 0.4;
        double step = Math.PI / points;
        double rot = -Math.PI / 2.0;
        for (int i = 0; i < points * 2; i++) {
            double rad = (i % 2 == 0) ? r : inner;
            double a = rot + i * step;
            double px = cx + rad * Math.cos(a);
            double py = cy + rad * Math.sin(a);
            if (i == 0) {
                star.moveTo(px, py);
            } else {
                star.lineTo(px, py);
            }
        }
        star.closePath();
        return star;
    }
}
