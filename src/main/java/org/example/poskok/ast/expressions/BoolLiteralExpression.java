package org.example.poskok.ast.expressions;

import lombok.Getter;
import org.example.poskok.ast.ASTPrettyPrinter;
import org.example.poskok.ast.Expr;
import org.example.poskok.ast.Location;
import org.example.poskok.ast.Operation;

import java.util.Objects;

@Getter
public class BoolLiteralExpression extends Expr {

    private final boolean value;

    public BoolLiteralExpression(Location location, boolean value) {
        super(location, Operation.VALUE);
        this.value = value;
    }

    @Override
    public void prettyPrint(ASTPrettyPrinter pp) {
        pp.node("bool", () -> pp.terminal(Objects.toString(value)));
    }
}
