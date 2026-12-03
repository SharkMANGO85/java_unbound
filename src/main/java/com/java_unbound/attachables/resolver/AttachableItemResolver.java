package com.java_unbound.attachables.resolver;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.java_unbound.JavaUnbound;
import com.java_unbound.shared.definitions.attachables.AttachableItemDefinition;
import com.java_unbound.shared.utilities.JsonUtilities;

import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

public class AttachableItemResolver {
    public static HashMap<String, AttachableItemDefinition> GetResolvedItems(Path AttachablePath) {
        HashMap<String, AttachableItemDefinition> Items = new HashMap<>();

        String AttachableIdentifier = JsonUtilities.GetString("minecraft:attachable.description.identifier", AttachablePath);
        String ItemType = JsonUtilities.GetType("minecraft:attachable.description.item", AttachablePath);

        if (ItemType == null || AttachableIdentifier == null) {
            JavaUnbound.LOGGER.debug("ItemType is null. Path: {}", AttachablePath);
            return Items;
        }

        if (ItemType.equals("OBJECT")) {
            JsonObject ItemObject = JsonUtilities.GetObject("minecraft:attachable.description.item", AttachablePath);

            if (ItemObject == null) {
                return Items;
            }

            for (Map.Entry<String, JsonElement> ItemEntry : ItemObject.entrySet()) {
                String ItemIdentifier = ItemEntry.getKey();
                String Condition = ItemEntry.getValue().getAsString();

                AttachableItemDefinition Definition = new AttachableItemDefinition();

                Definition.Condition = Condition;
                Definition.ItemIdentifier = ItemIdentifier;

                Items.put(ItemIdentifier, Definition);
            }
        } else if (ItemType.equals("STRING")) {
            AttachableItemDefinition Definition = new AttachableItemDefinition();

            Definition.Condition = "";
            Definition.ItemIdentifier = AttachableIdentifier;

            Items.put(AttachableIdentifier, Definition);
        }

        return Items;
    }
}
