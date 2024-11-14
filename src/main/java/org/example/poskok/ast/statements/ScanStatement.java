package org.example.poskok.ast.statements;

import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import org.example.poskok.ast.ASTPrettyPrinter;
import org.example.poskok.ast.Location;
import org.example.poskok.ast.Statement;

@Getter
@Setter
@EqualsAndHashCode(callSuper=true)
public class ScanStatement extends Statement {

    private String identifier;

    public ScanStatement(Location location, String identifier) {
        super(location);
        this.identifier = identifier;
    }

    @Override
    public void prettyPrint(ASTPrettyPrinter pp) {
        pp.node("scan", () -> pp.terminal("input into %s".formatted(identifier)));
    }
}
