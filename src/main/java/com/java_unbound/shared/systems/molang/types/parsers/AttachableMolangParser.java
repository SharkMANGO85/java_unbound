package com.java_unbound.shared.systems.molang.types.parsers;

import com.java_unbound.shared.definitions.attachables.AttachableDefinition;

public class AttachableMolangParser {
    public static String Evaluate(AttachableDefinition Definition, String Condition) {
        if (Condition != null) {
            return "0";
        }

        return "1";
    }
}
