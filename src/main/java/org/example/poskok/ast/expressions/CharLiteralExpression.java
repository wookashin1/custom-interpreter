package org.example.poskok.ast.expressions;

import org.example.poskok.ast.*;

import java.util.Objects;

public class CharLiteralExpression extends Expr {
    private final char value;

    public CharLiteralExpression(Location location, char value) {
        super(location, Operation.VALUE);
        this.value = value;
    }

    @Override
    public void inferType() {
        setResultType(new CharType());
    }

    @Override
    public void prettyPrint(ASTPrettyPrinter pp) {
        pp.node("char", () -> pp.terminal(Objects.toString(value)));
    }
}
