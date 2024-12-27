package org.example.poskok.ast.expressions;

import org.example.poskok.ast.*;

public class ArrayAccessExpression extends Expr {

    private  VariableExpression array;
    private  Expr index;

    public ArrayAccessExpression(Location location, VariableExpression array, Expr index) {
        super(location, Operation.VALUE);
        this.array = array;
        this.index = index;
    }

    //TODO
    @Override
    public void prettyPrint(ASTPrettyPrinter pp) {
        pp.node("array_access (" + array.getName() + ")", () -> {
            index.prettyPrint(pp);
        });    }

    @Override
    public void inferType() {
        array.inferType();
        index.inferType();

        if (!(array.getResultType() instanceof ArrayType)) {
            throw new RuntimeException("Cannot access non-array type '%s'.");
        }

        if (!(index.getResultType() instanceof NumberType)) {
            throw new RuntimeException("Array index must be of type 'int', but found '%s'.");
        }

        // Rezultantni tip je tip elemenata niza
        setResultType(((ArrayType) array.getResultType()).getElementType());
    }

    public VariableExpression getArray() {
        return array;
    }

    public void setArray(VariableExpression array) {
        this.array = array;
    }

    public Expr getIndex() {
        return index;
    }

    public void setIndex(Expr index) {
        this.index = index;
    }
}
