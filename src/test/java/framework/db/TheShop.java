package framework.db;

import framework.config.Config;
import minishop.MiniShop;

/** One MiniShop per test run, started by the first test that needs it. */
final class TheShop {
    private static MiniShop shop;

    private TheShop() {
    }

    static synchronized MiniShop get() {
        if (shop == null) {
            try {
                shop = MiniShop.start(Config.get("db.url"), 0);
            } catch (Exception e) {
                throw new IllegalStateException("MiniShop didn't start", e);
            }
            Runtime.getRuntime().addShutdownHook(new Thread(shop::close));
        }
        return shop;
    }

    static Db admin() {
        get();
        return new Db(Config.get("db.url"), Config.get("db.user"), System.getenv().getOrDefault("DB_PASSWORD", ""));
    }

    static Db checker() {
        get();
        return new Db(Config.get("db.checkUrl"), Config.get("db.checkUser"), "");
    }
}
