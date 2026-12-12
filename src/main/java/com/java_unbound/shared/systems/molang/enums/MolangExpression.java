package com.java_unbound.shared.systems.molang.enums;

import java.util.regex.Pattern;

public final class MolangExpression {
    public static final Pattern NUMBER = Pattern.compile("[+-]?(\\d+(\\.\\d*)?|\\.\\d+)([eE][+-]?\\d+)?");
    public static final Pattern ASSIGNMENT = Pattern.compile("(?i)(?:v|variable|t|temp)\\.[A-Za-z0-9_]+\\s*=(?!=).*", Pattern.DOTALL);
    public static final Pattern WRITABLE = Pattern.compile("(?i)(?:v|variable|t|temp)\\.[a-z0-9_.]+");
    public static final Pattern VALUE = Pattern.compile("(?i)(?:q|query|v|variable|t|temp|c|context)\\.[A-Za-z0-9_.]+(?:\\(.*\\))?", Pattern.DOTALL);
    public static final Pattern REFERENCE = Pattern.compile("(?i)(?:geometry|texture|material|array)\\.[A-Za-z0-9_]+.*", Pattern.DOTALL);
    public static final Pattern STRING = Pattern.compile("\"(?:\\\\.|[^\"\\\\])*\"|'(?:\\\\.|[^'\\\\])*'");
    public static final Pattern ARROW = Pattern.compile(".*->.*", Pattern.DOTALL);
    public static final Pattern CONDITIONAL = Pattern.compile(".*\\?.*:.*", Pattern.DOTALL);
    public static final Pattern MATH = Pattern.compile(".*(?:\\+|-|\\*|/|%|\\^|==|!=|<=|>=|<|>|&&|\\|\\|).*", Pattern.DOTALL);

    public enum Type {NUMBER, STRING, VALUE, ASSIGNMENT, MATH, ARROW, CONDITIONAL, REFERENCE, UNKNOWN}

    private final Type ExpressionType;
    private final String Expression;

    public MolangExpression(Type Type, String Expression) {
        this.ExpressionType = Type;
        this.Expression = Expression;
    }

    public Type GetType() {
        return ExpressionType;
    }

    public String GetExpression() {
        return Expression;
    }

    public boolean Is(Type Type) {
        return ExpressionType == Type;
    }

    @Override
    public String toString() {
        return ExpressionType + ": " + Expression;
    }
}