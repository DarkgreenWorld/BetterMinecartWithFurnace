package com.darkgreen_world.betterminecartwithfurnace.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.vehicle.minecart.AbstractMinecart;
import net.minecraft.world.entity.vehicle.minecart.MinecartBehavior;
import net.minecraft.world.entity.vehicle.minecart.MinecartFurnace;
import net.minecraft.world.entity.vehicle.minecart.NewMinecartBehavior;
import net.minecraft.world.level.block.state.properties.RailShape;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(NewMinecartBehavior.class)
public abstract class NewMinecartBehaviorMixin extends MinecartBehavior {

	protected NewMinecartBehaviorMixin(AbstractMinecart minecart) {
		super(minecart);
	}

	@WrapMethod(method = "stepAlongTrack")
	private double betterMinecartWithFurnace$followTrack(BlockPos pos, RailShape shape, double movementLeft, Operation<Double> original) {
		if (!(this.minecart instanceof MinecartFurnace furnace) || this.level().isClientSide()) {
			return original.call(pos, shape, movementLeft);
		}

		Vec3 before = this.getDeltaMovement().horizontal();
		double rest = original.call(pos, shape, movementLeft);
		double pushLen = furnace.push.horizontalDistance();
		double beforeLen = before.horizontalDistance();
		if (pushLen < 1.0E-6 || beforeLen < 1.0E-6) {
			return rest;
		}

		Vec3 after = this.getDeltaMovement().horizontal();
		double afterLen = after.horizontalDistance();
		if (afterLen < 1.0E-6) {
			return rest;
		}

		double dot = furnace.push.x * before.x + furnace.push.z * before.z;
		if (Math.abs(dot) < 1.0E-6 * pushLen * beforeLen) {
			return rest;
		}

		furnace.push = after.scale(Math.copySign(pushLen / afterLen, dot));
		return rest;
	}
}
