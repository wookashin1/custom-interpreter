package org.example.poskok.ast.statements;


import org.example.poskok.ast.ASTPrettyPrinter;
import org.example.poskok.ast.Location;
import org.example.poskok.ast.Statement;
import org.example.poskok.ast.types.Type;


public class ScanStatement extends Statement {

    private DeclarationStatement declaration;
    private Type variableType; // Novi atribut za čuvanje tipa

    public ScanStatement(Location location, DeclarationStatement identifier) {
        super(location);
        this.declaration = identifier;
        this.variableType = identifier.getType();
    }

    @Override
    public void prettyPrint(ASTPrettyPrinter pp) {
        pp.node("scan", () -> pp.terminal("input into %s".formatted(declaration)));
    }

    public DeclarationStatement getDeclaration() {
        return declaration;
    }

    public void setDeclaration(DeclarationStatement identifier) {
        this.declaration = identifier;
    }

    public Type getVariableType() {
        return variableType;
    }

    public void setVariableType(Type variableType) {
        this.variableType = variableType;
    }
}
