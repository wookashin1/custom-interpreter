package org.example.poskok.ast.expressions;

import lombok.Getter;
import org.example.poskok.ast.ASTPrettyPrinter;
import org.example.poskok.ast.Expr;
import org.example.poskok.ast.Location;
import org.example.poskok.ast.Operation;

@Getter
public class ArrayAccessExpression extends Expr {

    private final VariableExpression array;
    private final Expr index;

    public ArrayAccessExpression(Location location, VariableExpression array, Expr index) {
        super(location, Operation.VALUE);
        this.array = array;
        this.index = index;
    }

    //TODO
    @Override
    public void prettyPrint(ASTPrettyPrinter pp) {
        pp.node("array_access (" + array.getName() + ")", () -> {
            index.prettyPrint(pp);
        });    }
}
