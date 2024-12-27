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

    @Override
    public void inferType() {
        // Provera tipova levog i desnog operanda
        left.inferType();
        right.inferType();

        // Provera kompatibilnosti operanada
        if (!left.getResultType().equals(right.getResultType())) {
            throw new RuntimeException(
                    "Type mismatch in binary operation '%s': left operand is '%s', right operand is '%s'.");
        }


        if (getOperation() == Operation.ADD || getOperation() == Operation.SUB) {
            if (!(left.getResultType() instanceof NumberType)) {
                throw new RuntimeException("Type mismatch in binary operation '%s': left operand is '%s', right operand is '%s'."
                );
            }
            setResultType(left.getResultType());
        } else if (getOperation() == Operation.GREATER_THAN || getOperation() == Operation.LESS_THAN ||
                getOperation() == Operation.ASSIGN || getOperation() == Operation.NOT_EQUAL_TO) {
            setResultType(new BoolType());
        } else {
            throw new RuntimeException("Unknown binary operation: '%s'.");
        }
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
