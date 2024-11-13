package org.example.poskok.ast;

public abstract class Tree {

    private Location location;

    public Tree(Location location) {
        this.location = location;
    }

    public abstract void prettyPrint();
}
