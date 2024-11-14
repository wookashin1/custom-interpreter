package org.example.poskok.ast.expressions;

import lombok.Getter;
import org.example.poskok.ast.ASTPrettyPrinter;
import org.example.poskok.ast.Expr;
import org.example.poskok.ast.Location;
import org.example.poskok.ast.Operation;

import java.util.Objects;

@Getter
public class StringLiteralExpression extends Expr {

    private final String value;

    public StringLiteralExpression(Location location, String value) {
        super(location, Operation.VALUE);
        this.value = value;
    }

    @Override
    public void prettyPrint(ASTPrettyPrinter pp) {
        pp.node("string", () -> pp.terminal(Objects.toString(value)));
    }
}
