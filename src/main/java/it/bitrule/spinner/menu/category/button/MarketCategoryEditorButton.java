package it.bitrule.spinner.menu.category.button;

import cn.nukkit.Player;
import cn.nukkit.Server;
import cn.nukkit.item.Item;
import cn.nukkit.utils.TextFormat;
import it.bitrule.cyrus.server.event.inventory.InventoryClickEvent;
import it.bitrule.menuapi.object.buttons.Button;
import it.bitrule.menuapi.object.buttons.ButtonClickable;
import it.bitrule.menuapi.object.buttons.ButtonDraggable;
import it.bitrule.menuapi.object.buttons.ButtonDroppable;
import it.bitrule.menuapi.object.input.InputWrapper;
import it.bitrule.menuapi.object.inventory.InventoryMenu;
import it.bitrule.menuapi.object.viewer.MenuViewer;
import it.bitrule.menuapi.object.viewer.SessionMenu;
import it.bitrule.spinner.Spinner;
import it.bitrule.spinner.event.category.MarketUpdateCategoryEvent;
import it.bitrule.spinner.event.category.MarketDeleteCategoryEvent;
import it.bitrule.spinner.menu.category.MarketCategoriesEditorMenu;
import lombok.Data;
import lombok.NonNull;

@Data
public final class MarketCategoryEditorButton implements Button, ButtonClickable, ButtonDraggable, ButtonDroppable {

    /**
     * The id of the product
     */
    private final @NonNull String categoryName;
    /**
     * The item that represents the product
     */
    private final @NonNull Item item;
    /**
     * The slot of the button
     */
    private final int slot;

    @Override
    public @NonNull Item toNukkitItem(@NonNull Player player) {
        return this.item.clone()
                .setLore(
                        TextFormat.GRAY.toString(),
                        TextFormat.colorize("&r&u&lNOTES:"),
                        TextFormat.colorize("&r&u-&7 Use item with premade enchantments"),
                        TextFormat.colorize("&r&u-&7 to set the representative item"),
                        TextFormat.RED.toString(),
                        TextFormat.colorize("&r&a&lActions:"),
                        TextFormat.colorize("&r&a- &f[Q/Drop] Key: &cDelete Category &4[No Undo]"),
                        TextFormat.colorize("&r&a- &fLeft Click: &aEdit Display Name"),
                        TextFormat.colorize("&r&a- &fDrag: &aSet Representative Item")
                );
    }

    @Override
    public boolean onDrag(Player source, @NonNull Item sourceItem) {
        MenuViewer menuViewer = MenuViewer.byPlayer(source);
        if (menuViewer == null) return true;

        SessionMenu currentSessionMenu = menuViewer.getCurrentSessionMenu();
        if (currentSessionMenu == null) return true;

        InventoryMenu inventoryMenu = currentSessionMenu.getInventoryMenu();
        if (!(inventoryMenu instanceof MarketCategoriesEditorMenu)) return true;

        Server.getInstance().getPluginManager().callEvent(new MarketUpdateCategoryEvent<>(
                this.categoryName,
                "representative-item",
                sourceItem
        ));

        Server.getInstance().getScheduler().scheduleDelayedTask(
                Spinner.instance,
                () -> ((MarketCategoriesEditorMenu) inventoryMenu).adjustIntern(),
                3
        );

        return true;
    }

    @Override
    public boolean onClick(@NonNull MenuViewer viewer, @NonNull InventoryClickEvent ev) {
        Player source = viewer.toPlayer();
        if (source == null || !source.isOnline()) return false;

        InputWrapper.listenInput(
                source,
                TextFormat.colorize("&u&l< Editor Mode >&r\n&7Provide a name"),
                inputHandler -> {
                    String textRaw = inputHandler.getTextRaw().trim();
                    if (textRaw.isEmpty()) {
                        source.sendMessage(TextFormat.RED + "The name cannot be empty");

                        return false;
                    }

                    if (textRaw.equalsIgnoreCase("cancel")) {
                        source.sendMessage(TextFormat.DARK_RED + "The operation has been cancelled");

                        return true;
                    }

                    Server.getInstance().getPluginManager().callEvent(new MarketUpdateCategoryEvent<>(
                            this.categoryName,
                            "display-name",
                            inputHandler.getText()
                    ));

                    source.sendMessage(Spinner.marketPrefix() + TextFormat.GREEN + "The display name has been updated to " + TextFormat.WHITE + inputHandler.getText());

                    return true;
                }
        );

        return true;
    }

    @Override
    public boolean onDrop(@NonNull MenuViewer menuViewer) {
        Player source = menuViewer.toPlayer();
        if (source == null || !source.isOnline()) return false;

        SessionMenu currentSessionMenu = menuViewer.getCurrentSessionMenu();
        if (currentSessionMenu == null) return false;

        InventoryMenu inventoryMenu = currentSessionMenu.getInventoryMenu();
        if (!(inventoryMenu instanceof MarketCategoriesEditorMenu)) return false;

        MarketDeleteCategoryEvent event = new MarketDeleteCategoryEvent(source, this.categoryName);
        Server.getInstance().getPluginManager().callEvent(event);

        if (event.isCancelled()) return false;

        ((MarketCategoriesEditorMenu) inventoryMenu).adjustIntern();

        Server.getInstance().getScheduler().scheduleTask(() -> ((MarketCategoriesEditorMenu) inventoryMenu).adjustIntern());

        return true;
    }
}