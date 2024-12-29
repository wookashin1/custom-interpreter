package org.example.poskok.ast.types;


public class ArrayType implements Type {
    private Type elementType;

    public ArrayType(Type elementType) {
        this.elementType = elementType;
    }

    @Override
    public String userReadableName() {
        return elementType.userReadableName() + "[]";
    }

    @Override
    public boolean isCompatibleWIth(Type other) {
        if (this == other) return true; // Ako su iste instance, odmah vrati true
        if (other == null) return false;
        return this.getClass().equals(other.getClass());
    }

    public Type getElementType() {
        return elementType;
    }
}
