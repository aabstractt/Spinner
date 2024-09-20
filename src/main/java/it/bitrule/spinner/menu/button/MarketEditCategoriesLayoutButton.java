package it.bitrule.spinner.menu.button;

import cn.nukkit.Player;
import cn.nukkit.block.BlockRedstoneTorch;
import cn.nukkit.item.Item;
import cn.nukkit.utils.TextFormat;
import it.bitrule.cyrus.server.event.inventory.InventoryClickEvent;
import it.bitrule.menuapi.object.buttons.Button;
import it.bitrule.menuapi.object.buttons.ButtonClickable;
import it.bitrule.menuapi.object.viewer.MenuViewer;
import it.bitrule.spinner.menu.MarketCategoryLayoutEditorMenu;
import lombok.Data;
import lombok.NonNull;

import java.util.List;

@Data
public final class MarketEditCategoriesLayoutButton implements Button, ButtonClickable {

    private final static @NonNull String[] LORE = new String[] {
            "&7Edit the preview layout of the categories",
            "&7this preview will be shown to the players",
            "&a",
            "&a&lActions:&r",
            "&a- &fLeft Click: &aStart Editing"
    };

    /**
     * The slot of the button
     */
    private final int slot;

    @Override
    public @NonNull Item toNukkitItem(@NonNull Player player) {
        return new BlockRedstoneTorch().toItem()
                .setCustomName(TextFormat.colorize("&r&9&lEdit Categories Layout"))
                .setLore(TextFormat.colorize("&r" + String.join("\n", LORE)));
    }

    @Override
    public boolean onClick(@NonNull MenuViewer viewer, @NonNull InventoryClickEvent ev) {
        Player source = viewer.toPlayer();
        if (source == null || !source.isOnline()) return false;

        MarketCategoryLayoutEditorMenu layoutEditor = new MarketCategoryLayoutEditorMenu();
        layoutEditor.adjustIntern();

        layoutEditor.open(source, 1);

        return true;
    }
}