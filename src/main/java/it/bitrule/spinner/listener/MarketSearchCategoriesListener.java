package it.bitrule.spinner.listener;

import cn.nukkit.event.EventHandler;
import cn.nukkit.event.Listener;
import it.bitrule.spinner.MarketStorage;
import it.bitrule.spinner.event.MarketSearchCategoriesEvent;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public final class MarketSearchCategoriesListener implements Listener {

    /**
     * This is the storage of the market
     */
    private final @NonNull MarketStorage storage;

    @EventHandler
    public void onMarketSearchCategoriesEvent(@NonNull MarketSearchCategoriesEvent ev) {
        ev.setResults(this.storage.getCategories());
    }
}