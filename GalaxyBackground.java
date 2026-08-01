import javafx.animation.AnimationTimer;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.paint.RadialGradient;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.Stop;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class GalaxyBackground extends Canvas {
    private final List<Star> stars = new ArrayList<>();
    private final List<Planet> planets = new ArrayList<>();
    private final Random random = new Random();
    private AnimationTimer timer;
    private double time = 0;

    public GalaxyBackground(double width, double height) {
        super(width, height);
        initStars();
        initPlanets();
        startAnimation();
    }

    private void initStars() {
        for (int i = 0; i < 200; i++) {
            stars.add(new Star(
                random.nextDouble() * getWidth(),
                random.nextDouble() * getHeight(),
                random.nextDouble() * 2 + 0.5,
                random.nextDouble() * 0.5 + 0.5,
                random.nextDouble() * 2
            ));
        }
    }

    private void initPlanets() {
        planets.add(new Planet(100, 150, 40, Color.rgb(138, 43, 226, 0.3), 0.5));
        planets.add(new Planet(500, 400, 60, Color.rgb(30, 144, 255, 0.25), 0.3));
        planets.add(new Planet(300, 500, 35, Color.rgb(255, 105, 180, 0.2), 0.7));
    }

    private void startAnimation() {
        timer = new AnimationTimer() {
            @Override
            public void handle(long now) {
                time += 0.005;
                draw();
            }
        };
        timer.start();
    }

    private void draw() {
        GraphicsContext gc = getGraphicsContext2D();
        
        RadialGradient bgGradient = new RadialGradient(
            0, 0, 0.5, 0.5, 0.8, true, CycleMethod.NO_CYCLE,
            new Stop(0, Color.rgb(26, 27, 38)),
            new Stop(1, Color.rgb(10, 10, 20))
        );
        gc.setFill(bgGradient);
        gc.fillRect(0, 0, getWidth(), getHeight());

        for (Planet planet : planets) {
            planet.update(time);
            planet.draw(gc);
        }

        for (Star star : stars) {
            star.update(time);
            star.draw(gc);
        }
    }

    public void stop() {
        if (timer != null) timer.stop();
    }

    private static class Star {
        double x, y, size, opacity, speed;
        double baseOpacity;

        Star(double x, double y, double size, double opacity, double speed) {
            this.x = x;
            this.y = y;
            this.size = size;
            this.baseOpacity = opacity;
            this.opacity = opacity;
            this.speed = speed;
        }

        void update(double time) {
            opacity = baseOpacity + Math.sin(time * speed) * 0.3;
            opacity = Math.max(0.2, Math.min(1.0, opacity));
        }

        void draw(GraphicsContext gc) {
            gc.setFill(Color.rgb(255, 255, 255, opacity));
            gc.fillOval(x - size / 2, y - size / 2, size, size);
            
            if (size > 1.5) {
                gc.setFill(Color.rgb(200, 220, 255, opacity * 0.3));
                gc.fillOval(x - size * 1.5, y - size * 1.5, size * 3, size * 3);
            }
        }
    }

    private static class Planet {
        double x, y, radius, speed;
        Color color;
        double angle = 0;
        double orbitRadius = 20;

        Planet(double x, double y, double radius, Color color, double speed) {
            this.x = x;
            this.y = y;
            this.radius = radius;
            this.color = color;
            this.speed = speed;
        }

        void update(double time) {
            angle = time * speed;
        }

        void draw(GraphicsContext gc) {
            double currentX = x + Math.cos(angle) * orbitRadius;
            double currentY = y + Math.sin(angle) * orbitRadius;

            RadialGradient gradient = new RadialGradient(
                0, 0, 0.3, 0.3, 0.8, true, CycleMethod.NO_CYCLE,
                new Stop(0, Color.rgb(
                    Math.min(255, (int)(color.getRed() * 255 * 1.5)),
                    Math.min(255, (int)(color.getGreen() * 255 * 1.5)),
                    Math.min(255, (int)(color.getBlue() * 255 * 1.5)),
                    color.getOpacity()
                )),
                new Stop(1, Color.TRANSPARENT)
            );

            gc.setFill(gradient);
            gc.fillOval(currentX - radius, currentY - radius, radius * 2, radius * 2);

            gc.setFill(Color.rgb(
                (int)(color.getRed() * 255),
                (int)(color.getGreen() * 255),
                (int)(color.getBlue() * 255),
                Math.min(1.0, color.getOpacity() * 1.5)
            ));
            gc.fillOval(currentX - radius * 0.6, currentY - radius * 0.6, radius * 1.2, radius * 1.2);
        }
    }
}
