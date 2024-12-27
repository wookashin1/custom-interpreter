package org.example.poskok.ast.statements;


import org.example.poskok.ast.ASTPrettyPrinter;
import org.example.poskok.ast.Expr;
import org.example.poskok.ast.Location;
import org.example.poskok.ast.Statement;

import java.util.List;


public class IfStatement extends Statement {

    private Expr condition;
    private List<Statement> thenStatements;
    private List<Statement> elseStatements;

    public IfStatement(Location location, Expr condition, List<Statement> thenStatements, List<Statement> elseStatements) {
        super(location);
        this.condition = condition;
        this.thenStatements = thenStatements;
        this.elseStatements = elseStatements;
    }

    @Override
    public void prettyPrint(ASTPrettyPrinter pp) {
        pp.node("if", () -> {
            condition.prettyPrint(pp);
            pp.node("then", () -> thenStatements.forEach(stmt -> stmt.prettyPrint(pp)));
            if (elseStatements != null && !elseStatements.isEmpty()) {
                pp.node("else", () -> elseStatements.forEach(stmt -> stmt.prettyPrint(pp)));
            }
        });
    }

    public Expr getCondition() {
        return condition;
    }

    public void setCondition(Expr condition) {
        this.condition = condition;
    }

    public List<Statement> getThenStatements() {
        return thenStatements;
    }

    public void setThenStatements(List<Statement> thenStatements) {
        this.thenStatements = thenStatements;
    }

    public List<Statement> getElseStatements() {
        return elseStatements;
    }

    public void setElseStatements(List<Statement> elseStatements) {
        this.elseStatements = elseStatements;
    }
}
