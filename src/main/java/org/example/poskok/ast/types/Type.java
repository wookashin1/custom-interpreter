package org.example.poskok.ast.types;

public interface Type {
    String userReadableName();

    boolean isCompatibleWIth(Type other);
}
