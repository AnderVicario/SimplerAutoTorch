package com.avicario.simplerautotorch.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.SwingAnimation;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.AnvilBlock;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CartographyTableBlock;
import net.minecraft.world.level.block.ComposterBlock;
import net.minecraft.world.level.block.CraftingTableBlock;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.GrindstoneBlock;
import net.minecraft.world.level.block.NoteBlock;
import net.minecraft.world.level.block.StonecutterBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.WallTorchBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class SimplerAutoTorchClient implements ClientModInitializer {
	public static final String MOD_ID = "simplerautotorch";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	private static final int PLACE_COOLDOWN_TICKS = 5;
	private static final KeyMapping.Category KEY_CATEGORY = KeyMapping.Category.register(
		Identifier.fromNamespaceAndPath(MOD_ID, "general")
	);

	private static AutoTorchConfig config;
	private KeyMapping openConfigKey;
	private int cooldownTicks;

	public static AutoTorchConfig getConfig() {
		if (config == null) {
			config = AutoTorchConfig.load();
		}
		return config;
	}

	@Override
	public void onInitializeClient() {
		config = AutoTorchConfig.load();
		this.openConfigKey = KeyMappingHelper.registerKeyMapping(
			new KeyMapping("key.simplerautotorch.open_config", InputConstants.KEY_K, KEY_CATEGORY)
		);
		ClientTickEvents.END_CLIENT_TICK.register(this::onEndClientTick);
	}

	private void onEndClientTick(Minecraft client) {
		while (this.openConfigKey.consumeClick()) {
			client.gui.setScreen(new AutoTorchScreen(client.gui.screen(), getConfig()));
		}

		if (this.cooldownTicks > 0) {
			this.cooldownTicks--;
			return;
		}

		AutoTorchConfig cfg = getConfig();
		if (!cfg.enabled || client.gui.screen() != null || client.isPaused()) {
			return;
		}

		LocalPlayer player = client.player;
		ClientLevel level = client.level;
		MultiPlayerGameMode gameMode = client.gameMode;
		if (player == null || level == null || gameMode == null) {
			return;
		}

		if (player.isSpectator() || !player.onGround()) {
			return;
		}

		InteractionHand hand = findTorchHand(player, cfg);
		if (hand == null) {
			return;
		}

		BlockPos feetPos = player.blockPosition();
		if (getLightLevel(level, feetPos, cfg) >= cfg.lightThreshold) {
			return;
		}

		boolean placed = false;
		if (cfg.placementMode.allowsFloor()) {
			placed = tryPlaceOnFloor(level, gameMode, player, hand, feetPos);
		}
		if (!placed && cfg.placementMode.allowsWall()) {
			placed = tryPlaceOnWall(level, gameMode, player, hand, feetPos);
		}
		if (placed) {
			this.cooldownTicks = PLACE_COOLDOWN_TICKS;
		}
	}

	private static boolean tryPlaceOnFloor(
		ClientLevel level,
		MultiPlayerGameMode gameMode,
		LocalPlayer player,
		InteractionHand hand,
		BlockPos feetPos
	) {
		if (!isReplaceableDry(level, feetPos)) {
			return false;
		}

		BlockPos belowPos = feetPos.below();
		if (isInteractiveBlock(level.getBlockState(belowPos))) {
			return false;
		}

		Block torchBlock = ((BlockItem) player.getItemInHand(hand).getItem()).getBlock();
		if (!torchBlock.defaultBlockState().canSurvive(level, feetPos)) {
			return false;
		}

		BlockHitResult hit = new BlockHitResult(
			Vec3.atCenterOf(belowPos).add(0.0, 0.5, 0.0),
			Direction.UP,
			belowPos,
			false
		);
		return tryUseTorch(gameMode, player, hand, hit);
	}

	private static boolean tryPlaceOnWall(
		ClientLevel level,
		MultiPlayerGameMode gameMode,
		LocalPlayer player,
		InteractionHand hand,
		BlockPos feetPos
	) {
		BlockPos[] candidates = { feetPos.above(), feetPos };
		for (BlockPos torchPos : candidates) {
			if (!isReplaceableDry(level, torchPos)) {
				continue;
			}
			for (Direction wallDir : Direction.Plane.HORIZONTAL) {
				BlockPos wallPos = torchPos.relative(wallDir);
				Direction face = wallDir.getOpposite();
				if (isInteractiveBlock(level.getBlockState(wallPos))) {
					continue;
				}
				if (!WallTorchBlock.canSurvive(level, torchPos, face)) {
					continue;
				}
				Vec3 hitPos = Vec3.atCenterOf(wallPos).add(face.getStepX() * 0.5, 0.0, face.getStepZ() * 0.5);
				BlockHitResult hit = new BlockHitResult(hitPos, face, wallPos, false);
				if (tryUseTorch(gameMode, player, hand, hit)) {
					return true;
				}
			}
		}
		return false;
	}

	private static boolean tryUseTorch(
		MultiPlayerGameMode gameMode,
		LocalPlayer player,
		InteractionHand hand,
		BlockHitResult hit
	) {
		InteractionResult result = gameMode.useItemOn(player, hand, hit);
		if (result instanceof InteractionResult.Success success) {
			if (success.shouldSwing()) {
				player.swing(hand, SwingAnimation.DEFAULT, false);
			}
			return true;
		}
		return false;
	}

	private static int getLightLevel(ClientLevel level, BlockPos pos, AutoTorchConfig cfg) {
		return cfg.blockLightOnly
			? level.getBrightness(LightLayer.BLOCK, pos)
			: level.getMaxLocalRawBrightness(pos);
	}

	private static boolean isReplaceableDry(ClientLevel level, BlockPos pos) {
		BlockState state = level.getBlockState(pos);
		return state.canBeReplaced() && state.getFluidState().isEmpty();
	}

	private static InteractionHand findTorchHand(LocalPlayer player, AutoTorchConfig cfg) {
		if (cfg.allowOffHand && isTorch(player.getItemInHand(InteractionHand.OFF_HAND).getItem())) {
			return InteractionHand.OFF_HAND;
		}
		if (cfg.allowMainHand && isTorch(player.getItemInHand(InteractionHand.MAIN_HAND).getItem())) {
			return InteractionHand.MAIN_HAND;
		}
		return null;
	}

	private static boolean isTorch(Item item) {
		return item == Items.TORCH || item == Items.SOUL_TORCH || item == Items.COPPER_TORCH;
	}

	private static boolean isInteractiveBlock(BlockState state) {
		if (state.hasBlockEntity()) {
			return true;
		}
		Block block = state.getBlock();
		return block instanceof CraftingTableBlock
			|| block instanceof CartographyTableBlock
			|| block instanceof GrindstoneBlock
			|| block instanceof StonecutterBlock
			|| block instanceof AnvilBlock
			|| block instanceof NoteBlock
			|| block instanceof TrapDoorBlock
			|| block instanceof DoorBlock
			|| block instanceof FenceGateBlock
			|| block instanceof BedBlock
			|| block instanceof ComposterBlock;
	}
}
