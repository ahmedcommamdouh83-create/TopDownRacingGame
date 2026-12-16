package ui;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.TextAlignment;
import track.GameEvent;

/** Particles and floating text shown when something happens on the track. */
public class EffectsLayer {

    private static class Particle {
        double x;
        double y;
        double vx;
        double vy;
        double life;
        double maxLife;
        double size;
        Color color;
    }

    private static class FloatingText {
        double x;
        double y;
        double life;
        String text;
        Color color;
    }

    private final List<Particle> particles = new ArrayList<>();
    private final List<FloatingText> texts = new ArrayList<>();
    private final Random random = new Random();

    public void spawn(GameEvent event) {
        double x = event.getX();
        double y = event.getY();
        switch (event.getType()) {
            case BONUS:
                burst(x, y, 26, 160, 3.5, Color.web("#ffd54f"), Color.web("#fff8e1"));
                text(x, y - 10, "+1 STAR", Color.web("#ffd740"));
                break;
            case BOOST:
                burst(x, y, 18, 140, 3, Color.web("#18ffff"), Color.web("#e0f7fa"));
                text(x, y - 10, "BOOST!", Color.web("#18ffff"));
                break;
            case CRASH:
                burst(x, y, 16, 120, 3, Color.web("#ff7043"), Color.web("#9e9e9e"));
                text(x, y - 10, "CRASH!", Color.web("#ff5252"));
                break;
            case OIL:
                burst(x, y, 12, 70, 4, Color.web("#212121"), Color.web("#7e57c2"));
                text(x, y - 10, "SLIP!", Color.web("#b388ff"));
                break;
            case LAP:
                text(x, y - 20, "LAP " + event.getPlayer().getVehicle().getLap(), Color.WHITE);
                break;
            default:
                break;
        }
    }

    /** Small trail behind a boosted vehicle. */
    public void trail(double x, double y, double headingDeg, boolean boosted, boolean sliding) {
        double rad = Math.toRadians(headingDeg);
        double bx = x - Math.cos(rad) * 18;
        double by = y - Math.sin(rad) * 18;
        if (boosted) {
            Particle p = particle(bx, by, Color.web(random.nextBoolean() ? "#ffab40" : "#40c4ff"), 2.5);
            p.vx = -Math.cos(rad) * 60 + (random.nextDouble() - 0.5) * 40;
            p.vy = -Math.sin(rad) * 60 + (random.nextDouble() - 0.5) * 40;
            p.maxLife = 0.4;
            p.life = 0.4;
            particles.add(p);
        }
        if (sliding) {
            Particle p = particle(bx, by, Color.web("#bdbdbd"), 4);
            p.vx = (random.nextDouble() - 0.5) * 30;
            p.vy = (random.nextDouble() - 0.5) * 30;
            p.maxLife = 0.6;
            p.life = 0.6;
            particles.add(p);
        }
    }

    private Particle particle(double x, double y, Color color, double size) {
        Particle p = new Particle();
        p.x = x;
        p.y = y;
        p.color = color;
        p.size = size;
        return p;
    }

    private void burst(double x, double y, int count, double speed, double size, Color a, Color b) {
        for (int i = 0; i < count; i++) {
            double angle = random.nextDouble() * Math.PI * 2;
            double v = speed * (0.3 + random.nextDouble() * 0.7);
            Particle p = particle(x, y, random.nextBoolean() ? a : b, size * (0.6 + random.nextDouble()));
            p.vx = Math.cos(angle) * v;
            p.vy = Math.sin(angle) * v;
            p.maxLife = 0.5 + random.nextDouble() * 0.5;
            p.life = p.maxLife;
            particles.add(p);
        }
    }

    private void text(double x, double y, String value, Color color) {
        FloatingText t = new FloatingText();
        t.x = x;
        t.y = y;
        t.text = value;
        t.color = color;
        t.life = 1.0;
        texts.add(t);
    }

    public void update(double dt) {
        Iterator<Particle> it = particles.iterator();
        while (it.hasNext()) {
            Particle p = it.next();
            p.life -= dt;
            if (p.life <= 0) {
                it.remove();
                continue;
            }
            p.x += p.vx * dt;
            p.y += p.vy * dt;
            p.vx *= 0.94;
            p.vy *= 0.94;
        }
        Iterator<FloatingText> tt = texts.iterator();
        while (tt.hasNext()) {
            FloatingText t = tt.next();
            t.life -= dt;
            t.y -= 30 * dt;
            if (t.life <= 0) {
                tt.remove();
            }
        }
    }

    public void draw(GraphicsContext gc) {
        for (Particle p : particles) {
            double alpha = Math.max(0, p.life / p.maxLife);
            gc.setFill(Color.color(p.color.getRed(), p.color.getGreen(), p.color.getBlue(), alpha));
            gc.fillOval(p.x - p.size / 2, p.y - p.size / 2, p.size, p.size);
        }
        gc.setTextAlign(TextAlignment.CENTER);
        gc.setFont(Font.font("Arial", FontWeight.EXTRA_BOLD, 16));
        for (FloatingText t : texts) {
            double alpha = Math.max(0, Math.min(1, t.life));
            gc.setFill(Color.color(0, 0, 0, alpha * 0.6));
            gc.fillText(t.text, t.x + 1.5, t.y + 1.5);
            gc.setFill(Color.color(t.color.getRed(), t.color.getGreen(), t.color.getBlue(), alpha));
            gc.fillText(t.text, t.x, t.y);
        }
        gc.setTextAlign(TextAlignment.LEFT);
    }
}
