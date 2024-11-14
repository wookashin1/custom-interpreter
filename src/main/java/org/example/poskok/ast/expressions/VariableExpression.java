package org.example.poskok.ast.expressions;

import lombok.Getter;
import org.example.poskok.ast.ASTPrettyPrinter;
import org.example.poskok.ast.Expr;
import org.example.poskok.ast.Location;
import org.example.poskok.ast.Operation;

@Getter
public class VariableExpression extends Expr {

    private String name;

    public VariableExpression(Location location, String varName) {
        super(location, Operation.VALUE);
        this.name = varName;
    }

    public String getName() {
        return name;
    }

    @Override
    public void prettyPrint(ASTPrettyPrinter pp) {
        pp.node("var", () -> pp.terminal(name));
    }
}
