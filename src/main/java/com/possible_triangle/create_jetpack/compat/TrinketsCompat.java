package com.possible_triangle.create_jetpack.compat;

import com.possible_triangle.create_jetpack.flight.JetpackFlightHandler;
import com.possible_triangle.create_jetpack.item.JetpackItem;
import com.zurrtum.create.AllItemTags;
import com.zurrtum.create.content.equipment.armor.BacktankUtil;
import eu.pb4.trinkets.api.TrinketAttachment;
import eu.pb4.trinkets.api.TrinketsApi;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

public final class TrinketsCompat {

    private TrinketsCompat() {
    }

    public static void register() {
        BacktankUtil.addBacktankSupplier(entity -> {
            TrinketAttachment attachment = TrinketsApi.getAttachment(entity);
            List<ItemStack> stacks = new ArrayList<>();
            attachment.forEach((slot, stack) -> {
                if (stack.is(AllItemTags.PRESSURIZED_AIR_SOURCES)) {
                    stacks.add(stack);
                }
            });
            return stacks;
        });

        JetpackFlightHandler.addJetpackFinder(entity -> {
            TrinketAttachment attachment = TrinketsApi.getAttachment(entity);
            final ItemStack[] found = new ItemStack[1];
            attachment.forEach((slot, stack) -> {
                if (found[0] == null && stack.getItem() instanceof JetpackItem) {
                    found[0] = stack;
                }
            });
            return found[0];
        });
    }
}
