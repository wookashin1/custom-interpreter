package org.example.poskok.ast.statements;

import org.example.poskok.ast.ASTPrettyPrinter;
import org.example.poskok.ast.Expr;
import org.example.poskok.ast.Location;
import org.example.poskok.ast.Statement;

import java.util.List;

public class FunctionStatement extends Statement {

    private String name;
    private List<String> parameters;
    private List<Statement> body;
    private Expr returnValue;

    public FunctionStatement(Location location, String name, List<String> parameters, List<Statement> body, Expr returnValue) {
        super(location);
        this.name = name;
        this.parameters = parameters;
        this.body = body;
        this.returnValue = returnValue;
    }

    @Override
    public void prettyPrint(ASTPrettyPrinter pp) {
        pp.node("function %s".formatted(name), () -> {
            pp.node("parameters", () -> parameters.forEach(param -> pp.terminal(param)));
            pp.node("body", () -> body.forEach(stmt -> stmt.prettyPrint(pp)));
            if (returnValue != null) {
                pp.node("return", () -> returnValue.prettyPrint(pp));
            }
        });
    }
}
