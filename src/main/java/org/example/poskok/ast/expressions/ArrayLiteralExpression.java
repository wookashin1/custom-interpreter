package org.example.poskok.ast.expressions;

import org.example.poskok.ast.*;

import java.util.List;
import java.util.Objects;
public class ArrayLiteralExpression extends Expr {

    private final List<Expr> values;

    public ArrayLiteralExpression(Location location, List<Expr> values) {
        super(location, Operation.VALUE);
        this.values = values;
    }

    @Override
    public void prettyPrint(ASTPrettyPrinter pp) {
        pp.node("array", () -> values.forEach(x -> pp.terminal(Objects.toString(x))));
    }

    @Override
    public void inferType() {
        // Uvek postavljamo tip niza na `ArrayType(IntType)`
        setResultType(new ArrayType(new NumberType()));
    }

    public List<Expr> getValues() {
        return values;
    }
}
