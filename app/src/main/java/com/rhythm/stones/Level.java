package com.rhythm.stones;

import java.util.*;

/** Builds level N. A hidden solution path is made first, so every level is solvable. */
public class Level {
    public final int size, budget;
    public final boolean ordered;
    public final boolean[] rock;
    public final List<Integer> solution;
    public final List<Integer> gems = new ArrayList<>(); // in solution order

    public Level(int n) {
        Random r = new Random(n * 7919L);
        size = Math.min(5 + (n - 1) / 6, 9);
        int want = Math.min(6 + n / 2, size * size * 6 / 10);
        List<Integer> best = new ArrayList<>();
        for (int t = 0; t < 600 && best.size() < want; t++) {
            List<Integer> p = new ArrayList<>();
            p.add(r.nextInt(size * size));
            while (p.size() < want) {
                List<Integer> next = new ArrayList<>();
                for (int c = 0; c < size * size; c++)
                    if (adjacent(p.get(p.size() - 1), c) && !p.contains(c)) next.add(c);
                if (next.isEmpty()) break;
                p.add(next.get(r.nextInt(next.size())));
            }
            if (p.size() > best.size()) best = p;
        }
        solution = best;
        budget = best.size() - 1 + Math.max(0, 4 - n / 8);
        rock = new boolean[size * size];
        double density = Math.min(0.25 + n * 0.01, 0.75);
        for (int c = 0; c < rock.length; c++)
            rock[c] = !best.contains(c) && r.nextDouble() < density;
        int count = Math.min(n / 4, 6);
        for (int i = 1; i <= count; i++) {
            int cell = best.get(i * (best.size() - 1) / (count + 1));
            if (cell != best.get(0) && !gems.contains(cell)) gems.add(cell);
        }
        ordered = n >= 15;
    }

    public boolean adjacent(int a, int b) {
        return Math.abs(a / size - b / size) + Math.abs(a % size - b % size) == 1;
    }
    public int start() { return solution.get(0); }
    public int target() { return solution.get(solution.size() - 1); }

    /** True if the path reaches the target with all gems (in order when required). */
    public boolean solved(List<Integer> path) {
        if (path.get(path.size() - 1) != target() || !path.containsAll(gems)) return false;
        for (int i = 1; ordered && i < gems.size(); i++)
            if (path.indexOf(gems.get(i - 1)) > path.indexOf(gems.get(i))) return false;
        return true;
    }
}
