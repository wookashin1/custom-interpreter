package org.example.poskok.ast.expressions;

import lombok.Getter;
import org.example.poskok.ast.ASTPrettyPrinter;
import org.example.poskok.ast.Expr;
import org.example.poskok.ast.Location;
import org.example.poskok.ast.Operation;

@Getter
public class AssignExpression extends Expr {

    private final VariableExpression variable;
    private final Expr value;

    public AssignExpression(Location location, VariableExpression variable, Expr value) {
        super(location, Operation.ASSIGN);
        this.variable = variable;
        this.value = value;
    }

    @Override
    public void prettyPrint(ASTPrettyPrinter pp) {
        pp.node("assign", () -> {
            variable.prettyPrint(pp);
            value.prettyPrint(pp);
        });    }
}
