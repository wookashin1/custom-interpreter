package org.example.poskok.ast;



public class ExprStatement extends Statement{

    private Expr expr;

    public ExprStatement(Location location, Expr expr) {
        super(location);
        this.expr = expr;
    }

    @Override
    public void prettyPrint(ASTPrettyPrinter pp) {
        pp.node("expr_statement", () -> expr.prettyPrint(pp));
    }

    public Expr getExpr() {
        return expr;
    }

    public void setExpr(Expr expr) {
        this.expr = expr;
    }
}
