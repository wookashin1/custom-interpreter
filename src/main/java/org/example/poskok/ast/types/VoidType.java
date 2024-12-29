package org.example.poskok.ast.types;

public class VoidType implements Type {
    @Override
    public String userReadableName() {
        return "void";
    }

    @Override
    public boolean isCompatibleWIth(Type other) {
        if (this == other) return true; // Ako su iste instance, odmah vrati true
        if (other == null) return false;
        return this.getClass().equals(other.getClass());
    }
}
