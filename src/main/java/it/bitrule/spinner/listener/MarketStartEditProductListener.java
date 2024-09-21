package it.bitrule.spinner.listener;

import cn.nukkit.Player;
import cn.nukkit.event.EventHandler;
import cn.nukkit.event.Listener;
import cn.nukkit.utils.TextFormat;
import it.bitrule.spinner.MarketStorage;
import it.bitrule.spinner.event.MarketStartEditProductEvent;
import it.bitrule.spinner.product.ProductInfo;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public final class MarketStartEditProductListener implements Listener {

    /**
     * This is the storage of the market
     */
    private final @NonNull MarketStorage storage;

    @EventHandler
    public void onMarketStartEditProductEvent(@NonNull MarketStartEditProductEvent ev) {
        Player source = ev.getSource();
        if (!source.isOnline()) return;

        this.storage.getProducts().stream()
                .filter(product -> product.getUniqueId().equals(ev.getItemId()))
                .findFirst()
                .map(product -> product.getProductInfo().getOptionsEditorMenu())
                .ifPresentOrElse(
                        productEditorMenu -> productEditorMenu.open(source, 1),
                        () -> source.sendMessage(TextFormat.DARK_RED + "This product does not have an options editor menu")
                );
    }
}