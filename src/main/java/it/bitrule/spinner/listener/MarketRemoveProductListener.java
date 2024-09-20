package it.bitrule.spinner.listener;

import cn.nukkit.Player;
import cn.nukkit.event.EventHandler;
import cn.nukkit.event.Listener;
import cn.nukkit.utils.TextFormat;
import it.bitrule.spinner.MarketStorage;
import it.bitrule.spinner.Spinner;
import it.bitrule.spinner.event.MarketRemoveProductEvent;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public final class MarketRemoveProductListener implements Listener {

    /**
     * This is the storage of the market items
     */
    private final @NonNull MarketStorage storage;

    @EventHandler
    public void onMarketRemoveProductEvent(@NonNull MarketRemoveProductEvent ev) {
        Player source = ev.getSource();
        if (!source.isOnline()) return;

        if (this.storage.getProducts().removeIf(product -> product.getUniqueId().equals(ev.getProductId()))) {
            source.sendMessage(Spinner.marketPrefix() + TextFormat.GREEN + "Item successfully removed from the market!");

            this.storage.delete(ev.getProductId());
        } else {
            source.sendMessage(Spinner.marketPrefix() + TextFormat.RED + "An error occurred while removing the item from the market!");
        }
    }
}