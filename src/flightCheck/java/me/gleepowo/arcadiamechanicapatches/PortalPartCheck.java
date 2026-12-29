package me.gleepowo.arcadiamechanicapatches;

public class PortalPartCheck {
    public static void main(String[] args) {
        double vertical = PortalPartGeometry.radius(-1, 0, 0, 2, 4, 6);
        assert vertical == 1;
        assert PortalPartGeometry.straddles(-0.9, vertical);
        assert PortalPartGeometry.straddles(1, vertical);
        assert !PortalPartGeometry.straddles(1.01, vertical);
        assert !PortalPartGeometry.straddles(-1.01, vertical);
        assert PortalPartGeometry.radius(0, -1, 0, 2, 4, 6) == 2;
        assert PortalPartGeometry.radius(0, 0, 1, 2, 4, 6) == 3;
        double n = Math.sqrt(0.5);
        assert Math.abs(PortalPartGeometry.radius(n, 0, -n, 2, 4, 6) - 4*n) < 1e-10;
        System.out.println("Multipart portal plane checks passed");
    }
}
