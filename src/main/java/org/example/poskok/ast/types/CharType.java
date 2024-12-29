package org.example.poskok.ast.types;

public class CharType implements Type {
    @Override
    public String userReadableName() {
        return "char";
    }

    @Override
    public boolean isCompatibleWIth(Type other) {
        if (this == other) return true; // Ako su iste instance, odmah vrati true
        if (other == null) return false;
        return this.getClass().equals(other.getClass());
    }
}
