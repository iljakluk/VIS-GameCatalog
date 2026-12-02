package cz.vis.identitymap;

import java.util.HashMap;
import java.util.Map;

public class IdentityMap {

    private final Map<IdentityKey, Object> objects = new HashMap<>();

    public <T> T get(Class<T> type, int id) {

        IdentityKey key = new IdentityKey(type, id);

        Object object = objects.get(key);

        if (object == null) {
            return null;
        }

        return type.cast(object);
    }

    public <T> void put(Class<T> type, int id, T object) {

        IdentityKey key = new IdentityKey(type, id);

        objects.putIfAbsent(key, object);
    }

    public boolean contains(Class<?> type, int id) {

        IdentityKey key = new IdentityKey(type, id);

        return objects.containsKey(key);
    }
    public void remove(Class<?> type, int id) {
        objects.remove(new IdentityKey(type, id));
    }

    public void clear() {
        objects.clear();
    }
}
