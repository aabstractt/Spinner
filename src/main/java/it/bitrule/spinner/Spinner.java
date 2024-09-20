package it.bitrule.spinner;

import cn.nukkit.plugin.PluginBase;
import cn.nukkit.utils.TextFormat;
import it.bitrule.plorex.commands.abstraction.MainCommand;
import it.bitrule.plorex.commands.abstraction.argument.spec.ArgumentSpec;
import it.bitrule.plorex.commands.util.Predicates;
import it.bitrule.spinner.command.BlackMarketEditorArgument;
import it.bitrule.spinner.listener.MarketCreateItemListener;
import it.bitrule.spinner.listener.MarketRemoveItemListener;
import it.bitrule.spinner.listener.MarketRetrieveItemsListener;
import lombok.NonNull;
import org.jetbrains.annotations.Nullable;

public final class Spinner extends PluginBase {

    public static @Nullable Spinner instance = null;

    @Override
    public void onEnable() {
        instance = this;

        MarketStorage marketStorage = new MarketStorage();

        try {
            marketStorage.loadAll(this);
        } catch (Exception e) {
            throw new RuntimeException("An error occurred while loading the market items", e);
        }

        this.getServer().getPluginManager().registerEvents(new MarketRetrieveItemsListener(marketStorage), this);
        this.getServer().getPluginManager().registerEvents(new MarketCreateItemListener(marketStorage), this);
        this.getServer().getPluginManager().registerEvents(new MarketRemoveItemListener(marketStorage), this);

        MainCommand mainCommand = new MainCommand(
                "spinner",
                "Spinner is a plugin that allows you to create a market for your server",
                new String[0],
                ArgumentSpec.of(
                        "Use /<label> help",
                        Predicates.not(0)
                )
        );
        mainCommand.registerArgument(new BlackMarketEditorArgument());
        mainCommand.injectSuggestions();

        this.getServer().getCommandMap().register("spinner", mainCommand);
    }

    public static @NonNull String marketPrefix() {
        return TextFormat.colorize("&1&lBlack Market&8 » &r");
    }

    public static int getSlotAtRow(int row, int column) {
        return row * 9 + column;
    }
}