package net.iamaprogrammer.toggleableitemframes.test;

import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.Vec3;

public class FrameGameTest {
    @GameTest
    public void ordinaryFrame(GameTestHelper helper) {
        toggle(helper, EntityTypes.ITEM_FRAME);
    }

    @GameTest
    public void glowFrame(GameTestHelper helper) {
        toggle(helper, EntityTypes.GLOW_ITEM_FRAME);
    }

    private void toggle(GameTestHelper helper, EntityType<? extends ItemFrame> type) {
        ItemFrame frame = helper.spawn(type, 2, 2, 2);
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        frame.setItem(new ItemStack(Items.DIAMOND));
        ItemStack original = frame.getItem().copy();
        player.setItemInHand(InteractionHand.OFF_HAND, new ItemStack(Items.STICK, 7));
        player.setShiftKeyDown(true);
        for (boolean invisible : new boolean[]{true, false}) {
            helper.assertTrue(frame.interact(player, InteractionHand.MAIN_HAND, Vec3.ZERO) == InteractionResult.SUCCESS, "Toggle must succeed");
            helper.assertTrue(frame.isInvisible() == invisible, "Visibility must flip");
            helper.assertTrue(ItemStack.matches(original, frame.getItem()), "Displayed item must be unchanged");
            helper.assertTrue(frame.getRotation() == 0, "Toggle must not rotate the displayed item");
            helper.assertTrue(player.getMainHandItem().isEmpty(), "Trigger uses an empty main hand");
            helper.assertTrue(player.getOffhandItem().getCount() == 7, "Toggle must not consume items");
        }
        helper.succeed();
    }

    @GameTest
    public void controls(GameTestHelper helper) {
        for (EntityType<? extends ItemFrame> type : java.util.List.of(EntityTypes.ITEM_FRAME, EntityTypes.GLOW_ITEM_FRAME)) {
            ItemFrame frame = helper.spawn(type, 2, 2, 2);
            Player player = helper.makeMockPlayer(GameType.SURVIVAL);
            frame.setItem(new ItemStack(Items.DIAMOND));
            frame.interact(player, InteractionHand.MAIN_HAND, Vec3.ZERO);
            helper.assertTrue(!frame.isInvisible() && frame.getRotation() == 1, "Standing interaction must rotate normally");
            player.setShiftKeyDown(true);
            player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.STICK, 7));
            frame.interact(player, InteractionHand.MAIN_HAND, Vec3.ZERO);
            helper.assertTrue(!frame.isInvisible() && player.getMainHandItem().getCount() == 7, "Held item must prevent toggle without consumption");
            player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
            frame.interact(player, InteractionHand.OFF_HAND, Vec3.ZERO);
            helper.assertTrue(!frame.isInvisible(), "Offhand interaction must not toggle");
            Player spectator = helper.makeMockPlayer(GameType.SPECTATOR);
            spectator.setShiftKeyDown(true);
            frame.interact(spectator, InteractionHand.MAIN_HAND, Vec3.ZERO);
            helper.assertTrue(!frame.isInvisible(), "Spectator interaction must not toggle");
        }
        helper.succeed();
    }

    @GameTest
    public void emptyFrames(GameTestHelper helper) {
        for (EntityType<? extends ItemFrame> type : java.util.List.of(EntityTypes.ITEM_FRAME, EntityTypes.GLOW_ITEM_FRAME)) {
            ItemFrame frame = helper.spawn(type, 2, 2, 2);
            Player player = helper.makeMockPlayer(GameType.SURVIVAL);
            player.setShiftKeyDown(true);
            frame.interact(player, InteractionHand.MAIN_HAND, Vec3.ZERO);
            helper.assertTrue(frame.isInvisible() && frame.getItem().isEmpty(), "Empty frame must toggle without inserting an item");
        }
        helper.succeed();
    }
}
