package org.example.poskok.codegen;

import java.util.ArrayList;
import java.util.List;

public record Blob(List<Instruction> code, List<Constant> constantTable) {

    public Blob() {
        this(new ArrayList<>(), new ArrayList<>());
    }

    public int addInstruction(Instruction instruction) {
        var newInsstructionIp = code().size();
        code().add(instruction);
        return newInsstructionIp;
    }

    public int getInstructionCount(){
        return code().size();
    }

    public int addConstant(Object value, Constant.ConstantType type) {
        Constant newConstant = new Constant(value, type);
        int index = constantTable().size();
        constantTable().add(newConstant);
        return index;
    }
}

