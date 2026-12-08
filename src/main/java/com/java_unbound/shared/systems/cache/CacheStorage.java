
package com.java_unbound.shared.systems.cache;

import com.google.gson.Gson;
import com.java_unbound.JavaUnbound;

import java.lang.reflect.Type;
import java.util.HashMap;

public class CacheStorage {
    private static final Gson Gson = new Gson();
    private static final HashMap<String, Type> CacheTypes = new HashMap<>();
    private static final HashMap<String, Object> CacheInstances = new HashMap<>();

    public static void RegisterCache(String Name, Type CacheType) {
        Type ExistingType = CacheTypes.putIfAbsent(Name, CacheType);

        if (ExistingType != null && !ExistingType.equals(CacheType)) {
            JavaUnbound.LOGGER.error("Cache registered with a different type: {}", Name);
        }
    }

    public static <T> T ReloadCache(String Name) {
        CacheInstances.remove(Name);

        return GetCache(Name);
    }

    public static void SaveCache(String Name, Object Value) {
        if (!CacheTypes.containsKey(Name)) {
            JavaUnbound.LOGGER.error("Cache does not exist: {}", Name);
            return;
        }

        CacheInstances.put(Name, Value);
        CacheSaver.SetCache(Name, Gson.toJsonTree(Value).getAsJsonObject());
    }

    @SuppressWarnings("unchecked")
    public static <T> T GetCache(String Name) {
        if (CacheInstances.containsKey(Name)) {
            return (T) CacheInstances.get(Name);
        }

        Type CacheType = CacheTypes.get(Name);

        if (CacheType == null) {
            JavaUnbound.LOGGER.error("Cache does not exist: {}", Name);
            return null;
        }

        Object Loaded = Gson.fromJson(CacheSaver.GetCache(Name), CacheType);

        if (Loaded != null) {
            CacheInstances.put(Name, Loaded);
        }

        return (T) Loaded;
    }

    public static void ClearCache() {
        CacheTypes.clear();
        CacheInstances.clear();
    }

    public static void ClearCache(String Name) {
        CacheTypes.remove(Name);
        CacheInstances.remove(Name);
        CacheSaver.RemoveCache(Name);
    }
}
