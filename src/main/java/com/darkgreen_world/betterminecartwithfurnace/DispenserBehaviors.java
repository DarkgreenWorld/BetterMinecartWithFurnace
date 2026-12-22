package com.darkgreen_world.betterminecartwithfurnace;

import java.util.List;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.vehicle.minecart.MinecartFurnace;
import net.minecraft.world.item.FlintAndSteelItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.block.entity.DropperBlockEntity;
import net.minecraft.world.phys.AABB;

/** Dispensers aimed at a minecart with furnace: water bucket puts it out, flint and steel lights it again. */
public final class DispenserBehaviors {
	private DispenserBehaviors() {
	}

	public static ItemStack tryDispense(BlockSource source, ItemStack stack) {
		if (source.blockEntity() instanceof DropperBlockEntity || !stack.isItemEnabled(source.level().enabledFeatures())) {
			return null;
		}

		if (stack.is(Items.WATER_BUCKET)) {
			List<MinecartFurnace> minecarts = minecartsInFront(source);

			if (minecarts.isEmpty()) {
				return null;
			}

			boolean extinguished = false;

			for (MinecartFurnace minecart : minecarts) {
				extinguished |= Extinguishing.extinguish(minecart);
			}

			if (extinguished) {
				playSuccess(source);
			} else {
				source.level().levelEvent(1001, source.pos(), 0);
			}

			return stack;
		}

		if (stack.is(Items.FLINT_AND_STEEL)) {
			List<MinecartFurnace> minecarts = minecartsInFront(source).stream().filter(Extinguishing::isExtinguished).toList();

			if (minecarts.isEmpty()) {
				return null;
			}

			minecarts.forEach(minecart -> Extinguishing.reignite(minecart, source.center()));
			stack.hurtAndBreak(1, source.level(), null, item -> {});
			playSuccess(source);
			FlintAndSteelItem.playSound(source.level(), source.pos().relative(source.state().getValue(DispenserBlock.FACING)), SoundSource.BLOCKS);
			return stack;
		}

		return null;
	}

	private static List<MinecartFurnace> minecartsInFront(BlockSource source) {
		BlockPos target = source.pos().relative(source.state().getValue(DispenserBlock.FACING));
		return source.level().getEntitiesOfClass(MinecartFurnace.class, new AABB(target), Entity::isAlive);
	}

	/** Same click and smoke as a vanilla dispenser. */
	private static void playSuccess(BlockSource source) {
		source.level().levelEvent(1000, source.pos(), 0);
		source.level().levelEvent(2000, source.pos(), source.state().getValue(DispenserBlock.FACING).get3DDataValue());
	}
}
