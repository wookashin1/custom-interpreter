package org.example.poskok.ast.statements;

import org.example.poskok.ast.*;
import org.example.poskok.ast.types.Type;

import java.util.Objects;


public sealed class DeclarationStatement extends Statement permits FunctionStatement{

    private Type type;
    private String name;
    private Expr value;

    public DeclarationStatement(Location location, String name, Expr value, Type type) {
        super(location);
        this.name = name;
        this.value = value;
        this.type = type;
    }

    @Override
    public void prettyPrint(ASTPrettyPrinter pp) {
        pp.node("declaration of %s %s".formatted(type, name), () -> {
            if (value != null) {
                value.prettyPrint(pp);
            } else {
                pp.terminal("no initial value");
            }
        });
    }

    public Type getType() {
        return type;
    }

    public void setType(Type type) {
        this.type = type;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Expr getValue() {
        return value;
    }

    public void setValue(Expr value) {
        this.value = value;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;

        DeclarationStatement that = (DeclarationStatement) obj;

        return Objects.equals(name, that.name) &&
                Objects.equals(type, that.type);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name, type);
    }
}
