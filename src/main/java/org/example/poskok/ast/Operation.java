package org.example.poskok.ast;

public enum Operation {

    ASSIGN("="),

    AND("&"),
    OR("|"),
    NOT("~"),

    GREATER_THAN(">"),
    LESS_THAN("<"),
    GREATER_EQ(">="),
    LESS_EQ("<="),
    IS_EQUAL("=="),
    NOT_EQUAL_TO("~="),

    ADD("+"),
    SUB("-"),

    VALUE(null);

    public final String symbol;

    Operation(String symbol) {
        this.symbol = symbol;
    }
}
