import javax.xml.parsers.DocumentBuilderFactory;
import java.nio.file.*;
import java.util.*;
import org.w3c.dom.*;

public class TestInventory {
    record Result(String name, double seconds, String status) {}

    public static void main(String[] args) throws Exception {
        Path dir = Path.of(args.length > 0 ? args[0] : "target/surefire-reports");
        List<Result> results = new ArrayList<>();
        try (DirectoryStream<Path> files = Files.newDirectoryStream(dir, "TEST-*.xml")) {
            for (Path file : files) {
                Document doc = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(file.toFile());
                NodeList cases = doc.getElementsByTagName("testcase");
                for (int i = 0; i < cases.getLength(); i++) {
                    Element c = (Element) cases.item(i);
                    String status = c.getElementsByTagName("failure").getLength() > 0 ? "failed"
                            : c.getElementsByTagName("error").getLength() > 0 ? "error"
                            : c.getElementsByTagName("skipped").getLength() > 0 ? "skipped" : "passed";
                    results.add(new Result(c.getAttribute("classname") + "." + c.getAttribute("name"),
                            Double.parseDouble(c.getAttribute("time").isEmpty() ? "0" : c.getAttribute("time")), status));
                }
            }
        }
        double total = results.stream().mapToDouble(Result::seconds).sum();
        System.out.printf("%d tests, %.2f s in tests, %.3f s each on average%n", results.size(), total, results.isEmpty() ? 0 : total / results.size());
        Map<String, Long> byStatus = new TreeMap<>();
        results.forEach(r -> byStatus.merge(r.status(), 1L, Long::sum));
        System.out.println(byStatus);
        results.stream().sorted(Comparator.comparingDouble(Result::seconds).reversed()).limit(3)
                .forEach(r -> System.out.printf("  %6.2f s  %s%n", r.seconds(), r.name()));
    }
}
