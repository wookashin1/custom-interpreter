package org.example.poskok.ast;

import lombok.Getter;

import java.util.List;

@Getter
public class ParamsList extends Tree{

    private final List<Parameter> parameters;

    public ParamsList(Location location, List<Parameter> parameters) {
        super(location);
        this.parameters = parameters;
    }

    @Override
    public void prettyPrint(ASTPrettyPrinter pp) {
        pp.node("param_list", () -> {
            for (Parameter param : parameters) {
                pp.terminal("%s %s".formatted(param.getType(), param.getName()));
            }
        });
    }

}
