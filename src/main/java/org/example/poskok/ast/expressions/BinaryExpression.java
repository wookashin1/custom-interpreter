package org.example.poskok.ast.expressions;

import lombok.Getter;
import org.example.poskok.ast.ASTPrettyPrinter;
import org.example.poskok.ast.Expr;
import org.example.poskok.ast.Location;
import org.example.poskok.ast.Operation;

@Getter
public class BinaryExpression extends Expr {

    private final Expr left;
    private final Expr right;

    public BinaryExpression(Location location, Operation operation, Expr left, Expr right) {
        super(location, operation);
        this.left = left;
        this.right = right;
    }

    @Override
    public void prettyPrint(ASTPrettyPrinter pp) {
        pp.node("binary_expr (" + this.getOperation() + ")", () -> {
            left.prettyPrint(pp);
            right.prettyPrint(pp);
        });
    }
}
