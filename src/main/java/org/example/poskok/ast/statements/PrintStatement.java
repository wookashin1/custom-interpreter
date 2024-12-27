package org.example.poskok.ast.statements;


import org.example.poskok.ast.ASTPrettyPrinter;
import org.example.poskok.ast.Expr;
import org.example.poskok.ast.Location;
import org.example.poskok.ast.Statement;

import java.util.List;


public class PrintStatement extends Statement {
    private List<Expr> args;

    public PrintStatement(Location location, List<Expr> args) {
        super(location);
        this.args = args;
    }

    @Override
    public void prettyPrint(ASTPrettyPrinter pp) {
        pp.node("print",
                () -> {
                    args.forEach(x -> x.prettyPrint(pp));
                });
    }

    public List<Expr> getArgs() {
        return args;
    }

    public void setArgs(List<Expr> args) {
        this.args = args;
    }
}
