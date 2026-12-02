/*
 * StorageESP - faithful standalone port of Meteor Client StorageESP behavior.
 * Copyright (c) 2026 Itamio
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, version 3 or later.
 * Based on Meteor Client (https://github.com/MeteorDevelopment/meteor-client)
 * Copyright (c) Meteor Development. GPL-3.0.
 */
package itamio.storageesp;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.entity.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.ChestType;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.lwjgl.glfw.GLFW;
import itamio.storageesp.common.StorageESPLogic;
import itamio.storageesp.common.StorageESPState;

import java.lang.reflect.Field;
import java.util.*;

public class StorageESPMod implements ClientModInitializer {
    private static final Set<BlockEntityType<?>> STORAGE_TYPES = new HashSet<>();
    private static KeyMapping toggleKey;
    private static Field blockEntitiesField;

    static {
        try {
            blockEntitiesField = net.minecraft.world.level.chunk.LevelChunk.class.getDeclaredField("blockEntities");
            blockEntitiesField.setAccessible(true);
        } catch (Exception ignored) {}
    }

    @Override
    public void onInitializeClient() {
        registerTypes();
        toggleKey = KeyBindingHelper.registerKeyBinding(new KeyMapping("key.storageesp.toggle", GLFW.GLFW_KEY_O, "category.storageesp"));
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (toggleKey.consumeClick()) {
                StorageESPState.enabled = !StorageESPState.enabled;
                if (client.player != null) client.player.displayClientMessage(net.minecraft.network.chat.Component.literal("[StorageESP] " + (StorageESPState.enabled ? "ON" : "OFF")), true);
            }
        });
        UseBlockCallback.EVENT.register((player, world, hand, hitResult) -> {
            if (!world.isClientSide()) return InteractionResult.PASS;
            BlockPos pos = hitResult.getBlockPos();
            BlockEntity be = world.getBlockEntity(pos);
            if (be == null || !isStorage(be)) return InteractionResult.PASS;
            StorageESPState.interacted.add(pos.immutable());
            if (be instanceof ChestBlockEntity) {
                BlockState state = be.getBlockState();
                if (state.hasProperty(ChestBlock.TYPE)) {
                    ChestType chestType = state.getValue(ChestBlock.TYPE);
                    if (chestType != ChestType.SINGLE && (state.is(Blocks.CHEST) || state.is(Blocks.TRAPPED_CHEST))) {
                        Direction facing = state.getValue(ChestBlock.FACING);
                        BlockPos other = pos.relative(chestType == ChestType.LEFT ? facing.getClockWise() : facing.getCounterClockWise());
                        StorageESPState.interacted.add(other.immutable());
                    }
                }
            }
            return InteractionResult.PASS;
        });
        WorldRenderEvents.AFTER_ENTITIES.register(StorageESPMod::render);
    }

    private static void registerTypes() {
        for (String id : new String[]{"barrel","blast_furnace","brewing_stand","campfire","chest","chiseled_bookshelf","crafter","dispenser","decorated_pot","dropper","ender_chest","furnace","hopper","shulker_box","smoker","trapped_chest"}) {
            try {
                ResourceLocation rl = ResourceLocation.fromNamespaceAndPath("minecraft", id);
                BlockEntityType<?> type = BuiltInRegistries.BLOCK_ENTITY_TYPE.get(rl);
                if (type != null) STORAGE_TYPES.add(type);
            } catch (Exception ignored) {}
        }
    }

    private static boolean isStorage(BlockEntity be) { return be != null && STORAGE_TYPES.contains(be.getType()); }

    private static int getColor(BlockEntity be) {
        if (be instanceof TrappedChestBlockEntity) return StorageESPState.trappedChestColor;
        if (be instanceof ChestBlockEntity) return StorageESPState.chestColor;
        if (be instanceof BarrelBlockEntity) return StorageESPState.barrelColor;
        if (be instanceof ShulkerBoxBlockEntity) return StorageESPState.shulkerColor;
        if (be instanceof EnderChestBlockEntity) return StorageESPState.enderChestColor;
        return StorageESPState.otherColor;
    }

    @SuppressWarnings("unchecked")
    private static void render(WorldRenderContext context) {
        Minecraft mc = Minecraft.getInstance();
        if (!StorageESPState.enabled || mc.level == null || mc.player == null) return;
        PoseStack matrices = context.matrixStack();
        if (matrices == null) return;
        Vec3 camera = context.camera().getPosition();
        matrices.pushPose();
        matrices.translate(-camera.x, -camera.y, -camera.z);
        Vec3 origin = new Vec3(mc.player.getX(), mc.player.getEyeY(), mc.player.getZ());
        boolean lines = StorageESPLogic.drawLines(StorageESPState.shapeMode);
        boolean sides = StorageESPLogic.drawSides(StorageESPState.shapeMode);
        int rd = mc.options.renderDistance().get();
        int px = mc.player.getBlockX() >> 4;
        int pz = mc.player.getBlockZ() >> 4;
        VertexConsumer lineBuf = context.consumers().getBuffer(RenderType.lines());
        VertexConsumer sideBuf = context.consumers().getBuffer(RenderType.debugQuads());
        for (int cx = px - rd; cx <= px + rd; cx++) {
            for (int cz = pz - rd; cz <= pz + rd; cz++) {
                try {
                    var chunk = mc.level.getChunk(cx, cz);
                    if (chunk == null || blockEntitiesField == null) continue;
                    Map<BlockPos, BlockEntity> map = (Map<BlockPos, BlockEntity>) blockEntitiesField.get(chunk);
                    if (map == null) continue;
                    for (BlockEntity be : map.values()) {
                        if (!isStorage(be)) continue;
                        BlockPos pos = be.getBlockPos();
                        boolean interacted = StorageESPState.interacted.contains(pos);
                        if (!StorageESPLogic.shouldRender(interacted, StorageESPState.hideOpened)) continue;
                        int baseColor = StorageESPLogic.lineColor(getColor(be), interacted, StorageESPState.openedColor);
                        double distSq = mc.player.distanceToSqr(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5);
                        double alphaFactor = StorageESPLogic.fadeAlpha(distSq, StorageESPState.fadeDistance);
                        if (!StorageESPLogic.isVisibleAlpha(alphaFactor)) continue;
                        int lineColor = StorageESPLogic.applyFade(baseColor, alphaFactor);
                        int sideColor = StorageESPLogic.applySideOpacity(baseColor, alphaFactor, StorageESPState.fillOpacity);
                        AABB box = getBox(be, pos);
                        PoseStack.Pose pose = matrices.last();
                        if (lines) drawBoxEdges(pose, lineBuf, box, lineColor);
                        if (StorageESPState.tracers) {
                            Vec3 c = box.getCenter();
                            line(lineBuf, pose, (float)(origin.x-camera.x), (float)(origin.y-camera.y), (float)(origin.z-camera.z), (float)c.x, (float)c.y, (float)c.z, lineColor);
                        }
                        if (sides && colorA(sideColor) > 0) drawFilledBox(pose, sideBuf, box, sideColor);
                    }
                } catch (Exception ignored) {}
            }
        }
        matrices.popPose();
    }

    private static AABB getBox(BlockEntity be, BlockPos pos) {
        double x1 = pos.getX(), y1 = pos.getY(), z1 = pos.getZ();
        double x2 = x1 + 1, y2 = y1 + 1, z2 = z1 + 1;
        if (be instanceof ChestBlockEntity || be instanceof EnderChestBlockEntity) {
            double o = 1.0 / 16.0;
            boolean w = true, n = true, e = true, s = true;
            if (be instanceof ChestBlockEntity) {
                BlockState state = be.getBlockState();
                if (state.hasProperty(ChestBlock.TYPE) && state.getValue(ChestBlock.TYPE) != ChestType.SINGLE
                    && (state.is(Blocks.CHEST) || state.is(Blocks.TRAPPED_CHEST))) {
                    Direction facing = state.getValue(ChestBlock.FACING);
                    ChestType type = state.getValue(ChestBlock.TYPE);
                    Direction connected = type == ChestType.LEFT ? facing.getClockWise() : facing.getCounterClockWise();
                    if (connected == Direction.WEST) w = false;
                    if (connected == Direction.NORTH) n = false;
                    if (connected == Direction.EAST) e = false;
                    if (connected == Direction.SOUTH) s = false;
                }
            }
            if (w) x1 += o; if (n) z1 += o; if (e) x2 -= o; if (s) z2 -= o;
            y2 -= o * 2;
        }
        return new AABB(x1, y1, z1, x2, y2, z2);
    }

    private static void drawBoxEdges(PoseStack.Pose pose, VertexConsumer b, AABB box, int c) {
        float x1=(float)box.minX,y1=(float)box.minY,z1=(float)box.minZ,x2=(float)box.maxX,y2=(float)box.maxY,z2=(float)box.maxZ;
        line(b,pose,x1,y1,z1,x2,y1,z1,c); line(b,pose,x2,y1,z1,x2,y1,z2,c); line(b,pose,x2,y1,z2,x1,y1,z2,c); line(b,pose,x1,y1,z2,x1,y1,z1,c);
        line(b,pose,x1,y2,z1,x2,y2,z1,c); line(b,pose,x2,y2,z1,x2,y2,z2,c); line(b,pose,x2,y2,z2,x1,y2,z2,c); line(b,pose,x1,y2,z2,x1,y2,z1,c);
        line(b,pose,x1,y1,z1,x1,y2,z1,c); line(b,pose,x2,y1,z1,x2,y2,z1,c); line(b,pose,x2,y1,z2,x2,y2,z2,c); line(b,pose,x1,y1,z2,x1,y2,z2,c);
    }

    private static void drawFilledBox(PoseStack.Pose pose, VertexConsumer b, AABB box, int c) {
        float x1=(float)box.minX,y1=(float)box.minY,z1=(float)box.minZ,x2=(float)box.maxX,y2=(float)box.maxY,z2=(float)box.maxZ;
        quad(b,pose,x1,y1,z1,x2,y1,z1,x2,y1,z2,x1,y1,z2,c);
        quad(b,pose,x1,y2,z1,x1,y2,z2,x2,y2,z2,x2,y2,z1,c);
        quad(b,pose,x1,y1,z1,x1,y2,z1,x2,y2,z1,x2,y1,z1,c);
        quad(b,pose,x1,y1,z2,x2,y1,z2,x2,y2,z2,x1,y2,z2,c);
        quad(b,pose,x1,y1,z1,x1,y1,z2,x1,y2,z2,x1,y2,z1,c);
        quad(b,pose,x2,y1,z1,x2,y2,z1,x2,y2,z2,x2,y1,z2,c);
    }
    private static void quad(VertexConsumer b, PoseStack.Pose pose, float x1,float y1,float z1,float x2,float y2,float z2,float x3,float y3,float z3,float x4,float y4,float z4,int c) {
        b.addVertex(pose,x1,y1,z1).setColor(c); b.addVertex(pose,x2,y2,z2).setColor(c); b.addVertex(pose,x3,y3,z3).setColor(c); b.addVertex(pose,x4,y4,z4).setColor(c);
    }
    private static void line(VertexConsumer b, PoseStack.Pose pose, float x1,float y1,float z1,float x2,float y2,float z2,int c) {
        b.addVertex(pose,x1,y1,z1).setColor(c); b.addVertex(pose,x2,y2,z2).setColor(c);
    }
    static int colorA(int c){ return (c>>>24)&255; }
}
