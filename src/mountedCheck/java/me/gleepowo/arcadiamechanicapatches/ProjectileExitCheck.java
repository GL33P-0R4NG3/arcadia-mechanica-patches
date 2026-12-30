package me.gleepowo.arcadiamechanicapatches;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import net.minecraft.world.phys.Vec3;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.LdcInsnNode;
import org.objectweb.asm.tree.MethodInsnNode;

// AP-PORTAL-14 | A test opening centred at the origin with X as the portal normal.
public final class ProjectileExitCheck {
    private static Vec3 opening(Vec3 from, Vec3 to) {
        if (from.x * to.x > 0 || from.x == to.x) return null;
        Vec3 point = from.add(to.subtract(from).scale(from.x / (from.x - to.x)));
        return Math.abs(point.y) <= 7.5 && Math.abs(point.z) <= 6.5 ? point : null;
    }

    private static boolean check(Vec3 previous, Vec3 current, Vec3 velocity) {
        Vec3 direction = current.subtract(previous).normalize();
        Vec3 hit = opening(current.subtract(direction.scale(5)), current.add(direction));
        boolean missed = hit == null;
        if (missed) {
            hit = ProjectilePortalExit.retry(previous, current, velocity, ProjectileExitCheck::opening);
        }
        assert hit != null && Math.abs(hit.x) < 1e-8;
        assert hit.add(direction.scale(0.05)).x * velocity.x > 0;
        return missed;
    }

    // Fail the build on a changed IPR layout instead of waiting for a world launch.
    private static void verifyHooks() throws IOException {
        var node = new ClassNode();
        String path = "/qouteall/imm_ptl/core/teleportation/ServerTeleportationManager.class";
        try (var stream = ProjectileExitCheck.class.getResourceAsStream(path)) {
            new ClassReader(stream).accept(node, ClassReader.SKIP_DEBUG | ClassReader.SKIP_FRAMES);
        }
        int scan = 0, admission = 0, exit = 0, ray = 0;
        for (var method : node.methods) {
            for (var instruction : method.instructions) {
                if (instruction instanceof LdcInsnNode constant) {
                    if (method.name.equals("getEntitiesToTeleport") && constant.cst.equals(4.5)) scan++;
                    if (method.name.equals("startTeleportingRegularEntity") && constant.cst.equals(20.0)) admission++;
                    if (method.name.equals("teleportRegularEntity") && constant.cst.equals(5.0)) exit++;
                }
                if (method.name.equals("getRegularEntityTeleportedEyePos")
                        && instruction instanceof MethodInsnNode call
                        && call.owner.equals("qouteall/imm_ptl/core/portal/Portal")
                        && call.name.equals("rayTrace")
                        && call.desc.equals("(Lnet/minecraft/world/phys/Vec3;Lnet/minecraft/world/phys/Vec3;)Lnet/minecraft/world/phys/Vec3;")) ray++;
            }
        }
        assert scan == 1 && admission == 1 && exit == 1 && ray == 1 : "IPR crossing hooks changed";
    }

    public static void main(String[] args) throws IOException {
        verifyHooks();
        for (int sign : new int[]{-1, 1}) {
            Vec3 previous = new Vec3(2.4 * sign, 0.5, 0);
            Vec3 current = new Vec3(1.1 * sign, 0, 0);
            Vec3 velocity = new Vec3(-1.3 * sign, -0.55, 0);
            assert check(previous, current, velocity);
            assert !check(current, current.add(velocity), velocity);
            assert ProjectilePortalExit.retry(previous, current, velocity.scale(0.5),
                    ProjectileExitCheck::opening) == null;
            assert ProjectilePortalExit.retry(previous, current, velocity, (a, b) -> null) == null;
        }
        assert ProjectilePortalExit.retry(Vec3.ZERO, Vec3.ZERO, Vec3.ZERO,
                (a, b) -> { throw new AssertionError(); }) == null;
        assert ProjectilePortalExit.retry(Vec3.ZERO, Vec3.ZERO, new Vec3(Double.NaN, 0, 0),
                (a, b) -> { throw new AssertionError(); }) == null;

        for (int sign : new int[]{-1, 1}) {
            Vec3 from = new Vec3(sign, 0, 0);
            Vec3 velocity = new Vec3(-8 * sign, 0, 0);
            Vec3 to = from.add(velocity);
            assert FastPortalFlight.intersection(from, to, velocity, ProjectileExitCheck::opening) != null;
            assert FastPortalFlight.intersection(from, to, velocity.scale(-1), ProjectileExitCheck::opening) == null;
            assert FastPortalFlight.intersection(from, to, Vec3.ZERO, ProjectileExitCheck::opening) == null;
            assert FastPortalFlight.intersection(from, to.add(velocity), velocity, ProjectileExitCheck::opening) == null;
            assert FastPortalFlight.intersection(from.add(0, 9, 0), to.add(0, 9, 0), velocity,
                    ProjectileExitCheck::opening) == null;
            assert FastPortalFlight.intersection(from.subtract(velocity), from, velocity,
                    ProjectileExitCheck::opening) == null;
        }
        // Optional local replay uses portal-relative vectors only. No world or player data in Git.
        if (args.length == 1) {
            int retries = 0;
            var rows = Files.readAllLines(Path.of(args[0]));
            for (String line : rows) {
                double[] v = Arrays.stream(line.split(",")).mapToDouble(Double::parseDouble).toArray();
                boolean missed = check(new Vec3(v[0], v[1], v[2]), new Vec3(v[3], v[4], v[5]),
                        new Vec3(v[6], v[7], v[8]));
                assert missed == (v[9] == 1);
                if (missed) retries++;
            }
            System.out.printf("Replay: %d retries, %d original hits%n", retries, rows.size() - retries);
        }
        System.out.println("Projectile exit checks passed");
    }
}
