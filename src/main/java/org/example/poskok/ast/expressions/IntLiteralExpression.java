package org.example.poskok.ast.expressions;

import lombok.Getter;
import org.example.poskok.ast.ASTPrettyPrinter;
import org.example.poskok.ast.Expr;
import org.example.poskok.ast.Location;
import org.example.poskok.ast.Operation;

import java.util.Objects;

@Getter
public class IntLiteralExpression extends Expr {

    private final int value;

    public IntLiteralExpression(Location location, int value) {
        super(location, Operation.VALUE);
        this.value = value;
    }

    @Override
    public void prettyPrint(ASTPrettyPrinter pp) {
        pp.node("int", () -> pp.terminal(Objects.toString(value)));
    }
}
