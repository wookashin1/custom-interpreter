package org.example.poskok.ast.statements;


import org.example.poskok.ast.ASTPrettyPrinter;
import org.example.poskok.ast.Expr;
import org.example.poskok.ast.Location;
import org.example.poskok.ast.Statement;

import java.beans.Expression;


public class ReturnStatement extends Statement {
    private Expr value;

    public ReturnStatement(Location location, Expr value) {
        super(location);
        this.value = value;
    }


    @Override
    public void prettyPrint(ASTPrettyPrinter pp) {
        pp.node("ReturnStatement", () -> {
            if (value != null) {
                pp.node("value", () -> value.prettyPrint(pp));
            } else {
                pp.terminal("value: null");
            }
        });
    }

    public Expr getValue() {
        return value;
    }

    public void setValue(Expr value) {
        this.value = value;
    }
}
