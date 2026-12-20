package com.websus.websuscraft;

/** Where the player stands and how they move. */
public final class Player {
    public static final double RADIUS = 0.3;
    public static final double HEIGHT = 1.8;
    public static final double EYE = 1.62;
    private static final double GRAVITY = 28.0;
    private static final double JUMP = 8.4;

    public double x, y, z;
    public double yaw = -Math.PI / 2, pitch = 0;
    public double vy;
    public boolean onGround, sneaking, inWater, flying;

    public double eyeY() {
        return y + (sneaking ? EYE - 0.25 : EYE);
    }

    public double dirX() {
        return Math.cos(yaw);
    }

    public double dirZ() {
        return Math.sin(yaw);
    }

    public boolean blocked(World w, double px, double py, double pz) {
        int x0 = (int) Math.floor(px - RADIUS), x1 = (int) Math.floor(px + RADIUS);
        int y0 = (int) Math.floor(py), y1 = (int) Math.floor(py + HEIGHT - 0.001);
        int z0 = (int) Math.floor(pz - RADIUS), z1 = (int) Math.floor(pz + RADIUS);
        for (int bx = x0; bx <= x1; bx++) {
            for (int by = y0; by <= y1; by++) {
                for (int bz = z0; bz <= z1; bz++) {
                    if (w.solid(bx, by, bz)) return true;
                }
            }
        }
        return false;
    }

    /** True when the player can walk up one block at the new x/z. */
    private boolean canStepUp(World w, double nx, double nz) {
        if (blocked(w, nx, y + 1, nz)) return false;
        if (blocked(w, x, y + 1, z)) return false;
        return blocked(w, nx, y, nz);
    }

    /** Moves the player by one step. Forward and strafe are -1, 0 or 1. */
    public void step(World w, double dt, double forward, double strafe, boolean jump,
                     boolean sneak, boolean fly, double speed) {
        if (dt > 0.1) dt = 0.1;
        sneaking = sneak;
        flying = fly;
        inWater = w.isWater((int) Math.floor(x), (int) Math.floor(y + 0.6), (int) Math.floor(z));

        double f = sneak && !fly ? 0.35 : 1.0;
        if (inWater && !fly) f *= 0.6;
        double cos = Math.cos(yaw), sin = Math.sin(yaw);
        double dx = (cos * forward - sin * strafe) * speed * f * dt;
        double dz = (sin * forward + cos * strafe) * speed * f * dt;

        if (dx != 0 && !blocked(w, x + dx, y, z)) {
            x += dx;
        } else if (dx != 0 && !fly && !inWater && canStepUp(w, x + dx, z)) {
            // Climb a one block ledge (house door, hill step) without jumping.
            x += dx;
            y += 1.0;
            vy = 0;
            onGround = true;
        }
        if (dz != 0 && !blocked(w, x, y, z + dz)) {
            z += dz;
        } else if (dz != 0 && !fly && !inWater && canStepUp(w, x, z + dz)) {
            z += dz;
            y += 1.0;
            vy = 0;
            onGround = true;
        }

        if (fly) {
            double vy2 = 0;
            if (jump) vy2 += speed * 0.75;
            if (sneak) vy2 -= speed * 0.75;
            double ny = y + vy2 * dt;
            if (!blocked(w, x, ny, z)) {
                y = ny;
                onGround = false;
            } else {
                // Touching the ground while descending ends the flight.
                onGround = vy2 < 0 && blocked(w, x, y - 0.02, z);
            }
            return;
        }

        boolean ground = blocked(w, x, y - 0.02, z);
        if (ground && vy <= 0) {
            vy = 0;
            onGround = true;
            if (jump) {
                vy = JUMP;
                onGround = false;
                y += vy * dt;
                return;
            }
        }
        // No jump in mid-air: a held space bar must not lift a falling player.

        if (inWater) {
            if (jump) {
                vy += 14 * dt;
                if (vy > 3.6) vy = 3.6;
            } else {
                vy -= 8 * dt;
                if (vy < -3.0) vy = -3.0;
            }
        } else {
            vy -= GRAVITY * dt;
            if (vy < -60) vy = -60;
        }

        double ny = y + vy * dt;
        if (blocked(w, x, ny, z)) {
            if (vy < 0) {
                y = Math.floor(ny) + 1.0;
                onGround = true;
            }
            vy = 0;
        } else {
            y = ny;
            if (!inWater) onGround = false;
        }
        if (y < -20) {
            y = 60;
            vy = 0;
        }
    }
}
