package org.example.poskok.ast;


import java.util.List;


public class StatementList extends Tree{

    private List<Statement> statements;

    public StatementList(Location location) {
        super(location);
    }

    public List<Statement> getStatements() {
        return statements;
    }

    public StatementList(Location location, List<Statement> statements) {
        super(location);
        this.statements = statements;
    }

    @Override
    public void prettyPrint(ASTPrettyPrinter pp) {
        pp.node("statements", () -> statements.forEach (x -> x.prettyPrint(pp)));
    }
}
