package org.example.poskok.ast;


public class ArrayType implements Type {
    private Type elementType;

    public ArrayType(Type elementType) {
        this.elementType = elementType;
    }

    @Override
    public String userReadableName() {
        return elementType.userReadableName() + "[]";
    }

    public Type getElementType() {
        return elementType;
    }
}
