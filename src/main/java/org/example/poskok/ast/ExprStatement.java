package org.example.poskok.ast;


import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@EqualsAndHashCode(callSuper=true)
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


}
