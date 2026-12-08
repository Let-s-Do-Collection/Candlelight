package net.satisfy.candlelight.client.overlay;

import net.satisfy.candlelight.platform.PlatformHelper;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.satisfy.candlelight.core.block.TableSetBlock;
import net.satisfy.candlelight.core.block.entity.TableSetBlockEntity;
import net.satisfy.candlelight.core.registry.ObjectRegistry;
import net.satisfy.candlelight.core.util.Wearables;
import net.satisfy.foundation.overlay.BlockInfoProvider;
import net.satisfy.foundation.overlay.InfoSection;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public class TableSetInfoProvider implements BlockInfoProvider {
    @Override
    public List<InfoSection> describe(Level level, BlockPos pos, BlockState state, @Nullable BlockHitResult hit) {
        if (!PlatformHelper.showTableSetInfo() || !(state.getBlock() instanceof TableSetBlock) || !(level.getBlockEntity(pos) instanceof TableSetBlockEntity tableSet)) {
            return List.of();
        }
        Player player = Minecraft.getInstance().player;
        if (player == null) {
            return List.of();
        }

        List<InfoSection> sections = new ArrayList<>();
        ItemStack dish = tableSet.getInventory().isEmpty() ? ItemStack.EMPTY : tableSet.getInventory().get(0);
        if (dish.isEmpty()) {
            sections.add(InfoSection.title(Component.translatable("hud.candlelight.table_set.no_dish").withStyle(ChatFormatting.GOLD)));
        } else {
            Component note = TableSetBlock.isServedDish(dish)
                    ? Component.translatable("hud.candlelight.table_set.served_dish").withStyle(ChatFormatting.GREEN)
                    : Component.translatable("hud.candlelight.table_set.plain_food").withStyle(ChatFormatting.GRAY);
            sections.add(InfoSection.rows(Component.translatable("hud.candlelight.table_set.on_table_set"), List.of(InfoSection.Row.item(dish, note))));
        }

        int courses = TableSetBlock.countCourses(level, pos, state, player);
        List<InfoSection.Row> rows = new ArrayList<>();
        rows.add(row(ObjectRegistry.NAPKIN.get().getDefaultInstance(), state, TableSetBlock.NAPKIN, "napkin"));
        rows.add(row(ObjectRegistry.GLASS.get().getDefaultInstance(), state, TableSetBlock.GLASS, "glass"));
        rows.add(row(ObjectRegistry.WINE_GLASS.get().getDefaultInstance(), state, TableSetBlock.WINE_GLASS, "wine_glass"));
        rows.add(InfoSection.Row.item(ObjectRegistry.GLASS.get().getDefaultInstance(), status(TableSetBlock.hasDrink(state), "drink")));
        rows.add(InfoSection.Row.item(Items.CANDLE.getDefaultInstance(), status(TableSetBlock.hasLight(level, pos), "light")));
        rows.add(InfoSection.Row.item(ObjectRegistry.DRESS.get().getDefaultInstance(), status(Wearables.isElegantlyDressed(player), "outfit")));
        sections.add(InfoSection.rows(Component.translatable("hud.candlelight.table_set.courses", TableSetBlock.rating(courses)), rows));

        boolean cloche = state.getValue(TableSetBlock.CLOCHE);
        if (cloche) {
            sections.add(InfoSection.title(Component.translatable("hud.candlelight.table_set.cloche").withStyle(ChatFormatting.GOLD)));
        }
        if (dish.isEmpty()) {
            sections.add(hint("serve_hint"));
        } else if (!cloche) {
            sections.add(hint("eat_hint"));
        }
        if (TableSetBlock.hasDrink(state)) {
            sections.add(hint("drink_hint"));
        } else if (PlatformHelper.enableTableDrinks() && (state.getValue(TableSetBlock.GLASS) || state.getValue(TableSetBlock.WINE_GLASS))) {
            sections.add(hint("pour_hint"));
        }
        if (!state.getValue(TableSetBlock.NAPKIN) || !state.getValue(TableSetBlock.GLASS) || !state.getValue(TableSetBlock.WINE_GLASS)) {
            sections.add(hint("add_hint"));
        }
        if (state.getValue(TableSetBlock.NAPKIN) || state.getValue(TableSetBlock.GLASS) || state.getValue(TableSetBlock.WINE_GLASS)) {
            sections.add(hint("take_hint"));
        }
        if (cloche) {
            sections.add(hint("cloche_hint"));
        }
        return sections;
    }

    private static InfoSection hint(String key) {
        return InfoSection.title(Component.translatable("hud.candlelight.table_set." + key).withStyle(ChatFormatting.GRAY));
    }

    private static InfoSection.Row row(ItemStack icon, BlockState state, BooleanProperty property, String key) {
        return InfoSection.Row.item(icon, status(state.getValue(property), key));
    }

    private static Component status(boolean done, String key) {
        Component name = Component.translatable("hud.candlelight.table_set." + key);
        return done
                ? Component.literal("✔ ").append(name).withStyle(ChatFormatting.GREEN)
                : Component.literal("✘ ").append(name).withStyle(ChatFormatting.GRAY);
    }
}
