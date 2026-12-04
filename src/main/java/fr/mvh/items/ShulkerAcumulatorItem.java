package fr.mvh.items;

import dev.emi.trinkets.api.SlotReference;
import dev.emi.trinkets.api.TrinketItem;
import fr.mvh.effects.ModMobEffects;
import io.github.ladysnake.pal.VanillaAbilities;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundUpdateMobEffectPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class ShulkerAcumulatorItem extends TrinketItem {

    public static final int MAX_POWER = 1200;
    public static final int CHARGE_AMOUNT = 120;
    public static final int CONSUMPTION_AMOUNT = 1;

    public ShulkerAcumulatorItem(Properties settings) {
        super(settings);
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int i, boolean bl) {
        super.inventoryTick(stack, level, entity, i, bl);
        if (entity instanceof Player player) {
            if (!player.level().isClientSide() && player instanceof ServerPlayer sp) {
                if (sp.hasEffect(ModMobEffects.CONDUIT_FLIGHT) && sp.getEffect(ModMobEffects.CONDUIT_FLIGHT).getAmplifier() >= 1 ) return;
                int power = getPower(stack);
                if (power > 0) {
                    if (VanillaAbilities.FLYING.isEnabledFor(player)) {
                        setPower(stack, power - CONSUMPTION_AMOUNT);
                    }
                    if (level.getGameTime() % 40 != 0) return;

                    if (sp.hasEffect(ModMobEffects.CONDUIT_FLIGHT)) {
                        MobEffectInstance effectInstance = sp.getEffect(ModMobEffects.CONDUIT_FLIGHT);
                        effectInstance.update(new MobEffectInstance(ModMobEffects.CONDUIT_FLIGHT, 260, 0, true, true));
                        sp.connection.send(new ClientboundUpdateMobEffectPacket(sp.getId(), effectInstance));
                        return;
                    }
                    sp.addEffect(new MobEffectInstance(ModMobEffects.CONDUIT_FLIGHT, 260, 0, true, true));
                }
            }
        }
    }

    @Override
    public void tick(ItemStack stack, SlotReference slot, LivingEntity entity) {
        super.tick(stack, slot, entity);
        inventoryTick(stack, entity.level(), entity, 0, false);
    }

    @Override
    public boolean isBarVisible(ItemStack itemStack) {
        return getPower(itemStack) < getMaxPower() - 1;
    }

    @Override
    public int getBarWidth(ItemStack itemStack) {
        return Math.round((float)getPower(itemStack) * 13.0f / (float)getMaxPower());
    }

    @Override
    public int getBarColor(ItemStack itemStack) {
        return 0xC7C38D;
    }

    @Override
    public void appendHoverText(ItemStack itemStack, @Nullable Level level, List<Component> list, TooltipFlag tooltipFlag) {
        if (tooltipFlag.isAdvanced()) {
            list.add(Component.translatable("tooltip.more-conduits.accumulator_power", getPower(itemStack), getMaxPower()));
        }
    }

    public static int getMaxPower() {
        return MAX_POWER;
    }

    public static int getPower(ItemStack stack) {
        CompoundTag tag = stack.getOrCreateTag();
        if (!tag.contains("power", CompoundTag.TAG_INT)) tag.putInt("power", 0);
        return tag.getInt("power");
    }

    public static void setPower(ItemStack stack, int power) {
        CompoundTag tag = stack.getOrCreateTag();
        tag.putInt("power", Math.max(0, Math.min(power, getMaxPower())));
    }

    public static void charge(ItemStack stack) {
        int power = getPower(stack);
        setPower(stack, power + CHARGE_AMOUNT);
    }

}
