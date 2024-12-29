package org.example.poskok.ast.types;

import java.util.List;

public class FunctionType implements Type {

    private Type returnType;
    private List<Type> argumentTypes;

    public FunctionType (Type returnType, List<Type> argType)
    {
        this.returnType = returnType;
        this.argumentTypes = argType;
    }

    @Override
    public String userReadableName() {
        String args = argumentTypes.stream()
                .map(Type::userReadableName)
                .reduce((a, b) -> a + ", " + b)
                .orElse("");

        return "(" + args + ") -> " + returnType.userReadableName();
    }

    @Override
    public boolean isCompatibleWIth(Type other) {
        if (this == other) return true; // Ako su iste instance, odmah vrati true
        if (other == null) return false;
        return this.getClass().equals(other.getClass());
    }


    public Type getReturnType() {
        return returnType;
    }

    public void setReturnType(Type returnType) {
        this.returnType = returnType;
    }

    public List<Type> getArgumentTypes() {
        return argumentTypes;
    }

    public void setArgumentTypes(List<Type> argumentTypes) {
        this.argumentTypes = argumentTypes;
    }
}
