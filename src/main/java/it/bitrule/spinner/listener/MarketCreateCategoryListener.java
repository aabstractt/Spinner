package it.bitrule.spinner.listener;

import cn.nukkit.event.EventHandler;
import cn.nukkit.event.Listener;
import it.bitrule.spinner.MarketStorage;
import it.bitrule.spinner.event.MarketCreateCategoryEvent;
import it.bitrule.stray.common.utils.concurrency.Promise;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public final class MarketCreateCategoryListener implements Listener {

    /**
     * This is the storage of the market
     */
    private final @NonNull MarketStorage storage;

    @EventHandler
    public void onMarketCreateCategoryEvent(@NonNull MarketCreateCategoryEvent ev) {
        ev.setCancelled(this.storage.getCategories().keySet()
                .stream()
                .anyMatch(categoryName -> categoryName.equalsIgnoreCase(ev.getName()))
        );

        if (ev.isCancelled()) return;

        this.storage.getCategories().put(ev.getName(), -1);

        Promise.runAsync(this.storage::saveCategories);
    }
}