package org.example.poskok.codegen;

public final class Instruction {
    private Code opcode;

    public Code getOpcode() {
        return opcode;
    }

    public Instruction (Code opcode){
        assert opcode.argCount == 0;
        this.opcode = opcode;
    }


    public Instruction (Code opcode, int argCount){
        assert opcode.argCount == 1;
        this.opcode = opcode;
        this.arg1 = argCount;
    }

    private int arg1 = -1;

    public void setArg1(int arg1) {
        assert opcode.argCount >= 1;
        this.arg1 = arg1;
    }

    public int getArg1() {
        return arg1;
    }

    @Override
    public String toString() {
        var string = new StringBuilder();
        string.append(opcode);
        if (opcode.argCount >= 1) {
            string.append(" ");
            string.append(arg1);
        }
        return string.toString();
    }
}
