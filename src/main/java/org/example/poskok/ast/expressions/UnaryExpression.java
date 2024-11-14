package org.example.poskok.ast.expressions;

import lombok.Getter;
import org.example.poskok.ast.ASTPrettyPrinter;
import org.example.poskok.ast.Expr;
import org.example.poskok.ast.Location;
import org.example.poskok.ast.Operation;


@Getter
public class UnaryExpression extends Expr {
    private final Expr expression;


    public UnaryExpression(Location location, Operation operation, Expr expression) {
        super(location, operation);
        this.expression = expression;
    }

    @Override
    public void prettyPrint(ASTPrettyPrinter pp) {
        pp.node("unary_expr (" + this.getOperation().symbol + ")", () -> {
            expression.prettyPrint(pp);
        });    }
}
