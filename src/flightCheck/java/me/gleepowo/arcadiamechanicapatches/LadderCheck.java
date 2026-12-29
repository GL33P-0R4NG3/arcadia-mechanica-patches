package me.gleepowo.arcadiamechanicapatches;

public class LadderCheck {
    public static void main(String[] args) {
        for (int cell : new int[]{-100, -1, 0, 1, 100}) {
            for (boolean positive : new boolean[]{true,false}) {
                double outer = positive ? cell : cell + 1;
                double sign = positive ? 1 : -1;
                assert LadderContact.block(outer, positive) == cell;
                assert LadderContact.block(outer + sign * .3125, positive) == cell;
                assert LadderContact.block(outer - sign * .001, positive) == LadderContact.NONE;
                assert LadderContact.block(outer + sign * .32, positive) == LadderContact.NONE;
            }
            for (double width : new double[]{.4, .6, .78, 1.5, 3.5, 6}) {
                assert LadderContact.first(cell + .5 - width / 2) <= cell;
                assert LadderContact.last(cell + .5 + width / 2) >= cell;
            }
            assert LadderContact.first(cell + .875) > cell;
            assert LadderContact.last(cell + .125) < cell;
        }
        assert LadderContact.matches("modernfoundry", "seared_ladder");
        assert LadderContact.matches("modernfoundry", "scorched_ladder");
        assert !LadderContact.matches("minecraft", "ladder");
        assert !LadderContact.matches("modernfoundry", "seared_bricks");
        assert !LadderContact.matches("other", "seared_ladder");
        System.out.println("Recessed ladder contact checks passed");
    }
}
