package org.example.poskok.ast.statements;


import org.example.poskok.ast.ASTPrettyPrinter;
import org.example.poskok.ast.Location;
import org.example.poskok.ast.Statement;
import org.example.poskok.ast.types.Type;


public class ScanStatement extends Statement {

    private String identifier;
    private Type variableType; // Novi atribut za čuvanje tipa

    public ScanStatement(Location location, String identifier, Type variableType) {
        super(location);
        this.identifier = identifier;
        this.variableType = variableType;
    }

    @Override
    public void prettyPrint(ASTPrettyPrinter pp) {
        pp.node("scan", () -> pp.terminal("input into %s".formatted(identifier)));
    }

    public String getIdentifier() {
        return identifier;
    }

    public void setIdentifier(String identifier) {
        this.identifier = identifier;
    }

    public Type getVariableType() {
        return variableType;
    }

    public void setVariableType(Type variableType) {
        this.variableType = variableType;
    }
}
