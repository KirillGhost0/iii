package com.industrialprotection;

import com.mojang.logging.LogUtils;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.fml.ModList;
import java.lang.reflect.Method;

/** Optional VS2 bridge. No VS classes referenced at link time. Server thread only. */
final class ShipCoordinates {
    private static boolean initialized, installed, failed;
    private static Method toWorld, inShipyard;
    static Vec3 world(Level level, Vec3 p) {
        if (!initialized) {
            initialized=true;
            installed=ModList.get().isLoaded("valkyrienskies");
            if (installed) try {
                Class<?> api=Class.forName("org.valkyrienskies.mod.common.VSGameUtilsKt");
                toWorld=api.getMethod("toWorldCoordinates",Level.class,Vec3.class);
                inShipyard=api.getMethod("isBlockInShipyard",Level.class,Vec3.class);
            } catch (ReflectiveOperationException | LinkageError | RuntimeException e) { fail(e); }
        }
        if (!installed) return p;
        if (failed) return null;
        try {
            Vec3 out=(Vec3)toWorld.invoke(null,level,p);
            if (out==null || !Double.isFinite(out.x) || !Double.isFinite(out.y) || !Double.isFinite(out.z)) return null;
            // A detached/unloaded shipyard block must not generate a ghost shield.
            if (out.equals(p) && Boolean.TRUE.equals(inShipyard.invoke(null,level,p))) return null;
            return out;
        } catch (ReflectiveOperationException | LinkageError | RuntimeException e) { fail(e); return null; }
    }
    private static void fail(Throwable e) {
        if (!failed) LogUtils.getLogger().error("Industrial Protection: VS coordinate bridge failed; fields disabled to avoid invalid coordinates",e);
        failed=true;
    }
}
