package framework.ui;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Random;

public final class TestRandom {
    private static final Logger LOG = LoggerFactory.getLogger(TestRandom.class);
    static final long SEED;

    static {
        Long given = Long.getLong("seed");
        SEED = given != null ? given : System.nanoTime();
        LOG.info("Seed {}: rerun with -Dseed={}", SEED, SEED);
    }

    private TestRandom() {
    }

    public static Random forTest(String name) {
        return new Random(SEED ^ name.hashCode());
    }
}
