package org.example.poskok.ast.expressions;

import org.example.poskok.ast.*;

public class ArrayAccessExpression extends Expr {

    private  VariableExpression arrayName;
    private  Expr index;

    public ArrayAccessExpression(Location location, VariableExpression arrayName, Expr index) {
        super(location, Operation.VALUE);
        this.arrayName = arrayName;
        this.index = index;
    }

    //TODO
    @Override
    public void prettyPrint(ASTPrettyPrinter pp) {
        pp.node("array_access (" + arrayName.getVariable().getName() + ")", () -> {
            index.prettyPrint(pp);
        });    }

    public VariableExpression getArrayName() {
        return arrayName;
    }

    public void setArrayName(VariableExpression arrayName) {
        this.arrayName = arrayName;
    }

    public Expr getIndex() {
        return index;
    }

    public void setIndex(Expr index) {
        this.index = index;
    }
}
