package it.bitrule.spinner.listener;

import cn.nukkit.Player;
import cn.nukkit.Server;
import cn.nukkit.event.EventHandler;
import cn.nukkit.event.Listener;
import cn.nukkit.utils.TextFormat;
import it.bitrule.spinner.MarketStorage;
import it.bitrule.spinner.Spinner;
import it.bitrule.spinner.event.MarketCreateItemEvent;
import it.bitrule.spinner.item.MarketItem;
import it.bitrule.stray.common.utils.concurrency.Promise;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;

import java.util.UUID;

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

        MarketItem marketItem = new MarketItem(UUID.randomUUID(), ev.getItem());
        this.storage.getMarketItems().add(marketItem);

        source.sendMessage(Spinner.marketPrefix() + TextFormat.GREEN + "Item successfully added to the market!");

        Promise.runAsync(() -> this.storage.save(marketItem));
    }
}