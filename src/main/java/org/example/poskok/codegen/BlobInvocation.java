package org.example.poskok.codegen;


import java.util.ArrayList;
import java.util.List;

public class BlobInvocation {

    private final List<Value> operandStack = new ArrayList<>();

    /** blob koji se trenutno izvrsava. */
    private final Blob blob;

    /** upvalue tabela. */
    private final Value[] upvalues;

    /** Local tabela. */
    private final Value[] locals;

    /** prethodni instructionPointer. */
    private final int prevIp;

    public BlobInvocation(Blob blob, Value[] upvalues, Value[] locals, int prevIp) {
        this.blob = blob;
        this.upvalues = upvalues;
        this.locals = locals;
        this.prevIp = prevIp;
    }
    /**
     * Konstruktor za toplevel blob. Nema lokalnih promenljivih niti upvalues.
     */
    public BlobInvocation(Blob blob) {
        this(blob, null, null, -1);
    }

    public List<Value> getOperandStack() {
        return operandStack;
    }

    public Blob getBlob() {
        return blob;
    }

    public Value[] getUpvalues() {
        return upvalues;
    }

    public Value[] getLocals() {
        return locals;
    }

    public int getPrevIp() {
        return prevIp;
    }
}
