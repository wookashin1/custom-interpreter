package org.example.poskok.ast.expressions;

import org.example.poskok.ast.*;


public class UnaryExpression extends Expr {
    private Expr expression;


    public UnaryExpression(Location location, Operation operation, Expr expression) {
        super(location, operation);
        this.expression = expression;
    }

    @Override
    public void prettyPrint(ASTPrettyPrinter pp) {
        pp.node("unary_expr (" + this.getOperation().symbol + ")", () -> {
            expression.prettyPrint(pp);
        });    }


    public Expr getExpression() {
        return expression;
    }

    public void setExpression(Expr expression) {
        this.expression = expression;
    }
}
