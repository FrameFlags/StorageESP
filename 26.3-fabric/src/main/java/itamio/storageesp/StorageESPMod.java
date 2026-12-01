package itamio.storageesp;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class StorageESPMod implements ClientModInitializer {
    private static final Set<BlockEntityType<?>> STORAGE_TYPES = new HashSet<>();

    static {
        add("chest");
        add("trapped_chest");
        add("ender_chest");
        add("barrel");
        add("shulker_box");
        add("furnace");
        add("blast_furnace");
        add("smoker");
        add("hopper");
        add("dispenser");
        add("dropper");
        add("brewing_stand");
        add("chiseled_bookshelf");
        add("decorated_pot");
        add("crafter");
    }

    private static void add(String id) {
        try {
            Identifier rl = Identifier.fromNamespaceAndPath("minecraft", id);
            BlockEntityType<?> type = BuiltInRegistries.BLOCK_ENTITY_TYPE.get(rl).map(Holder.Reference::value).orElse(null);
            if (type != null) STORAGE_TYPES.add(type);
        } catch (Exception ignored) {}
    }

    private static Field blockEntitiesField;
    static {
        try {
            blockEntitiesField = ChunkAccess.class.getDeclaredField("blockEntities");
            blockEntitiesField.setAccessible(true);
        } catch (Exception ignored) {}
    }

    @Override
    public void onInitializeClient() {
        LevelRenderEvents.BEFORE_TRANSLUCENT_TERRAIN.register(StorageESPMod::render);
    }

    @SuppressWarnings("unchecked")
    private static List<BlockEntity> discoverStorage(Minecraft mc) {
        List<BlockEntity> out = new ArrayList<>();
        if (mc.level == null || mc.player == null) return out;
        int px = mc.player.getBlockX();
        int pz = mc.player.getBlockZ();
        int rd = mc.options.renderDistance().get();
        for (int cx = (px >> 4) - rd; cx <= (px >> 4) + rd; cx++) {
            for (int cz = (pz >> 4) - rd; cz <= (pz >> 4) + rd; cz++) {
                try {
                    ChunkAccess chunk = mc.level.getChunk(cx, cz);
                    if (chunk == null) continue;
                    Map<BlockPos, BlockEntity> map = (Map<BlockPos, BlockEntity>) blockEntitiesField.get(chunk);
                    if (map == null) continue;
                    for (BlockEntity be : map.values()) {
                        if (STORAGE_TYPES.contains(be.getType())) out.add(be);
                    }
                } catch (Exception ignored) {}
            }
        }
        return out;
    }

    private static void render(LevelRenderContext context) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null) return;

        Vec3 camera = context.levelState().cameraRenderState.pos;
        context.poseStack().pushPose();
        context.poseStack().translate(-camera.x, -camera.y, -camera.z);

        List<BlockEntity> storage = discoverStorage(mc);
        int color = 0xFFFFA000;
        Vec3 origin = new Vec3(mc.player.getX(), mc.player.getEyeY(), mc.player.getZ());

        for (BlockEntity be : storage) {
            BlockPos pos = be.getBlockPos();
            AABB box = new AABB(pos);
            context.submitNodeCollector().submitCustomGeometry(context.poseStack(),
                    net.minecraft.client.renderer.rendertype.RenderTypes.linesTranslucentNoDepthWrite(),
                    (pose, buffer) -> {
                        drawBoxEdges(pose, buffer, box, color);
                        // tracer
                        Vec3 center = new Vec3(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5);
                        buffer.addVertex(pose, (float) origin.x, (float) origin.y, (float) origin.z).setColor(color);
                        buffer.addVertex(pose, (float) center.x, (float) center.y, (float) center.z).setColor(color);
                    });
        }

        context.poseStack().popPose();
    }

    private static void drawBoxEdges(com.mojang.blaze3d.vertex.PoseStack.Pose pose,
                                     com.mojang.blaze3d.vertex.VertexConsumer buffer, AABB box, int color) {
        float x1 = (float) box.minX, y1 = (float) box.minY, z1 = (float) box.minZ;
        float x2 = (float) box.maxX, y2 = (float) box.maxY, z2 = (float) box.maxZ;
        line(buffer, pose, x1, y1, z1, x2, y1, z1, color);
        line(buffer, pose, x2, y1, z1, x2, y1, z2, color);
        line(buffer, pose, x2, y1, z2, x1, y1, z2, color);
        line(buffer, pose, x1, y1, z2, x1, y1, z1, color);
        line(buffer, pose, x1, y2, z1, x2, y2, z1, color);
        line(buffer, pose, x2, y2, z1, x2, y2, z2, color);
        line(buffer, pose, x2, y2, z2, x1, y2, z2, color);
        line(buffer, pose, x1, y2, z2, x1, y2, z1, color);
        line(buffer, pose, x1, y1, z1, x1, y2, z1, color);
        line(buffer, pose, x2, y1, z1, x2, y2, z1, color);
        line(buffer, pose, x2, y1, z2, x2, y2, z2, color);
        line(buffer, pose, x1, y1, z2, x1, y2, z2, color);
    }

    private static void line(com.mojang.blaze3d.vertex.VertexConsumer buffer, com.mojang.blaze3d.vertex.PoseStack.Pose pose,
                             float x1, float y1, float z1, float x2, float y2, float z2, int color) {
        buffer.addVertex(pose, x1, y1, z1).setColor(color);
        buffer.addVertex(pose, x2, y2, z2).setColor(color);
    }
}
