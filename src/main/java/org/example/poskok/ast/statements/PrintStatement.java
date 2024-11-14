package org.example.poskok.ast.statements;


import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import org.example.poskok.ast.ASTPrettyPrinter;
import org.example.poskok.ast.Expr;
import org.example.poskok.ast.Location;
import org.example.poskok.ast.Statement;

import java.util.List;

@Getter
@Setter
@EqualsAndHashCode(callSuper=true)
public class PrintStatement extends Statement {
    private List<Expr> args;

    public PrintStatement(Location location, List<Expr> args) {
        super(location);
        this.args = args;
    }

    @Override
    public void prettyPrint(ASTPrettyPrinter pp) {
        pp.node("print",
                () -> {
                    args.forEach(x -> x.prettyPrint(pp));
                });
    }


}
