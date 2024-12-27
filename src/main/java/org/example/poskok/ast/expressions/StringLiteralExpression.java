package org.example.poskok.ast.expressions;

import org.example.poskok.ast.*;

import java.util.Objects;

public class StringLiteralExpression extends Expr {

    private final String value;

    public StringLiteralExpression(Location location, String value) {
        super(location, Operation.VALUE);
        this.value = value;
    }

    @Override
    public void inferType() {
        setResultType(new StringType());
    }

    @Override
    public void prettyPrint(ASTPrettyPrinter pp) {
        pp.node("string", () -> pp.terminal(Objects.toString(value)));
    }
}
