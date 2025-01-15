package org.example.poskok.codegen;

public record Constant(Object value, ConstantType type) {

    public enum ConstantType {
        INT, CHAR, STRING, FUNCTION, BOOL, ARRAY
    }

}
