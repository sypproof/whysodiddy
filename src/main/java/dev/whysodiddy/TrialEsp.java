package dev.whysodiddy;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.DrawStyle;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.ChunkStatus;
import net.minecraft.world.chunk.WorldChunk;
import net.minecraft.world.debug.gizmo.GizmoDrawing;
import java.util.ArrayList;
import java.util.List;

/** Boxes vaults and trial spawners in loaded client chunks. */
public final class TrialEsp {
    public static final int GOLD = 0xFFFFD700, ORANGE = 0xFFFF6A00;
    public static final List<BlockPos> VAULTS = new ArrayList<>(), SPAWNERS = new ArrayList<>();
    public static final List<BlockPos> STORAGE = new ArrayList<>(), ENDER = new ArrayList<>(),
            SHULKERS = new ArrayList<>(), MOB_SPAWNERS = new ArrayList<>();
    private static int ticks;

    public static void init() {
        // Rescan twice a second instead of every frame.
        ClientTickEvents.END_CLIENT_TICK.register(mc -> { if (++ticks % 10 == 0) scan(mc); });
        WorldRenderEvents.BEFORE_DEBUG_RENDER.register(context -> {
            if (!Config.get().trialEsp) return;
            draw(VAULTS, GOLD);
            draw(SPAWNERS, ORANGE);
            draw(STORAGE, 0xFF35E06F);
            draw(ENDER, 0xFFB06CFF);
            draw(SHULKERS, 0xFFFF5CC8);
            draw(MOB_SPAWNERS, 0xFFFF3B3B);
        });
    }

    private static void draw(List<BlockPos> list, int color) {
        for (BlockPos pos : list)
            GizmoDrawing.box(pos, DrawStyle.stroked(color, 2.5f)).ignoreOcclusion();
    }

    private static void scan(MinecraftClient mc) {
        VAULTS.clear();
        SPAWNERS.clear();
        STORAGE.clear();
        ENDER.clear();
        SHULKERS.clear();
        MOB_SPAWNERS.clear();
        if (!Config.get().trialEsp || mc.world == null || mc.player == null) return;
        int radius = mc.options.getClampedViewDistance() + 1;
        int px = mc.player.getChunkPos().x, pz = mc.player.getChunkPos().z;
        for (int x = px - radius; x <= px + radius; x++) {
            for (int z = pz - radius; z <= pz + radius; z++) {
                Chunk chunk = mc.world.getChunkManager().getChunk(x, z, ChunkStatus.FULL, false);
                if (!(chunk instanceof WorldChunk loaded)) continue;
                for (BlockEntity be : loaded.getBlockEntities().values()) {
                    if (be.getType() == BlockEntityType.VAULT) VAULTS.add(be.getPos());
                    else if (be.getType() == BlockEntityType.TRIAL_SPAWNER) SPAWNERS.add(be.getPos());
                    else if (be.getType() == BlockEntityType.CHEST || be.getType() == BlockEntityType.TRAPPED_CHEST
                            || be.getType() == BlockEntityType.BARREL) STORAGE.add(be.getPos());
                    else if (be.getType() == BlockEntityType.ENDER_CHEST) ENDER.add(be.getPos());
                    else if (be.getType() == BlockEntityType.SHULKER_BOX) SHULKERS.add(be.getPos());
                    else if (be.getType() == BlockEntityType.MOB_SPAWNER) MOB_SPAWNERS.add(be.getPos());
                }
            }
        }
    }
}
