package it.bitrule.spinner.menu;

import cn.nukkit.Server;
import cn.nukkit.inventory.InventoryType;
import cn.nukkit.inventory.PlayerInventory;
import cn.nukkit.item.Item;
import cn.nukkit.item.enchantment.Enchantment;
import it.bitrule.cyrus.server.event.inventory.InventoryClickEvent;
import it.bitrule.menuapi.object.inventory.InventoryClickable;
import it.bitrule.menuapi.object.inventory.InventoryMenu;
import it.bitrule.spinner.event.MarketCreateItemEvent;
import it.bitrule.spinner.event.MarketRetrieveItemsEvent;
import it.bitrule.spinner.item.MarketItem;
import it.bitrule.spinner.menu.button.MarketItemEditorButton;
import lombok.NonNull;

import java.util.concurrent.atomic.AtomicInteger;

public final class MainMarketEditorMenu extends InventoryMenu implements InventoryClickable {

    public MainMarketEditorMenu() {
        super(InventoryType.DOUBLE_CHEST, "Black Market (Editor)");
    }

    public void update() {
        MarketRetrieveItemsEvent ev = new MarketRetrieveItemsEvent();
        Server.getInstance().getPluginManager().callEvent(ev);

        this.refresh(() -> {
            Item sorroundItem = Item.get(Item.STAINED_GLASS_PANE, 15);
            sorroundItem.setCustomName(" ");
            sorroundItem.addEnchantment(Enchantment.getEnchantment(Enchantment.ID_PROTECTION_ALL).setLevel(1));

            surroundInventory(this, sorroundItem);

            AtomicInteger slotCounter = new AtomicInteger(0);
            for (MarketItem marketItem : ev.getResults()) {
                while (this.getButtonBySlot(slotCounter.get()) != null) {
                    slotCounter.incrementAndGet();
                }

                this.addButton(new MarketItemEditorButton(marketItem.getUniqueId(), marketItem.getNukkitItem(), slotCounter.get()));
            }
        });
    }

    @Override
    public void onInventoryClickEvent(@NonNull InventoryClickEvent ev) {
        if (!ev.getClick().isShiftClick()) return;
        if (!(ev.getSourceInventory() instanceof PlayerInventory)) return;

        MarketCreateItemEvent event = new MarketCreateItemEvent(ev.getPlayer(), ev.getSourceItem());
        Server.getInstance().getPluginManager().callEvent(event);

        this.update();
    }
}