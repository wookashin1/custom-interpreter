package org.example.poskok.ast;




public abstract class Expr extends Tree{

    private Operation operation;

    public Operation getOperation() {
        return operation;
    }

    private Type resultType;

    public Type getResultType() {
        return resultType;
    }

    public void setResultType(Type resultType) {
        this.resultType = resultType;
    }

    public Expr(Location location, Operation operation) {
        super(location);
        this.operation = operation;
    }

    public abstract void inferType();
}
