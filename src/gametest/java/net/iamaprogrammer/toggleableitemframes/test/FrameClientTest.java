package net.iamaprogrammer.toggleableitemframes.test;

import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.iamaprogrammer.toggleableitemframes.ToggleableItemFramesClient;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.world.entity.decoration.GlowItemFrame;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

public class FrameClientTest implements FabricClientGameTest {
    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }

    @Override
    public void runTest(ClientGameTestContext context) {
        try (TestSingleplayerContext sp = context.worldBuilder().create()) {
            sp.getServer().runCommand("gamemode creative @a");
            sp.getServer().runCommand("time set noon");
            sp.getServer().runCommand("weather clear");
            sp.getServer().runOnServer(server -> {
                var level = server.overworld();
                var player = server.getPlayerList().getPlayers().getFirst();
                player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
                player.setShiftKeyDown(true);
                for (int x = -3; x <= 3; x++) {
                    for (int y = 100; y <= 105; y++) level.setBlockAndUpdate(new BlockPos(x, y, 0), Blocks.SMOOTH_QUARTZ.defaultBlockState());
                    for (int z = 1; z <= 7; z++) level.setBlockAndUpdate(new BlockPos(x, 100, z), Blocks.SMOOTH_QUARTZ.defaultBlockState());
                }
                for (int i = 0; i < 4; i++) {
                    ItemFrame frame = i < 2
                            ? new ItemFrame(level, new BlockPos(i - 1, 102, 1), Direction.SOUTH)
                            : new GlowItemFrame(level, new BlockPos(i - 1, 102, 1), Direction.SOUTH);
                    frame.setItem(new ItemStack(Items.DIAMOND));
                    level.addFreshEntity(frame);
                    if (i % 2 == 1) {
                        frame.interact(player, InteractionHand.MAIN_HAND, Vec3.ZERO);
                        check(frame.isInvisible(), "Sneaking empty-hand interaction must hide frame");
                        check(frame.getItem().is(Items.DIAMOND), "Toggle must preserve diamond");
                    }
                }
                player.setShiftKeyDown(false);
            });
            sp.getServer().runCommand("tp @a 0.5 101.1 6 180 0");
            sp.getConnection().waitForChunksRender();
            context.waitFor(client -> client.level.getEntitiesOfClass(ItemFrame.class, client.player.getBoundingBox().inflate(16)).size() == 4);
            context.runOnClient(client -> {
                var frames = client.level.getEntitiesOfClass(ItemFrame.class, client.player.getBoundingBox().inflate(16));
                check(!ToggleableItemFramesClient.ALWAYS_INVISIBLE, "Integrated server must support toggling");
                check(frames.stream().filter(ItemFrame::isInvisible).count() == 2, "Exactly two frames must be invisible");
                check(frames.stream().allMatch(f -> f.getItem().is(Items.DIAMOND)), "All four diamonds must remain displayed");
            });
            context.waitTicks(10);
            context.takeScreenshot("visible-and-invisible-frames");
            context.runOnClient(client -> {
                var frames = client.level.getEntitiesOfClass(ItemFrame.class, client.player.getBoundingBox().inflate(16));
                client.player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.ITEM_FRAME));
                check(frames.stream().noneMatch(ItemFrame::isInvisible), "Holding a frame must reveal invisible frames");
                client.player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.GLOW_ITEM_FRAME));
                check(frames.stream().noneMatch(ItemFrame::isInvisible), "Holding a glow frame must also reveal frames");
                ToggleableItemFramesClient.CONFIG.showInvisibleFramesWhenHeld(false);
                check(frames.stream().filter(ItemFrame::isInvisible).count() == 2, "Disabling reveal must preserve visibility");
                ToggleableItemFramesClient.CONFIG.showInvisibleFramesWhenHeld(true);
                client.player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
                ToggleableItemFramesClient.ALWAYS_INVISIBLE = true;
                check(frames.stream().allMatch(ItemFrame::isInvisible), "Unsupported server fallback must hide all frames");
                ToggleableItemFramesClient.ALWAYS_INVISIBLE = false;
                client.player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.ITEM_FRAME));
            });
            context.waitTicks(2);
            context.takeScreenshot("revealed-while-holding-frame");
            context.runOnClient(client -> client.player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY));
        }
    }
}
