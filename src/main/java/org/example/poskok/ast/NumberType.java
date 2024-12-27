package org.example.poskok.ast;



public class NumberType implements Type {
    @Override
    public String userReadableName() {
        return "number";
    }
}
