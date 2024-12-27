package org.example.poskok.ast.expressions;


import org.example.poskok.ast.*;

import java.util.List;
import java.util.Objects;


public class FunctionCallExpression extends Expr {

    private String functionName;
    private List<Expr> arguments;

    public FunctionCallExpression(Location location, String functionName, List<Expr> arguments) {
        super(location, Operation.VALUE);
        this.functionName = functionName;
        this.arguments = arguments;
    }

    private Type returnType;

    @Override
    public void inferType() {

    }

    @Override
    public void prettyPrint(ASTPrettyPrinter pp) {
        pp.node(
                "FunctionCall",
                () -> {
                    pp.node("functionName", () -> pp.terminal(functionName));

                    pp.node(
                            "arguments",
                            () -> arguments.forEach(arg -> arg.prettyPrint(pp))
                    );

                    if (getResultType() != null) {
                        pp.node(
                                "type",
                                () -> pp.terminal(getResultType().userReadableName())
                        );
                    }
                }
        );
    }


    public String getFunctionName() {
        return functionName;
    }

    public void setFunctionName(String functionName) {
        this.functionName = functionName;
    }

    public List<Expr> getArguments() {
        return arguments;
    }

    public void setArguments(List<Expr> arguments) {
        this.arguments = arguments;
    }

    public Type getReturnType() {
        return returnType;
    }

    public void setReturnType(Type returnType) {
        this.returnType = returnType;
    }
}
