package org.example.poskok.ast;


import org.example.poskok.ast.types.Type;

public class Parameter {
    private final Type type;
    private final String name;

    public Type getType() {
        return type;
    }

    public String getName() {
        return name;
    }

    public Parameter(Type type, String name) {
        this.type = type;
        this.name = name;
    }

}
