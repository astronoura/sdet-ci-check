package mobile.screens;

/** The bottom bar, and the side menu behind "Menu". */
public class TabBar extends BaseScreen {

    public void open(String tab) {
        tap(id(tab));
    }

    public void openFromMenu(String name) {
        tap(id("Menu"));
        tap(id("side-menu-item-" + name));
    }
}
