// # License & Terms
//
// This file is part of **Cascara**.
//
// **Cascara** is free software: you can redistribute it and/or modify
// it under the terms of the GNU General Public License as published by
// the Free Software Foundation, either version 3 of the License, or
// (at your option) any later version.
//
// This program is distributed in the hope that it will be useful,
// but WITHOUT ANY WARRANTY; without even the implied warranty of
// MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
// GNU General Public License for more details.
//
// You should have received a copy of the GNU General Public License
// along with this program. If not, see <https://www.gnu.org/licenses/>.
//
// ---
//
// ## Special Runtime Exception
//
// As a special exception, the copyright holders of this library give you
// permission to link this library with independent modules to produce an
// executable, regardless of the license terms of these independent modules,
// and to copy and distribute the resulting executable under terms of your
// choice, provided that you also meet, for each linked independent module,
// the terms and conditions of the license of that module.
//
// An independent module is a module which is not derived from or based on
// this library. If you modify this library, you may extend this exception
// to your version of the library, but you are not obligated to do so. If
// you do not wish to do so, delete this exception statement from your
// version.


package io.github.qishr.cascara.macos.menus;

import de.jangassen.MenuToolkit;
import io.github.qishr.cascara.common.property.Properties;
import io.github.qishr.cascara.common.service.SPL;
import io.github.qishr.cascara.common.util.OperatingSystem;
import io.github.qishr.cascara.ui.menu.CascaraMenus;
import io.github.qishr.cascara.ui.menu.ObservableMenuFactory;
import io.github.qishr.cascara.ui.menu.ObservableMenuItem;
import javafx.application.Platform;
import javafx.scene.control.Menu;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyCodeCombination;
import javafx.scene.input.KeyCombination;
import javafx.stage.Stage;

public class CascaraMacosMenus implements CascaraMenus {
    private MenuToolkit tk;
    private Properties properties;
    private ObservableMenuItem menuRoot;
    private ObservableMenuItem appMenu;
    private Runnable onAbout;
    private Runnable onSettings;
    private Runnable onQuit = () -> Platform.exit();

    public CascaraMacosMenus() {
        tk = MenuToolkit.toolkit();
    }

    @Override
    public Properties getServiceProperties() {
        if (properties == null) {
            properties = new Properties();
            properties.set(SPL.ProviderProperty.OPERATING_SYSTEM, OperatingSystem.MACOS);
        }
        return properties;
    }

    @Override
    public ObservableMenuItem getRoot() {
        return menuRoot;
    }

    // @Override
    // public CascaraMacosMenus setAppName(String name) {

    // }

    @Override
    public void setOnAbout(Runnable handler) {this.onAbout = handler;}

    @Override
    public void setOnSettings(Runnable handler) {this.onSettings = handler;}

    @Override
    public void setOnQuit(Runnable handler) {this.onQuit = handler;}

    @Override
    public void initialize(Stage stage) {
        if (menuRoot != null) {
            return;
        }

        menuRoot = ObservableMenuFactory.createRoot();

        ObservableMenuItem appMenu = addAppMenu();

        tk.setMenuBar(stage, menuRoot.getMenuBar());
        tk.setApplicationMenu((Menu)appMenu.getMenuItem());
    }

    private void onAbout() {if (onAbout != null) {onAbout.run();}}
    private void onSettings() {if (onSettings != null) {onSettings.run();}}
    private void onQuit() {if (onQuit != null) {onQuit.run();}}

    /// Builds the application menu for the macOS menu bar.
    private ObservableMenuItem addAppMenu() {
        appMenu = menuRoot.addMenu("app", "app");

        appMenu.addMenuItem("about", "About...")
            .setOnChoose(() -> onAbout());

        appMenu.addSeparator();

        appMenu.addMenuItem("settings", "Settings...")
            .setAccelerator(new KeyCodeCombination(KeyCode.COMMA, KeyCombination.META_DOWN))
            .setOnChoose(() -> onSettings());

        appMenu.addSeparator();

        appMenu.addMenuItem(
            "hide-app", "Hide App",
            tk.createHideMenuItem("app")
        );

        appMenu.addMenuItem(
            "hide-others", "Hide Others",
            tk.createHideOthersMenuItem()
        );

        appMenu.addMenuItem(
            "show-all", "Show All",
            tk.createUnhideAllMenuItem()
        );

        appMenu.addSeparator();

        tk.createQuitMenuItem("app");

        appMenu.addMenuItem(
            "quit", "Quit",
            tk.createQuitMenuItem("app")
        ).setOnChoose(() -> onQuit());

        return appMenu;
    }

    @Override
    public ObservableMenuItem addWindowMenu() {
        // ObservableMenuItem windowMenu = ObservableMenuFactory.createMenu("window", "Window");
        ObservableMenuItem windowMenu = menuRoot.addMenu("window", "Window");

        ObservableMenuItem minimize = ObservableMenuFactory.createMenuItem(
            "minimize", "Minimize",
            tk.createMinimizeMenuItem()
        );

        ObservableMenuItem zoom = ObservableMenuFactory.createMenuItem(
            "zoom", "Zoom",
            tk.createZoomMenuItem()
        );

        ObservableMenuItem bringAllToFront = ObservableMenuFactory.createMenuItem(
            "bring-all-to-front", "Bring All To Fron",
            tk.createBringAllToFrontItem()
        );

        windowMenu.getChildren().addAll(
            minimize, zoom, ObservableMenuItem.SEPARATOR, bringAllToFront
        );

        return windowMenu;
    }
}
