package com.java_unbound.shared.systems.molang;

import com.java_unbound.attachables.resolver.AttachableResolver;
import com.java_unbound.shared.definitions.attachables.AttachableDefinition;
import com.java_unbound.shared.systems.molang.enums.MolangExpression;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

import static com.java_unbound.shared.systems.molang.enums.MolangExpression.*;

/*

String Type // Attachable, Entity, ...
String Expression // v.d.a = 0;
String Identifier // used to get the definition later


 */

public final class MolangParser {
    public record MolangRecord(String Type, String Identifier, String Expression) {
        public AttachableDefinition GetAttachableDefinition(String Identifier) {
            return AttachableResolver.LoadedAttachables.get(Identifier);
        }
    }

    public record MolangBulkRecord(String Type, String Identifier, List<String> Expressions) {
        public AttachableDefinition GetAttachableDefinition(String Identifier) {
            return AttachableResolver.LoadedAttachables.get(Identifier);
        }
    }

    public record ResolvedExpression(List<String> Variables) {}

    public static void EvaluateExpression(MolangRecord Record) {

    }

    public static void EvaluateBulkExpression(MolangBulkRecord Record) {
        List<String> TemporaryValues = new ArrayList<>();
    }

    public static MolangExpression ClassifyExpression(String Expression) {
        if (Expression == null || Expression.isBlank()) {
            return new MolangExpression(MolangExpression.Type.UNKNOWN, "");
        }

        Expression = Expression.trim();

        if (NUMBER.matcher(Expression).matches()) {
            return new MolangExpression(MolangExpression.Type.NUMBER, Expression);
        }

        if (STRING.matcher(Expression).matches()) {
            return new MolangExpression(MolangExpression.Type.STRING, Expression);
        }

        if (ASSIGNMENT.matcher(Expression).matches()) {
            return new MolangExpression(MolangExpression.Type.ASSIGNMENT, Expression);
        }

        if (REFERENCE.matcher(Expression).matches()) {
            return new MolangExpression(MolangExpression.Type.REFERENCE, Expression);
        }

        if (ARROW.matcher(Expression).matches()) {
            return new MolangExpression(MolangExpression.Type.ARROW, Expression);
        }

        if (CONDITIONAL.matcher(Expression).matches()) {
            return new MolangExpression(MolangExpression.Type.CONDITIONAL, Expression);
        }

        if (VALUE.matcher(Expression).matches()) {
            return new MolangExpression(MolangExpression.Type.VALUE, Expression);
        }

        if (WRITABLE.matcher(Expression).matches()) {
            return new MolangExpression(MolangExpression.Type.VALUE, Expression);
        }

        if (MATH.matcher(Expression).matches()) {
            return new MolangExpression(MolangExpression.Type.MATH, Expression);
        }

        return new MolangExpression(MolangExpression.Type.UNKNOWN, Expression);
    }
}