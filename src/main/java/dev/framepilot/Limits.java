package dev.framepilot;

import it.unimi.dsi.fastutil.longs.Long2IntOpenHashMap;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;

/** Decides what gets drawn. Render thread only; never changes anything but visuals. */
public final class Limits {
	private static final NearestLimit ENTITIES = new NearestLimit();
	private static final NearestLimit BLOCK_ENTITIES = new NearestLimit();
	private static final Long2IntOpenHashMap ITEMS_IN_BLOCK = new Long2IntOpenHashMap();
	private static final Long2IntOpenHashMap MOBS_IN_BLOCK = new Long2IntOpenHashMap();
	private static Object lastPass;

	private static int hiddenEntities;
	private static int hiddenBlockEntities;
	public static int lastHiddenEntities;
	public static int lastHiddenBlockEntities;
	public static long skippedParticles;

	private Limits() {
	}

	/** @param pass identifies the render pass, so a shader's shadow pass is counted separately */
	public static boolean showEntity(Entity entity, Object pass, double camX, double camY, double camZ) {
		if (!FramePilot.active() || isImportant(entity)) {
			return true;
		}
		if (pass != lastPass) {
			lastPass = pass;
			ITEMS_IN_BLOCK.clear();
			MOBS_IN_BLOCK.clear();
		}
		boolean show = fitsInBlock(entity) && ENTITIES.test(entity.distanceToSqr(camX, camY, camZ));
		if (!show) {
			hiddenEntities++;
		}
		return show;
	}

	private static boolean isImportant(Entity entity) {
		return entity instanceof Player
			|| entity instanceof EnderDragon
			|| entity instanceof WitherBoss
			|| entity.hasCustomName()
			|| entity.isCurrentlyGlowing();
	}

	private static boolean fitsInBlock(Entity entity) {
		if (entity instanceof ItemEntity) {
			return ITEMS_IN_BLOCK.addTo(entity.blockPosition().asLong(), 1) < scaled(FramePilot.config.itemsPerBlock);
		}
		if (entity instanceof Mob) {
			return MOBS_IN_BLOCK.addTo(entity.blockPosition().asLong(), 1) < scaled(FramePilot.config.mobsPerBlock);
		}
		return true;
	}

	public static boolean showBlockEntity(double distanceSqr) {
		if (!FramePilot.active() || BLOCK_ENTITIES.test(distanceSqr)) {
			return true;
		}
		hiddenBlockEntities++;
		return false;
	}

	public static int particleLimit() {
		return (int) (FramePilot.config.maxParticles * Governor.quality());
	}

	private static int scaled(int limit) {
		return Math.max(1, (int) Math.round(limit * Governor.quality()));
	}

	public static void endFrame() {
		ENTITIES.endFrame(scaled(FramePilot.config.maxEntities));
		BLOCK_ENTITIES.endFrame(scaled(FramePilot.config.maxBlockEntities));
		lastPass = null;
		lastHiddenEntities = hiddenEntities;
		lastHiddenBlockEntities = hiddenBlockEntities;
		hiddenEntities = 0;
		hiddenBlockEntities = 0;
	}

	public static void reset() {
		ENTITIES.reset();
		BLOCK_ENTITIES.reset();
	}
}
