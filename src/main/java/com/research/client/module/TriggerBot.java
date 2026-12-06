package com.research.client.module;

import com.research.client.core.Category;
import com.research.client.core.Module;
import com.research.client.setting.*;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;

import java.util.Random;

public class TriggerBot extends Module {
    // --- targets ---
    private final BoolSetting players = add(new BoolSetting("Players", true));
    private final BoolSetting mobs = add(new BoolSetting("Mobs", true));
    private final BoolSetting animals = add(new BoolSetting("Animals", false));
    private final BoolSetting invisibles = add(new BoolSetting("Hit Invisibles", false));
    private final BoolSetting teammates = add(new BoolSetting("Hit Teammates", false));
    private final BoolSetting creative = add(new BoolSetting("Hit Creative Players", false));
    private final BoolSetting pets = add(new BoolSetting("Hit Tamed Pets", false));

    // --- weapon filter ---
    private final BoolSetting weaponOnly = add(new BoolSetting("Weapon Only", true));
    private final BoolSetting swords = add(new BoolSetting("Allow Swords", true));
    private final BoolSetting axes = add(new BoolSetting("Allow Axes", true));
    private final BoolSetting tridents = add(new BoolSetting("Allow Tridents", false));

    // --- timing ---
    private final NumSetting minCharge = add(new NumSetting("Min Charge", 0.95, 0.3, 1.0, 0.05));
    private final NumSetting delayMs = add(new NumSetting("Extra Delay (ms)", 0, 0, 300, 10));
    private final NumSetting jitterMs = add(new NumSetting("Random Delay (ms)", 0, 0, 150, 10));
    private final NumSetting reach = add(new NumSetting("Max Reach", 3.0, 2.0, 6.0, 0.1));

    // --- conditions ---
    private final BoolSetting onlyHolding = add(new BoolSetting("Only While Holding Attack", false));
    private final BoolSetting onlyCrits = add(new BoolSetting("Only Crits", false));
    private final BoolSetting noWhileUsing = add(new BoolSetting("Not While Using Item", true));
    private final BoolSetting noScreens = add(new BoolSetting("Not In Menus", true));

    // --- anti ghost hit ---
    private final BoolSetting antiGhost = add(new BoolSetting("Anti Ghost Hit", true));
    private final BoolSetting hasteOnly = add(new BoolSetting("Only With Haste", true));
    private final NumSetting maxHurt = add(new NumSetting("Max Target Hurt Time", 0, 0, 10, 1));
    private final NumSetting hasteDelay = add(new NumSetting("Haste Min Delay (ms)", 250, 0, 600, 10));
    private final BoolSetting hasteFullCharge = add(new BoolSetting("Haste Needs Full Charge", true));

    private final Random rng = new Random();
    private long lastHit;
    private long nextDelay;

    public TriggerBot() { super("TriggerBot", Category.COMBAT); }

    private boolean holdingWeapon() {
        ItemStack s = mc.player.getMainHandItem();
        return (swords.get() && s.is(ItemTags.SWORDS))
                || (axes.get() && s.is(ItemTags.AXES))
                || (tridents.get() && s.is(Items.TRIDENT));
    }

    private boolean validTarget(LivingEntity e) {
        if (!e.isAlive()) return false;
        if (e.isInvisible() && !invisibles.get()) return false;
        if (e.isAlliedTo(mc.player) && !teammates.get()) return false;
        if (e instanceof Player p) {
            if (!players.get()) return false;
            if (p.isCreative() && !creative.get()) return false;
            return true;
        }
        if (e instanceof TamableAnimal t && t.isTame() && !pets.get()) return false;
        if (e instanceof Monster) return mobs.get();
        if (e instanceof Animal) return animals.get();
        return false;
    }

    /** True if Haste is active and the anti-ghost-hit checks should run. */
    private boolean ghostGuardActive() {
        if (!antiGhost.get()) return false;
        return !hasteOnly.get() || mc.player.hasEffect(MobEffects.HASTE);
    }

    @Override protected void onEnable() { lastHit = 0; nextDelay = 0; }

    @Override public void onTick() {
        if (noScreens.get() && inScreen()) return;
        if (mc.hitResult == null || mc.hitResult.getType() != HitResult.Type.ENTITY) return;
        if (!(((EntityHitResult) mc.hitResult).getEntity() instanceof LivingEntity e)) return;

        if (onlyHolding.get() && !mc.options.keyAttack.isDown()) return;
        if (noWhileUsing.get() && mc.player.isUsingItem()) return;
        if (weaponOnly.get() && !holdingWeapon()) return;
        if (!validTarget(e)) return;

        // real reach check against the hitbox, not just the crosshair ray
        double dist2 = e.getBoundingBox().distanceToSqr(mc.player.getEyePosition());
        if (dist2 > reach.get() * reach.get()) return;

        if (onlyCrits.get() && !(mc.player.fallDistance > 0 && !mc.player.onGround()
                && !mc.player.onClimbable() && !mc.player.isInWater())) return;

        float charge = mc.player.getAttackStrengthScale(0.5f);
        long now = System.currentTimeMillis();

        double needCharge = minCharge.get();
        if (ghostGuardActive()) {
            // Haste speeds up the cooldown, so swings can land during the target's
            // invulnerability frames and deal no damage. Skip those swings.
            if (e.hurtTime > maxHurt.getInt()) return;
            if (now - lastHit < hasteDelay.get()) return;
            if (hasteFullCharge.get()) needCharge = 1.0;
        }
        if (charge < needCharge) return;

        if (nextDelay == 0) {
            nextDelay = (long) (delayMs.get() + (jitterMs.get() > 0 ? rng.nextInt((int) jitterMs.get() + 1) : 0));
        }
        if (now - lastHit < nextDelay) return;

        mc.gameMode.attack(mc.player, e);
        mc.player.swing(InteractionHand.MAIN_HAND);
        lastHit = now;
        nextDelay = 0;
    }
}
