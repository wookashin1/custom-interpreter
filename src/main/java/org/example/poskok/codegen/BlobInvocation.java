package org.example.poskok.codegen;


import java.util.ArrayList;
import java.util.List;

public class BlobInvocation {

    private final List<Value> operandStack = new ArrayList<>();

    private final Blob blob;

    private final Value[] upvalues;

    private final Value[] locals;

    private final int prevIp;

    public BlobInvocation(Blob blob, Value[] upvalues, Value[] locals, int prevIp) {
        this.blob = blob;
        this.upvalues = upvalues;
        this.locals = locals;
        this.prevIp = prevIp;
    }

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
