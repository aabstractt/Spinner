package it.bitrule.spinner.listener;

import cn.nukkit.event.EventHandler;
import cn.nukkit.event.Listener;
import it.bitrule.spinner.MarketStorage;
import it.bitrule.spinner.event.MarketRetrieveProductsEvent;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public final class MarketRetrieveProductsListener implements Listener {

    /**
     * This is the storage of the market items
     */
    private final @NonNull MarketStorage storage;

    @EventHandler
    public void onMarketRetrieveProductsEvent(@NonNull MarketRetrieveProductsEvent ev) {
        ev.setCategories(this.storage.getCategories());
        ev.setResults(this.storage.getProducts());
    }
}