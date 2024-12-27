package org.example.poskok.ast;


public abstract class Tree {

    private Location location;

    public Location getLocation() {
        return location;
    }

    public void setLocation(Location location) {
        this.location = location;
    }

    public Tree(Location location) {
        this.location = location;
    }

    public abstract void prettyPrint(ASTPrettyPrinter pp);
}
