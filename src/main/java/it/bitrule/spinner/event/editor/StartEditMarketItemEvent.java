package it.bitrule.spinner.event.editor;

import cn.nukkit.Player;
import cn.nukkit.event.Event;
import cn.nukkit.event.HandlerList;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NonNull;

import java.util.UUID;

@EqualsAndHashCode(callSuper = true) @Data
public final class StartEditMarketItemEvent extends Event {

    @Getter private static final HandlerList handlers = new HandlerList();

    /**
     * The player that started editing the market item
     */
    private final @NonNull Player source;
    /**
     * The unique id of the market item that is being edited
     */
    private final @NonNull UUID itemId;
}