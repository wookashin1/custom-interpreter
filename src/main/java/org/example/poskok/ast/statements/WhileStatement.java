package org.example.poskok.ast.statements;


import org.example.poskok.ast.ASTPrettyPrinter;
import org.example.poskok.ast.Expr;
import org.example.poskok.ast.Location;
import org.example.poskok.ast.Statement;

import java.util.List;

public class WhileStatement extends Statement {

    private Expr condition;
    private List<Statement> body;

    public WhileStatement(Location location, Expr condition, List<Statement> body) {
        super(location);
        this.condition = condition;
        this.body = body;
    }

    @Override
    public void prettyPrint(ASTPrettyPrinter pp) {
        pp.node("while", () -> {
            condition.prettyPrint(pp);
            body.forEach(stmt -> stmt.prettyPrint(pp));
        });
    }


    public Expr getCondition() {
        return condition;
    }

    public void setCondition(Expr condition) {
        this.condition = condition;
    }

    public List<Statement> getBody() {
        return body;
    }

    public void setBody(List<Statement> body) {
        this.body = body;
    }
}
