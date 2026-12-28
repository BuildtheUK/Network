package net.bteuk.network.utils;

import lombok.extern.java.Log;
import net.bteuk.network.gui.GuiProvider;
import net.bteuk.network.gui.NavigatorGui;

@Log
public record Navigator(GuiProvider provider) {

    public void openNavigator(NetworkUser u) {
        // Check if the mainGui is not null.
        // If not then open it after refreshing its contents.
        // If no gui exists open the navigator.
        if (u.mainGui != null) {
            u.mainGui.open(u.player);
        } else {
            NavigatorGui navigatorGui = new NavigatorGui(provider, u.player);
            navigatorGui.open(u.player);
        }
    }
}
