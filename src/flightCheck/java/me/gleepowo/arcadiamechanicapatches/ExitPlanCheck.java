package me.gleepowo.arcadiamechanicapatches;

public class ExitPlanCheck {
    public static void main(String[] args) {
        for (double sign : new double[] {-1, 1}) {
            double lateral = sign * 463.11547;
            double center = sign * 466.5;
            var open = ExitPlan.choose(0.05, lateral, center, 6.5, (d, x) -> true);
            assert open.depth() == 1 && Math.abs(lateral + open.offset() - sign * 463.5) < 1e-6;
            var blocked = ExitPlan.choose(0.05, lateral, center, 6.5, (d, x) -> Math.abs(x) > 0.5);
            assert Math.abs(lateral + blocked.offset() - sign * 462.5) < 1e-6;
            var cliff = ExitPlan.choose(0.05, lateral, center, 6.5, (d, x) -> d < 0.5);
            assert cliff.depth() == 0.4 && cliff.offset() == 0;
            var wall = ExitPlan.choose(0.05, lateral, center, 6.5, (d, x) -> d <= 0.10);
            assert wall.depth() == 0.10;
            assert ExitPlan.choose(0.05, lateral, center, 6.5, (d, x) -> false) == null;
        }
        // A high crossing near either edge should stay on that side at ground height.
        for (int sign : new int[]{-1, 1}) {
            var edge = PortalEntry.choose(sign * 18.9, 0, 18.65, 64, 82, (x, y) -> y == 64);
            assert edge.lateral() == sign * 18.65 && edge.feet() == 64;
            var detour = PortalEntry.choose(sign * 10, 0, 16, 64, 77, (x, y) -> Math.abs(x) != 10 && y == 66);
            assert detour.lateral() == sign * 9.5 && detour.feet() == 66;
        }
        assert PortalEntry.choose(3.2, 1, 5, 65, 65, (x, y) -> true).lateral() == 3.2;
        assert PortalEntry.choose(15, 0, 18, 60, 120, (x, y) -> x == 0 && y == 60).feet() == 60;
        assert PortalEntry.choose(0, 0, 2, 65, 68, (x, y) -> false) == null;
        var openRun = PortalRunUp.choose(0, (back, side) -> true);
        assert openRun.back() == 5 && openRun.side() == 0;
        // The test world's Nether platform has three blocks of floor along the normal.
        for (int sign : new int[]{-1, 1}) {
            var diagonal = PortalRunUp.choose(1, (back, side) -> back <= 3 && side * sign >= 0);
            assert diagonal.back() == 3 && diagonal.side() == 4 * sign;
            assert Math.hypot(diagonal.back(), diagonal.side()) == 5;
        }
        var narrow = PortalRunUp.choose(0, (back, side) -> back <= 3 && side == 0);
        assert narrow.back() == 3 && narrow.side() == 0;
        assert PortalRunUp.choose(0, (back, side) -> back < 2) == null;
        assert PortalRunUp.choose(2, (back, side) -> true) == null;
        System.out.println("Pet exit and portal retry checks passed");
    }
}
