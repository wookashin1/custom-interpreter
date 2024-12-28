package org.example.poskok.ast;

public interface Type {
    String userReadableName();

    boolean isCompatibleWIth(Type other);
}
