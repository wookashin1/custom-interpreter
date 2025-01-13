package org.example.poskok.ast.statements;


import org.example.poskok.ast.*;

import java.util.List;


public class IfStatement extends Statement {

    private Expr condition;
    private StatementList thenStatements;
    private StatementList elseStatements;

    public IfStatement(Location location, Expr condition, StatementList thenStatements, StatementList elseStatements) {
        super(location);
        this.condition = condition;
        this.thenStatements = thenStatements;
        this.elseStatements = elseStatements;
    }

    @Override
    public void prettyPrint(ASTPrettyPrinter pp) {
        pp.node("if", () -> {
            condition.prettyPrint(pp);
            pp.node("then", () -> thenStatements.prettyPrint(pp));
            if (elseStatements != null && !elseStatements.getStatements().isEmpty()) {
                pp.node("else", () -> elseStatements.prettyPrint(pp));
            }
        });
    }

    public Expr getCondition() {
        return condition;
    }

    public void setCondition(Expr condition) {
        this.condition = condition;
    }

    public StatementList getThenStatements() {
        return thenStatements;
    }

    public void setThenStatements(StatementList thenStatements) {
        this.thenStatements = thenStatements;
    }

    public StatementList getElseStatements() {
        return elseStatements;
    }

    public void setElseStatements(StatementList elseStatements) {
        this.elseStatements = elseStatements;
    }
}
