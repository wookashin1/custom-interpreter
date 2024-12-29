package org.example.poskok.ast.expressions;

import org.example.poskok.ast.*;
import org.example.poskok.ast.statements.DeclarationStatement;

import java.util.Objects;


public final class VariableExpression extends Expr {

    private DeclarationStatement variable;


    public VariableExpression(Location location, DeclarationStatement variable) {
        super(location, Operation.VALUE);
        this.variable = variable;

    }

    public DeclarationStatement getVariable() {
        return variable;
    }

    @Override
    public void prettyPrint(ASTPrettyPrinter pp) {
        pp.node("var", () -> {
            pp.terminal(variable.getName());
            pp.terminal("identity: %s"
                    .formatted(Objects.toIdentityString(variable)));
        }
        );
    }
}
