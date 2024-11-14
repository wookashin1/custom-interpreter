package org.example.poskok.ast.expressions;

import lombok.Getter;
import org.example.poskok.ast.ASTPrettyPrinter;
import org.example.poskok.ast.Expr;
import org.example.poskok.ast.Location;
import org.example.poskok.ast.Operation;

import java.util.List;
import java.util.Objects;

@Getter
public class ArrayLiteralExpression extends Expr {

    private final List<Integer> values;

    public ArrayLiteralExpression(Location location, List<Integer> values) {
        super(location, Operation.VALUE);
        this.values = values;
    }

    @Override
    public void prettyPrint(ASTPrettyPrinter pp) {
        pp.node("array", () -> values.forEach(x -> pp.terminal(Objects.toString(x))));
    }

}
