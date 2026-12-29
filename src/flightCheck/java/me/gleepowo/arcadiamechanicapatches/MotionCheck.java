package me.gleepowo.arcadiamechanicapatches;

public class MotionCheck {
    public static void main(String[] args) {
        Motion m = new Motion();
        for (int i = 0; i < 60; i++) m.update(true, 0, Math.min(i, 10), 0);
        assert !m.fast;
        m.update(true, 0, 10, 0);
        assert m.fast;
        for (int i = 0; i < 100; i++) m.update(true, 0, 10, 0);
        assert m.fast;
        m.update(false, 0, 10, 0);
        assert !m.fast;
        for (int i = 0; i <= 100; i++) m.update(true, i * .4, -i, 0);
        assert !m.fast;
        m.update(false, 0, 0, 0);
        for (int i = 0; i <= 60; i++) m.update(true, i, 0, 0);
        assert m.fast;
        m.update(false, 0, 0, 0);
        for (int i = 0; i <= 100; i++) m.update(true, Math.min(i, 10) * 10, 0, 0);
        assert !m.fast;
        System.out.println("Flight checks passed");
    }
}
