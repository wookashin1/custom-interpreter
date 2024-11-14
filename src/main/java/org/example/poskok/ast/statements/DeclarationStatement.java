package org.example.poskok.ast.statements;

import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import org.example.poskok.ast.ASTPrettyPrinter;
import org.example.poskok.ast.Expr;
import org.example.poskok.ast.Location;
import org.example.poskok.ast.Statement;

@Getter
@Setter
@EqualsAndHashCode(callSuper=true)
public class DeclarationStatement extends Statement {

    private String type;
    private String name;
    private Expr value;

    public DeclarationStatement(Location location, String type, String name, Expr value) {
        super(location);
        this.type = type;
        this.name = name;
        this.value = value;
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
}
