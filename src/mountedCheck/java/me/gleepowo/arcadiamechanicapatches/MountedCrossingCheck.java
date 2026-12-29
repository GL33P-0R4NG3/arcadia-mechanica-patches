package me.gleepowo.arcadiamechanicapatches;
import net.magister.liberanimalium.anim.core.limb.AttitudeState;
import java.util.Arrays;

public class MountedCrossingCheck {
    public static void main(String[] args) {
        assert MountedPortalView.mayExtend(8, 5.9, 6);
        assert MountedPortalView.mayExtend(8, 7, 5);
        assert !MountedPortalView.mayExtend(8, 2, 6);
        assert !MountedPortalView.mayExtend(4, 3.9, 5);
        assert !MountedPortalView.mayExtend(8, 8, 3);
        assert !MountedPortalView.mayExtend(8, 7, Double.NaN);
        assert Math.abs(MountedPortalView.safeDistance(4, 2)-1.9)<1e-8;
        assert MountedPortalView.safeDistance(2, 3)==2;
        assert MountedPortalView.safeDistance(2, 0)>0;
        System.out.println("Zoom, source obstruction and destination clipping checks passed");
        var s = new AttitudeState();
        s.height=132; s.heightO=131; s.castX=191; s.fallen=30;
        s.wrote=s.falling=s.shifting=s.measured=true;
        Arrays.fill(s.grounds,132);
        s.motion.anchor(191,132,466);
        PortalFooting.reset(s);
        assert !s.wrote && !s.falling && !s.shifting && !s.measured;
        assert Double.isNaN(s.height) && Double.isNaN(s.heightO) && Double.isNaN(s.castX);
        assert Arrays.stream(s.grounds).allMatch(Double::isNaN);
        assert s.fallen==0;
        s.motion.step(54,102,27,1,1);
        assert s.motion.vx()==0 && s.motion.vy()==0 && s.motion.vz()==0;
        System.out.println("Fauna 1.3 terrain and motion reset checks passed");
    }
}
