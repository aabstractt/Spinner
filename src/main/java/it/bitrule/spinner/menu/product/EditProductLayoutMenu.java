package it.bitrule.spinner.menu.product;

import cn.nukkit.Player;
import cn.nukkit.Server;
import cn.nukkit.inventory.fake.FakeInventoryType;
import cn.nukkit.item.Item;
import cn.nukkit.item.ItemBed;
import cn.nukkit.utils.DyeColor;
import cn.nukkit.utils.TextFormat;
import it.bitrule.cyrus.server.event.inventory.InventoryClickEvent;
import it.bitrule.menuapi.object.buttons.Button;
import it.bitrule.menuapi.object.buttons.impl.BackButton;
import it.bitrule.menuapi.object.inventory.InventoryClickable;
import it.bitrule.menuapi.object.inventory.InventoryMenu;
import it.bitrule.menuapi.object.viewer.MenuViewer;
import it.bitrule.menuapi.object.viewer.SessionMenu;
import it.bitrule.spinner.Spinner;
import it.bitrule.spinner.event.MarketProductUpdateEvent;
import it.bitrule.spinner.event.MarketSearchProductsEvent;
import it.bitrule.spinner.menu.product.button.EmptyProductLayoutButton;
import it.bitrule.spinner.product.Product;
import lombok.NonNull;

import java.util.Objects;
import java.util.Optional;


public final class EditProductLayoutMenu extends InventoryMenu implements InventoryClickable {

    public EditProductLayoutMenu() {
        super(FakeInventoryType.DOUBLE_CHEST, Spinner.DEFAULT_TITLE);
    }

    /**
     * Refreshes the preview inventory of the prize editor.
     */
    public void adjustIntern(@NonNull String categoryName) {
        MarketSearchProductsEvent searchProductsEvent = new MarketSearchProductsEvent();
        Server.getInstance().getPluginManager().callEvent(searchProductsEvent);

        this.refresh(() -> {
            Spinner.adjustIntern(this);

            for (Product product : searchProductsEvent.getResults()) {
                if (!Objects.equals(product.getProductOptions().getCategory(), categoryName)) continue;

                this.addButton(new EmptyProductLayoutButton(
                        product,
                        Optional.of(product.getProductOptions().getSlot())
                                .filter(slot -> slot != -1)
                                .orElse(Spinner.safeSlot(this, 10)),
                        true
                ));
            }

            this.addButton(new BackButton(
                    Spinner.getSlotAtRow(5, 4),
                    new ItemBed(DyeColor.RED.getWoolData())
                            .setCustomName(TextFormat.colorize("&r&c&lBack")),
                    player -> Server.getInstance().executeCommand(player, "spinner editor")
            ));
        });
    }

    @Override
    public void onInventoryClickEvent(@NonNull InventoryClickEvent ev) {
        Player source = ev.getPlayer();
        if (!source.isOnline()) return;

        MenuViewer menuViewer = MenuViewer.byPlayer(source);
        if (menuViewer == null) return;

        SessionMenu currentSessionMenu = menuViewer.getCurrentSessionMenu();
        if (currentSessionMenu == null) return;
        if (ev.getSourceItem().isNull() && ev.getTargetItem().isNull()) return;

        if (!ev.isCursorClick() && !ev.getTargetInventory().equals(menuViewer.getInventory()) && !ev.getSourceInventory().equals(ev.getTargetInventory())) {
            ev.setCancelled();

            return;
        }

        Button button = this.getButtonBySlot(ev.getSourceSlot());
        if (!(button instanceof EmptyProductLayoutButton)) return;

        ((EmptyProductLayoutButton) button).setShowing(!ev.isCursorClick());

        int slot = ev.isCursorClick() ? ev.getSourceSlot() : ev.getTargetSlot();

        Server.getInstance()
                .getScheduler()
                .scheduleDelayedTask(
                        Spinner.instance,
                        () -> {
                            Spinner.updateSlot(
                                    currentSessionMenu.getInventoryMenu(),
                                    slot,
                                    viewer -> ((EmptyProductLayoutButton) button).isShowing() ? button.toNukkitItem(viewer) : Item.AIR
                            );

                            source.getCursorInventory().setItem(0, button.toNukkitItem(source));
                            },
                        3
                );

        if (ev.isCursorClick()) return;

        button.setSlot(slot);

        Product product = ((EmptyProductLayoutButton) button).getProduct();
        product.getProductOptions().setSlot(slot);

        Server.getInstance().getPluginManager().callEvent(new MarketProductUpdateEvent(source, product.getUniqueId()));

        Server.getInstance()
                .getScheduler()
                .scheduleDelayedTask(
                        Spinner.instance,
                        () -> source.getCursorInventory().clearAll(),
                        3
                );
    }
}