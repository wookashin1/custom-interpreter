package org.example.poskok.ast.statements;

import org.example.poskok.ast.*;

import java.util.List;

public class FunctionStatement extends Statement {

    private String name;
    private ParamsList parameters;
    private List<Statement> body;
    private Expr returnValue;

    public FunctionStatement(Location location, String name, ParamsList parameters, List<Statement> body, Expr returnValue) {
        super(location);
        this.name = name;
        this.parameters = parameters;
        this.body = body;
        this.returnValue = returnValue;
    }

    @Override
    public void prettyPrint(ASTPrettyPrinter pp) {
        pp.node("function %s".formatted(name), () -> {
            pp.node("parameters", () -> parameters.prettyPrint(pp));
            pp.node("body", () -> body.forEach(stmt -> stmt.prettyPrint(pp)));
            if (returnValue != null) {
                pp.node("return", () -> returnValue.prettyPrint(pp));
            }
        });
    }
}
