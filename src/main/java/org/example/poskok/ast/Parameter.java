package org.example.poskok.ast;

import lombok.Getter;

@Getter
public class Parameter {
    private final String type;
    private final String name;

    public String getType() {
        return type;
    }

    public String getName() {
        return name;
    }

    public Parameter(String type, String name) {
        this.type = type;
        this.name = name;
    }
}
