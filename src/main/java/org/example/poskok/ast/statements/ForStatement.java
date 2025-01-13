package org.example.poskok.ast.statements;

import org.example.poskok.ast.*;

import java.util.List;

public class ForStatement extends Statement {

    private final Tree initialization;
    private final Expr condition;
    private final Expr update;
    private final StatementList body;

    public ForStatement(Location location, Tree initialization, Expr condition, Expr update, StatementList body) {
        super(location);
        this.initialization = initialization;
        this.condition = condition;
        this.update = update;
        this.body = body;
    }

    @Override
    public void prettyPrint(ASTPrettyPrinter pp) {
        pp.node("for_statement", () -> {
            if (initialization != null) {
                pp.node("initialization", () -> initialization.prettyPrint(pp));
            }
            if (condition != null) {
                pp.node("condition", () -> condition.prettyPrint(pp));
            }
            if (update != null) {
                pp.node("update", () -> update.prettyPrint(pp));
            }
            pp.node("body", () -> body.prettyPrint(pp));
        });
    }

    public Tree getInitialization() {
        return initialization;
    }

    public Expr getCondition() {
        return condition;
    }

    public Expr getUpdate() {
        return update;
    }

    public StatementList getBody() {
        return body;
    }
}
