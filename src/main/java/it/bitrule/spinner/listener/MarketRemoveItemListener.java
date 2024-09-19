package it.bitrule.spinner.listener;

import cn.nukkit.Player;
import cn.nukkit.event.EventHandler;
import cn.nukkit.event.Listener;
import cn.nukkit.utils.TextFormat;
import it.bitrule.spinner.MarketStorage;
import it.bitrule.spinner.Spinner;
import it.bitrule.spinner.event.MarketRemoveItemEvent;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public final class MarketRemoveItemListener implements Listener {

    /**
     * This is the storage of the market items
     */
    private final @NonNull MarketStorage storage;

    @EventHandler
    public void onRemoveMarketItem(@NonNull MarketRemoveItemEvent ev) {
        Player source = ev.getSource();
        if (!source.isOnline()) return;

        if (this.storage.getMarketItems().removeIf(marketItem -> marketItem.getUniqueId().equals(ev.getItemId()))) {
            source.sendMessage(Spinner.marketPrefix() + TextFormat.GREEN + "Item successfully removed from the market!");

            this.storage.delete(ev.getItemId());
        } else {
            source.sendMessage(Spinner.marketPrefix() + TextFormat.RED + "An error occurred while removing the item from the market!");
        }
    }
}