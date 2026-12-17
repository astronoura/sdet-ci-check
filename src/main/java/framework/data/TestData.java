package framework.data;

import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.ObjectMapper;
import framework.FrameworkException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

public final class TestData {
    private static final Logger LOG = LoggerFactory.getLogger(TestData.class);
    private static final ObjectMapper MAPPER = new ObjectMapper();
    private static final AtomicInteger COUNTER = new AtomicInteger();

    private TestData() {
    }

    public static <T> List<T> listOf(String resource, Class<T> type) {
        JavaType listType = MAPPER.getTypeFactory().constructCollectionType(List.class, type);
        try (InputStream in = open(resource)) {
            List<T> items = MAPPER.readValue(in, listType);
            LOG.info("Loaded {} {} from {}", items.size(), type.getSimpleName(), resource);
            return items;
        } catch (IOException e) {
            throw new FrameworkException("Could not read " + resource + " as a list of " + type.getSimpleName(), e);
        }
    }

    public static <T> T read(String resource, Class<T> type) {
        try (InputStream in = open(resource)) {
            return MAPPER.readValue(in, type);
        } catch (IOException e) {
            throw new FrameworkException("Could not read " + resource + " as " + type.getSimpleName(), e);
        }
    }

    private static InputStream open(String resource) {
        InputStream in = TestData.class.getClassLoader().getResourceAsStream(resource);
        if (in == null) throw new FrameworkException("Test data file not found on the classpath: " + resource);
        return in;
    }

    public static String uniqueEmail(String prefix) {
        return prefix + "+" + System.currentTimeMillis() + "-" + COUNTER.incrementAndGet() + "@example.com";
    }
}
