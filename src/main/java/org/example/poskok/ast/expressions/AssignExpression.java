package org.example.poskok.ast.expressions;

import org.example.poskok.ast.ASTPrettyPrinter;
import org.example.poskok.ast.Expr;
import org.example.poskok.ast.Location;
import org.example.poskok.ast.Operation;

public class AssignExpression extends Expr {

    private final VariableExpression variable;
    private  Expr value;

    public AssignExpression(Location location, VariableExpression variable, Expr value) {
        super(location, Operation.ASSIGN);
        this.variable = variable;
        this.value = value;
    }

    @Override
    public void inferType() {
        variable.inferType();
        value.inferType();

        if (!variable.getResultType().equals(value.getResultType())) {
            throw new RuntimeException("Type mismatch in assignment:" +
                    " variable '%s' is of type '%s', but assigned value is of type '%s'.");
        }

        setResultType(variable.getResultType());
    }

    @Override
    public void prettyPrint(ASTPrettyPrinter pp) {
        pp.node("assign", () -> {
            variable.prettyPrint(pp);
            value.prettyPrint(pp);
        });    }


    public VariableExpression getVariable() {
        return variable;
    }

    public Expr getValue() {
        return value;
    }

    public void setValue(Expr value) {
        this.value = value;
    }
}
