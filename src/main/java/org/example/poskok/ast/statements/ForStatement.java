package org.example.poskok.ast.statements;

import org.example.poskok.ast.ASTPrettyPrinter;
import org.example.poskok.ast.Expr;
import org.example.poskok.ast.Location;
import org.example.poskok.ast.Statement;

import java.util.List;

public class ForStatement extends Statement {

    private final Expr initialization;  // Sada je `Expr`, jer može biti `declaration` ili `assignment_expr`
    private final Expr condition;       // Uslov u petlji
    private final Expr update;          // Može biti bilo koji `expression`
    private final List<Statement> body; // Telo petlje

    public ForStatement(Location location, Expr initialization, Expr condition, Expr update, List<Statement> body) {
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
            pp.node("body", () -> body.forEach(stmt -> stmt.prettyPrint(pp)));
        });
    }
}
