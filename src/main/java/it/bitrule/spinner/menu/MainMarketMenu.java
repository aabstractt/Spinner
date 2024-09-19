package it.bitrule.spinner.menu;

import cn.nukkit.inventory.InventoryType;
import cn.nukkit.inventory.PlayerInventory;
import cn.nukkit.item.Item;
import cn.nukkit.item.enchantment.Enchantment;
import it.bitrule.cyrus.server.event.inventory.InventoryClickEvent;
import it.bitrule.menuapi.object.inventory.InventoryClickable;
import it.bitrule.menuapi.object.inventory.InventoryMenu;
import it.bitrule.spinner.item.MarketItem;
import it.bitrule.spinner.MarketStorage;
import it.bitrule.spinner.menu.button.MarketItemEditorButton;
import lombok.NonNull;

import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;

public final class MainMarketMenu extends InventoryMenu implements InventoryClickable {

    private final @NonNull MarketStorage storage;

    public MainMarketMenu(@NonNull MarketStorage storage) {
        super(InventoryType.DOUBLE_CHEST, "Black Market (Editor)");

        this.storage = storage;
    }

    public void update() {
        this.refresh(() -> {
            Item sorroundItem = Item.get(Item.STAINED_GLASS_PANE, 15);
            sorroundItem.setCustomName(" ");
            sorroundItem.addEnchantment(Enchantment.getEnchantment(Enchantment.ID_PROTECTION_ALL).setLevel(1));

            surroundInventory(this, sorroundItem);

            AtomicInteger slotCounter = new AtomicInteger(0);
            for (MarketItem marketItem : this.storage.getMarketItems()) {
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

        AtomicInteger slotCounter = new AtomicInteger(0);
        while (this.storage.getMarketItems().stream().anyMatch(item -> item.getSlot() == slotCounter.get())) {
            slotCounter.incrementAndGet();
        }

        MarketItem marketItem = new MarketItem(UUID.randomUUID(), ev.getSourceItem());
        marketItem.setSlot(slotCounter.get());

        this.storage.getMarketItems().add(marketItem);
        // TODO: Save the storage

        this.update();
    }
}