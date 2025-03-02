package it.bitrule.spinner.menu.button;

import cn.nukkit.Player;
import cn.nukkit.Server;
import cn.nukkit.item.Item;
import cn.nukkit.utils.TextFormat;
import it.bitrule.chorpi.faction.Faction;
import it.bitrule.chorpi.registry.FactionRegistry;
import it.bitrule.cyrus.server.event.inventory.InventoryClickEvent;
import it.bitrule.menuapi.object.buttons.Button;
import it.bitrule.menuapi.object.buttons.ButtonClickable;
import it.bitrule.menuapi.object.viewer.MenuViewer;
import it.bitrule.menuapi.object.viewer.SessionMenu;
import it.bitrule.spinner.Spinner;
import it.bitrule.spinner.product.Product;
import it.bitrule.spuffer.ResolverItemTypeEvent;
import lombok.Data;
import lombok.NonNull;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

@Data
public final class DefaultProductButton implements Button, ButtonClickable {

    /**
     * The product that the button represents
     */
    private final @NonNull Product product;
    /**
     * The slot of the button
     */
    private final int slot;

    @Override
    public @NonNull Item toNukkitItem(@NonNull Player player) {
        Item item = this.product.toNukkitItem();
        List<String> lore = new ArrayList<>(Arrays.asList(item.getLore()));

        int cost = this.product.getProductOptions().getCost();
        lore.addAll(Arrays.asList(
                TextFormat.GRAY.toString(),
                TextFormat.colorize("&r&g&lCurrent:&r"),
                TextFormat.colorize("&r&7- &fPrice: &r&g" + (cost > 0 ? cost + "$" : TextFormat.GREEN + TextFormat.BOLD.toString() + "FREE")),
                TextFormat.GRAY.toString()
        ));

        if (FactionRegistry.getInstance()
                .getFactionByPlayer(player)
                .map(faction -> faction.getFactionData().getPoints() >= cost)
                .orElse(cost <= 0)
        ) {
            lore.add(TextFormat.colorize("&r&aClick to purchase"));
        } else {
            lore.add(TextFormat.colorize("&r&cYou can't purchase this product"));
        }

        return item.setLore(lore.toArray(new String[0]));
    }

    @Override
    public boolean onClick(@NonNull MenuViewer viewer, @NonNull InventoryClickEvent ev) {
        Player source = viewer.toPlayer();
        if (source == null || !source.isOnline()) return false;

        SessionMenu sessionMenu = viewer.getCurrentSessionMenu();
        if (sessionMenu == null) return false;

        String itemTypeKey = this.product.getProductOptions().getItemTypeKey();
        if (itemTypeKey == null) {
            throw new IllegalStateException("The product " + this.product.getUniqueId() + " has no item type key");
        }

        int cost = this.product.getProductOptions().getCost();

        Faction faction = FactionRegistry.getInstance()
                .getFactionByPlayer(source)
                .orElse(null);
        if (cost > 0 && faction == null) {
            source.sendMessage(TextFormat.RED + "You can't purchase this product");

            return true;
        }

        if (cost > 0 && faction.getFactionData().getPoints() < cost) {
            source.sendMessage(TextFormat.RED + "You don't have enough points to purchase this product");

            return true;
        }

        if (cost > 0 && !Objects.equals(faction.getFactionData().getOwnershipXuid(), source.getLoginChainData().getXUID())) {
            source.sendMessage(TextFormat.RED + "Only the owner of the faction can purchase this product");

            return true;
        }

        ResolverItemTypeEvent event = new ResolverItemTypeEvent(itemTypeKey, this.product.getProductOptions().getItemTypeValues());
        event.setOutput(this.product.toNukkitItem()); // Assign the product as default output,
        Server.getInstance().getPluginManager().callEvent(event);

        if (source.getInventory().canAddItem(event.getOutput())) {
            source.getInventory().addItem(event.getOutput());
        } else {
            source.dropItem(event.getOutput());
        }

        if (cost <= 0) return true;

        FactionRegistry.getInstance()
                .getFactionByPlayer(source)
                .map(Faction::getFactionData)
                .ifPresent(factionData -> factionData.setPoints(factionData.getPoints() - this.product.getProductOptions().getCost()));

        Server.getInstance().getScheduler().scheduleDelayedTask(
                () -> Spinner.updateSlot(
                        sessionMenu.getInventoryMenu(),
                        this.slot,
                        this::toNukkitItem
                ),
                4
        );

        return true;
    }
}