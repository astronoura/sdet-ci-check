package framework.data;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;
import java.util.stream.Collectors;

public final class Users {
    private Users() {
    }

    public static List<User> activeWithRole(List<User> users, Role role) {
        return users.stream().filter(User::active).filter(u -> u.role() == role).toList();
    }

    public static Map<String, List<String>> emailsByCountry(List<User> users) {
        return users.stream().collect(Collectors.groupingBy(User::country, TreeMap::new,
                Collectors.mapping(User::email, Collectors.toList())));
    }

    public static Optional<User> firstActive(List<User> users, Role role) {
        return users.stream().filter(User::active).filter(u -> u.role() == role).findFirst();
    }
}
