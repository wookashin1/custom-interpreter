package org.example.poskok.ast.expressions;

import com.sun.jdi.BooleanType;
import org.example.poskok.ast.*;

public class BinaryExpression extends Expr {

    private Expr left;
    private Expr right;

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

    public Expr getLeft() {
        return left;
    }

    public void setLeft(Expr left) {
        this.left = left;
    }

    public Expr getRight() {
        return right;
    }

    public void setRight(Expr right) {
        this.right = right;
    }
}
