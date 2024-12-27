package org.example.poskok.ast.expressions;

import org.example.poskok.ast.*;

import java.util.Objects;

public class BoolLiteralExpression extends Expr {

    private final boolean value;

    public BoolLiteralExpression(Location location, boolean value) {
        super(location, Operation.VALUE);
        this.value = value;
    }

    @Override
    public void inferType() {
        setResultType(new BoolType());
    }

    @Override
    public void prettyPrint(ASTPrettyPrinter pp) {
        pp.node("bool", () -> pp.terminal(Objects.toString(value)));
    }
}
