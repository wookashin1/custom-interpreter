package org.example.poskok.ast.expressions;

import org.example.poskok.ast.*;


public class VariableExpression extends Expr {

    private String name;
    private Type variableType;

    public VariableExpression(Location location, String varName, Type varType) {
        super(location, Operation.VALUE);
        this.name = varName;
        this.variableType = varType;
    }

    public String getName() {
        return name;
    }

    public Type getVariableType() {
        return variableType;
    }

    @Override
    public void inferType() {
        if (getResultType() == null) {
            throw new RuntimeException("Type information missing for variable '%s'.");
        }
    }

    @Override
    public void prettyPrint(ASTPrettyPrinter pp) {
        pp.node("var", () -> pp.terminal(name));
    }
}
