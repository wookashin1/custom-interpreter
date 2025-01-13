package org.example.poskok.ast.statements;


import org.example.poskok.ast.*;

import java.util.List;

public class WhileStatement extends Statement {

    private Expr condition;
    private StatementList body;

    public WhileStatement(Location location, Expr condition, StatementList body) {
        super(location);
        this.condition = condition;
        this.body = body;
    }

    @Override
    public void prettyPrint(ASTPrettyPrinter pp) {
        pp.node("while", () -> {
            condition.prettyPrint(pp);
            body.prettyPrint(pp);
        });
    }


    public Expr getCondition() {
        return condition;
    }

    public void setCondition(Expr condition) {
        this.condition = condition;
    }

    public StatementList getBody() {
        return body;
    }

    public void setBody(StatementList body) {
        this.body = body;
    }
}
