package org.example.poskok.ast;

import lombok.Getter;

@Getter
public abstract class Tree {

    private Location location;

    public Location getLocation() {
        return location;
    }

    public Tree(Location location) {
        this.location = location;
    }

    public abstract void prettyPrint(ASTPrettyPrinter pp);
}
