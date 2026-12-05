package net.hirukarogue.tacticalSMP.miscelaneous;

import org.bukkit.util.Vector;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Propulsor26D {
    private static final List<Vector> ALL_26;

    static {
        List<Vector> list = new ArrayList<>(26);
        for (int dx = -1; dx <= 1; dx++) {
            for (int dy = -1; dy <= 1; dy++) {
                for (int dz = -1; dz <= 1; dz++) {
                    if (dx == 0 && dy == 0 && dz == 0) continue;
                    list.add(new Vector(dx, dy, dz).normalize());
                }
            }
        }
        ALL_26 = Collections.unmodifiableList(list);
    }

    public static List<Vector> getAll() {
        return ALL_26;
    }

    public static Vector snapToNearest(Vector rawDirection) {
        if (rawDirection == null || rawDirection.lengthSquared() < 1.0e-6) {
            return new Vector(0, 1, 0); // Fallback: para cima
        }

        Vector dir = rawDirection.clone().normalize();
        Vector best = ALL_26.get(0);
        double bestDot = -Double.MAX_VALUE;

        for (Vector candidate : ALL_26) {
            double dot = dir.dot(candidate);
            if (dot > bestDot) {
                bestDot = dot;
                best = candidate;
            }
        }

        return best.clone();
    }
}
