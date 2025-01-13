package org.example.poskok.codegen;

import org.example.poskok.ast.statements.FunctionStatement;

public class Function {

    private Blob code;

    private UpvalueMapEntry[] upvalueMap;

    private int localCount = -1;

    private FunctionStatement funDecl;

    public Function(FunctionStatement funDecl) {
        this.funDecl = funDecl;
    }

    public Blob getCode() {
        return code;
    }

    public void setCode(Blob code) {
        this.code = code;
    }

    public UpvalueMapEntry[] getUpvalueMap() {
        return upvalueMap;
    }

    public void setUpvalueMap(UpvalueMapEntry[] upvalueMap) {
        this.upvalueMap = upvalueMap;
    }

    public int getLocalCount() {
        return localCount;
    }

    public void setLocalCount(int localCount) {
        this.localCount = localCount;
    }

    public FunctionStatement getFunDecl() {
        return funDecl;
    }

    public void setFunDecl(FunctionStatement funDecl) {
        this.funDecl = funDecl;
    }
}
