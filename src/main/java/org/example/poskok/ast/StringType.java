package org.example.poskok.ast;

public class StringType implements Type {
    @Override
    public String userReadableName() {
        return "string";
    }
}
