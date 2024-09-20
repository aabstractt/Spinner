package it.bitrule.spinner.listener;

import cn.nukkit.event.EventHandler;
import cn.nukkit.event.Listener;
import it.bitrule.spinner.MarketStorage;
import it.bitrule.spinner.event.editor.MarketItemUpdateEvent;
import it.bitrule.spinner.item.MarketItemTracker;
import it.bitrule.stray.common.utils.concurrency.Promise;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;

import java.util.Optional;

@RequiredArgsConstructor
public final class MarketItemUpdateListener implements Listener {

    /**
     * This is the storage of the market items
     */
    private final @NonNull MarketStorage storage;

    @EventHandler
    public void onMarketItemUpdateEvent(@NonNull MarketItemUpdateEvent<?> ev) {
        this.storage.getMarketItems().stream()
                .filter(item -> item.getUniqueId().equals(ev.getItemId()))
                .findFirst()
                .ifPresent(marketItem -> {
                    MarketItemTracker tracker = marketItem.getTracker();
                    if (ev.getKey().equalsIgnoreCase("item-type-key")) {
                        tracker.setItemTypeKey(ev.getValue().toString());
                    } else if (ev.getKey().equalsIgnoreCase("item-key-value")) {
                        if (!tracker.getItemTypeValues().remove(ev.getValue().toString())) {
                            tracker.getItemTypeValues().add(ev.getValue().toString());
                        }
                    }

                    Optional.ofNullable(marketItem.getOptionsEditorMenu()).ifPresent(menu -> menu.update(marketItem));

                    Promise.runAsync(() -> this.storage.save(marketItem));
                });
    }
}