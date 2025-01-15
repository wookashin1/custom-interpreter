package org.example.poskok.ast.expressions;


import org.example.poskok.ast.*;
import org.example.poskok.ast.statements.DeclarationStatement;
import org.example.poskok.ast.types.Type;

import java.util.List;


public class FunctionCallExpression extends Expr {

    private DeclarationStatement functionDeclaration;
    private List<Expr> arguments;

    public FunctionCallExpression(Location location, DeclarationStatement functionName, List<Expr> arguments) {
        super(location, Operation.VALUE);
        this.functionDeclaration = functionName;
        this.arguments = arguments;
    }

    private Type returnType;

    @Override
    public void prettyPrint(ASTPrettyPrinter pp) {
        pp.node(
                "FunctionCall",
                () -> {
                    pp.node("functionName", () -> pp.terminal(functionDeclaration.getName()));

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


    public DeclarationStatement getFunctionDeclaration() {
        return functionDeclaration;
    }

    public void setFunctionDeclaration(DeclarationStatement functionDeclaration) {
        this.functionDeclaration = functionDeclaration;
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
