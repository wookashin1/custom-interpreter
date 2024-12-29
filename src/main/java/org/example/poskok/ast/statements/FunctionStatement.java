package org.example.poskok.ast.statements;

import org.example.poskok.ast.*;
import org.example.poskok.ast.types.Type;

import java.util.List;


public final class FunctionStatement extends DeclarationStatement {

    private String name;
    private ParamsList parameters;
    private Type returnType;
    private List<Statement> body;

    public FunctionStatement(Location location, String name, ParamsList parameters, List<Statement> body, Type returnType) {
        super(location, name, null, returnType);
        this.name = name;
        this.parameters = parameters;
        this.body = body;
        this.returnType = returnType;
    }

    @Override
    public void prettyPrint(ASTPrettyPrinter pp) {
        pp.node("function declaration: %s".formatted(name), () -> {
            pp.node("returnType", () -> {
                if (returnType != null) {
                    pp.terminal("type: " + returnType.userReadableName());
                } else {
                    pp.terminal("void");
                }
            });
            pp.node("parameters", () -> parameters.prettyPrint(pp));
            pp.node("body", () -> body.forEach(stmt -> stmt.prettyPrint(pp)));
        });
    }


    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public ParamsList getParameters() {
        return parameters;
    }

    public void setParameters(ParamsList parameters) {
        this.parameters = parameters;
    }

    public Type getReturnType() {
        return returnType;
    }

    public void setReturnType(Type returnType) {
        this.returnType = returnType;
    }

    public List<Statement> getBody() {
        return body;
    }

    public void setBody(List<Statement> body) {
        this.body = body;
    }
}
