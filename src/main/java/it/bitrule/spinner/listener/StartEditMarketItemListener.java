package it.bitrule.spinner.listener;

import cn.nukkit.Player;
import cn.nukkit.event.EventHandler;
import cn.nukkit.event.Listener;
import cn.nukkit.utils.TextFormat;
import it.bitrule.spinner.MarketStorage;
import it.bitrule.spinner.event.editor.StartEditMarketItemEvent;
import it.bitrule.spinner.item.MarketItem;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public final class StartEditMarketItemListener implements Listener {

    /**
     * The storage of the market items
     */
    private final @NonNull MarketStorage storage;

    @EventHandler
    public void onStartEditMarketItemEvent(@NonNull StartEditMarketItemEvent ev) {
        Player source = ev.getSource();
        if (!source.isOnline()) return;

        this.storage.getMarketItems().stream()
                .filter(item -> item.getUniqueId().equals(ev.getItemId()))
                .findFirst()
                .map(MarketItem::getOptionsEditorMenu)
                .ifPresentOrElse(
                        marketItemOptionsEditorMenu -> marketItemOptionsEditorMenu.open(source, 1),
                        () -> source.sendMessage(TextFormat.DARK_RED + "This item does not have an options editor menu")
                );
    }
}