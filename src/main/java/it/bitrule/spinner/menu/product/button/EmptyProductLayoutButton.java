package it.bitrule.spinner.menu.product.button;

import cn.nukkit.Player;
import cn.nukkit.item.Item;
import cn.nukkit.utils.TextFormat;
import it.bitrule.cyrus.server.event.inventory.InventoryClickEvent;
import it.bitrule.menuapi.object.buttons.Button;
import it.bitrule.menuapi.object.buttons.ButtonClickable;
import it.bitrule.menuapi.object.buttons.ButtonViewable;
import it.bitrule.menuapi.object.viewer.MenuViewer;
import it.bitrule.spinner.product.Product;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NonNull;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@AllArgsConstructor @Data
public final class EmptyProductLayoutButton implements Button, ButtonClickable, ButtonViewable {

    private final @NonNull Product product;

    private int slot;
    private boolean showing;

    @Override
    public @NonNull Item toNukkitItem(@NonNull Player player) {
        if (!player.isOnline()) {
            throw new NullPointerException("Player is not online.");
        }

        Item item = this.product.toNukkitItem().clone();
        item.setCustomName(item.getCustomName() + TextFormat.colorize("&r&7 (ID: &f" + this.product.getUniqueId().toString().substring(0, 8) + "&7)"));
        List<String> lore = new ArrayList<>(Arrays.asList(item.getLore()));

        int cost = this.product.getProductOptions().getCost();
        lore.addAll(Arrays.asList(
                TextFormat.GRAY.toString(),
                TextFormat.colorize("&r&g&lCurrent:&r"),
                TextFormat.colorize("&r&g- &fPrice: &r&g" + (cost > 0 ? cost + "$" : TextFormat.GREEN + TextFormat.BOLD.toString() + "FREE")),
                TextFormat.RED.toString(),
                TextFormat.colorize("&r&a&lActions:&r"),
                TextFormat.colorize("&r&a- &fLeft Click: &aMove")
        ));

        item.setLore(lore.toArray(new String[0]));

        return item;
    }

    @Override
    public boolean onClick(@NonNull MenuViewer viewer, @NonNull InventoryClickEvent ev) {
        return false;
    }
}