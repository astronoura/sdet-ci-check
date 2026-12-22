package mobile.screens;

/** The bottom bar, and the side menu behind "Menu". */
public class TabBar extends BaseScreen {

    public LoginScreen login() {
        tap(id("Login"));
        return new LoginScreen();
    }

    public FormsScreen forms() {
        tap(id("Forms"));
        return new FormsScreen();
    }

    public SwipeScreen swipe() {
        tap(id("Swipe"));
        return new SwipeScreen();
    }

    public DragScreen drag() {
        tap(id("Drag"));
        return new DragScreen();
    }

    public WebViewScreen webView() {
        tap(id("Webview"));
        return new WebViewScreen();
    }

    public PermissionsScreen permissions() {
        fromMenu("permissions");
        return new PermissionsScreen();
    }

    public DataScreen data() {
        fromMenu("data-management");
        return new DataScreen();
    }

    private void fromMenu(String name) {
        tap(id("Menu"));
        tap(id("side-menu-item-" + name));
    }
}
