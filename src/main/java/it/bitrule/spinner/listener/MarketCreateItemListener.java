package it.bitrule.spinner.listener;

import cn.nukkit.Player;
import cn.nukkit.event.EventHandler;
import cn.nukkit.event.Listener;
import cn.nukkit.item.Item;
import cn.nukkit.item.enchantment.Enchantment;
import cn.nukkit.utils.TextFormat;
import it.bitrule.spinner.MarketStorage;
import it.bitrule.spinner.Spinner;
import it.bitrule.spinner.event.MarketCreateItemEvent;
import it.bitrule.spinner.item.MarketItem;
import it.bitrule.spinner.item.MarketItemTracker;
import it.bitrule.spinner.menu.MarketItemOptionsEditorMenu;
import it.bitrule.stray.common.utils.concurrency.Promise;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;

import java.util.Arrays;
import java.util.HashMap;
import java.util.UUID;
import java.util.stream.Collectors;

@RequiredArgsConstructor
public final class MarketCreateItemListener implements Listener {

    /**
     * This is the storage of the market items
     */
    private final @NonNull MarketStorage storage;

    @EventHandler
    public void onMarketCreateItemEvent(@NonNull MarketCreateItemEvent ev) {
        Player source = ev.getSource();
        if (!source.isOnline()) return;

        Item item = ev.getItem();
        if (item.isNull()) {
            throw new IllegalArgumentException("The item cannot be null");
        }

        MarketItem marketItem = new MarketItem(
                UUID.randomUUID(),
                item.getId(),
                item.getDamage(),
                item.getCount(),
                Arrays.stream(item.getEnchantments())
                        .collect(Collectors.toMap(
                                Enchantment::getId,
                                Enchantment::getLevel,
                                (a, b) -> a,
                                HashMap::new
                        )),
                new MarketItemTracker()
        );
        marketItem.setOptionsEditorMenu(MarketItemOptionsEditorMenu.empty(marketItem));

        this.storage.getMarketItems().add(marketItem);

        source.sendMessage(Spinner.marketPrefix() + TextFormat.GREEN + "Item successfully added to the market!");

        Promise.runAsync(() -> this.storage.save(marketItem));
    }
}