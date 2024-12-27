package org.example.poskok.ast.expressions;

import org.example.poskok.ast.*;

import java.util.Objects;

public class IntLiteralExpression extends Expr {

    private final int value;

    public IntLiteralExpression(Location location, int value) {
        super(location, Operation.VALUE);
        this.value = value;
    }

    @Override
    public void inferType() {
        setResultType(new NumberType());
    }

    @Override
    public void prettyPrint(ASTPrettyPrinter pp) {
        pp.node("int", () -> pp.terminal(Objects.toString(value)));
    }
}
