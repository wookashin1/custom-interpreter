package org.example.poskok.ast;

import lombok.EqualsAndHashCode;
import lombok.Getter;

@Getter
@EqualsAndHashCode(callSuper=true)
public abstract class Expr extends Tree{

    private Operation operation;

    public Operation getOperation() {
        return operation;
    }


    public Expr(Location location, Operation operation) {
        super(location);
        this.operation = operation;
    }
}
