package com.perpustakaan.aplikasi_perpus_digital.ui;

import javafx.animation.AnimationTimer;
import javafx.scene.layout.Pane;
import javafx.scene.shape.Circle;

import java.util.ArrayList;
import java.util.List;

/**
 * Mengelola animasi pantulan lingkaran dekoratif di dalam sebuah Pane.
 */
public class BouncingCirclesAnimator {

    private static final double DEFAULT_PENETRATION_RATIO = 0.45;

    private static final class BouncingBall {
        final Circle node;
        double vx;
        double vy;

        BouncingBall(Circle node, double vx, double vy) {
            this.node = node;
            this.vx = vx;
            this.vy = vy;
        }
    }

    private final Pane container;
    private final double fallbackWidth;
    private final double fallbackHeight;
    private final double penetrationRatio;
    private final List<BouncingBall> balls = new ArrayList<>();
    private AnimationTimer timer;

    public BouncingCirclesAnimator(Pane container, double fallbackWidth, double fallbackHeight) {
        this(container, fallbackWidth, fallbackHeight, DEFAULT_PENETRATION_RATIO);
    }

    public BouncingCirclesAnimator(Pane container, double fallbackWidth, double fallbackHeight, double penetrationRatio) {
        this.container = container;
        this.fallbackWidth = fallbackWidth;
        this.fallbackHeight = fallbackHeight;
        this.penetrationRatio = penetrationRatio;
    }

    public BouncingCirclesAnimator addCircle(Circle circle, double vx, double vy) {
        if (circle != null) {
            balls.add(new BouncingBall(circle, vx, vy));
        }
        return this;
    }

    public void start() {
        if (container == null || balls.isEmpty()) {
            return;
        }
        stop();

        timer = new AnimationTimer() {
            @Override
            public void handle(long now) {
                double paneWidth = container.getWidth() > 0 ? container.getWidth() : fallbackWidth;
                double paneHeight = container.getHeight() > 0 ? container.getHeight() : fallbackHeight;

                for (BouncingBall ball : balls) {
                    updateBallPosition(ball, paneWidth, paneHeight);
                }
            }
        };
        timer.start();
    }

    public void stop() {
        if (timer != null) {
            timer.stop();
            timer = null;
        }
    }

    private void updateBallPosition(BouncingBall ball, double paneWidth, double paneHeight) {
        Circle c = ball.node;
        double r = c.getRadius();
        double allowedOverflow = r * penetrationRatio;

        double nextTx = c.getTranslateX() + ball.vx;
        double nextTy = c.getTranslateY() + ball.vy;

        double absX = c.getCenterX() + nextTx;
        double absY = c.getCenterY() + nextTy;

        double minX = -allowedOverflow;
        double maxX = paneWidth + allowedOverflow;
        if (absX - r <= minX) {
            nextTx = (minX + r) - c.getCenterX();
            ball.vx = Math.abs(ball.vx);
        } else if (absX + r >= maxX) {
            nextTx = (maxX - r) - c.getCenterX();
            ball.vx = -Math.abs(ball.vx);
        }

        double minY = -allowedOverflow;
        double maxY = paneHeight + allowedOverflow;
        if (absY - r <= minY) {
            nextTy = (minY + r) - c.getCenterY();
            ball.vy = Math.abs(ball.vy);
        } else if (absY + r >= maxY) {
            nextTy = (maxY - r) - c.getCenterY();
            ball.vy = -Math.abs(ball.vy);
        }

        c.setTranslateX(nextTx);
        c.setTranslateY(nextTy);
    }
}
