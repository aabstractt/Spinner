package it.bitrule.spinner.listener;

import cn.nukkit.event.EventHandler;
import cn.nukkit.event.Listener;
import it.bitrule.spinner.MarketStorage;
import it.bitrule.spinner.event.MarketSearchProductsEvent;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public final class MarketSearchProductsListener implements Listener {

    /**
     * This is the storage of the market
     */
    private final @NonNull MarketStorage storage;

    @EventHandler
    public void onMarketSearchProductsEvent(@NonNull MarketSearchProductsEvent ev) {
        ev.setResults(this.storage.getProducts());
    }
}