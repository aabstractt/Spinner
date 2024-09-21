package it.bitrule.spinner.listener;

import cn.nukkit.event.EventHandler;
import cn.nukkit.event.Listener;
import it.bitrule.spinner.MarketStorage;
import it.bitrule.spinner.event.MarketProductUpdateEvent;
import it.bitrule.stray.common.utils.concurrency.Promise;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;

import java.util.Optional;

@RequiredArgsConstructor
public final class MarketProductUpdateListener implements Listener {

    /**
     * This is the storage of the market
     */
    private final @NonNull MarketStorage storage;

    @EventHandler
    public void onMarketProductUpdateEvent(@NonNull MarketProductUpdateEvent ev) {
        this.storage.getProducts().stream()
                .filter(product -> product.getUniqueId().equals(ev.getProductId()))
                .findFirst()
                .ifPresent(product -> {
                    Optional.ofNullable(product.getProductInfo().getOptionsEditorMenu()).ifPresent(menu -> menu.adjustIntern(product));

                    Promise.runAsync(() -> this.storage.save(product));
                });
    }
}