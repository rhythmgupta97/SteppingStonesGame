package com.rhythm.stones;

import android.content.*;
import android.graphics.*;
import android.view.*;
import java.util.*;

public class GameView extends View {
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final SharedPreferences prefs;
    private final List<Integer> path = new ArrayList<>();
    private Level level;
    private int number, step = -1; // step >= 0 while the player is walking
    private float cell, left, top;
    private final Runnable walk = new Runnable() {
        public void run() {
            if (step < path.size() - 1) { step++; postDelayed(this, 110); }
            else {
                prefs.edit().putInt("level", ++number).apply();
                load();
            }
            invalidate();
        }
    };

    public GameView(Context c) {
        super(c);
        prefs = c.getSharedPreferences("game", Context.MODE_PRIVATE);
        number = prefs.getInt("level", 1);
        load();
    }

    private void load() {
        level = new Level(number);
        reset();
    }

    private void reset() {
        step = -1;
        path.clear();
        path.add(level.start());
        invalidate();
    }

    private void text(Canvas c, String s, float y, float size, int color) {
        paint.setColor(color);
        paint.setTextSize(size);
        paint.setTextAlign(Paint.Align.CENTER);
        c.drawText(s, getWidth() / 2f, y, paint);
    }

    private void dot(Canvas c, int i, float radius, int color) {
        paint.setColor(color);
        c.drawCircle(left + (i % level.size + .5f) * cell, top + (i / level.size + .5f) * cell, radius * cell, paint);
    }

    @Override protected void onDraw(Canvas c) {
        float w = getWidth(), h = getHeight();
        cell = Math.min(w * .92f, h * .6f) / level.size;
        left = (w - cell * level.size) / 2;
        top = (h - cell * level.size) / 2;
        c.drawColor(0xFF12363F);
        text(c, "Level " + number, top - w * .17f, w * .09f, Color.WHITE);
        text(c, "Stones left: " + (level.budget - path.size() + 1)
                + (level.gems.isEmpty() ? "" : level.ordered ? "  |  Gems in number order" : "  |  Collect all gems"),
                top - w * .06f, w * .042f, 0xFFAFC3BC);
        for (int i = 0; i < level.size * level.size; i++) {
            float x = left + i % level.size * cell, y = top + i / level.size * cell, g = cell * .04f;
            paint.setColor(level.rock[i] ? 0xFF06191E : path.contains(i) ? 0xFFAFC3BC : 0xFF1D4C57);
            c.drawRoundRect(x + g, y + g, x + cell - g, y + cell - g, cell * .18f, cell * .18f, paint);
        }
        dot(c, level.target(), .34f, 0xFFFFB648);
        for (int k = 0; k < level.gems.size(); k++) {
            int i = level.gems.get(k);
            dot(c, i, .24f, 0xFFE8628C);
            if (level.ordered) {
                paint.setColor(Color.WHITE);
                paint.setTextSize(cell * .3f);
                c.drawText("" + (k + 1), left + (i % level.size + .5f) * cell, top + (i / level.size + .6f) * cell, paint);
            }
        }
        dot(c, path.get(Math.max(step, 0)), .28f, Color.WHITE);
        text(c, "Clear path", top + cell * level.size + w * .15f, w * .055f, 0xFFFFB648);
    }

    @Override public boolean onTouchEvent(MotionEvent e) {
        if (step >= 0) return true;
        if (e.getY() > top + cell * level.size) {
            if (e.getAction() == MotionEvent.ACTION_DOWN) reset();
            return true;
        }
        int col = (int) Math.floor((e.getX() - left) / cell), row = (int) Math.floor((e.getY() - top) / cell);
        if (col < 0 || row < 0 || col >= level.size || row >= level.size) return true;
        int i = row * level.size + col, at = path.indexOf(i);
        if (at >= 0) {
            path.subList(at + 1, path.size()).clear(); // drag or tap back to undo
        } else if (!level.rock[i] && level.adjacent(path.get(path.size() - 1), i) && path.size() <= level.budget) {
            path.add(i);
            if (level.solved(path)) { step = 0; postDelayed(walk, 110); }
        }
        invalidate();
        return true;
    }

    @Override protected void onDetachedFromWindow() {
        removeCallbacks(walk);
        super.onDetachedFromWindow();
    }
}
