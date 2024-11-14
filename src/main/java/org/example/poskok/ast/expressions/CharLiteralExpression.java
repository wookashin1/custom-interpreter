package org.example.poskok.ast.expressions;

import lombok.Getter;
import org.example.poskok.ast.ASTPrettyPrinter;
import org.example.poskok.ast.Expr;
import org.example.poskok.ast.Location;
import org.example.poskok.ast.Operation;

import java.util.Objects;

@Getter
public class CharLiteralExpression extends Expr {
    private final char value;

    public CharLiteralExpression(Location location, char value) {
        super(location, Operation.VALUE);
        this.value = value;
    }

    @Override
    public void prettyPrint(ASTPrettyPrinter pp) {
        pp.node("char", () -> pp.terminal(Objects.toString(value)));
    }
}
