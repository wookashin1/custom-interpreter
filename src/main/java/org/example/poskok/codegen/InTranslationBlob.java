package org.example.poskok.codegen;

import org.example.poskok.ast.statements.DeclarationStatement;

import java.util.HashMap;
import java.util.IdentityHashMap;

public class InTranslationBlob {

    private final Blob code;

    private final HashMap<DeclarationStatement, Integer> localSlots;

    public record UpValSlotInfo(int slotNr, UpvalueMapEntry entry){}

    private final IdentityHashMap<DeclarationStatement, UpValSlotInfo> upValSlots;

    private final InTranslationBlob previousBlob;

    private int localDepth = 0;
    private int maxLocalDepth = 0;

    public void setLocalDepth(int localDepth) {
        if((this.localDepth = localDepth) > maxLocalDepth) {
            maxLocalDepth = localDepth;
        }
    }

    public InTranslationBlob(Blob code, HashMap<DeclarationStatement, Integer> localSlots, IdentityHashMap<DeclarationStatement, UpValSlotInfo> upValSlots, InTranslationBlob previousBlob) {
        this.code = code;
        this.localSlots = localSlots;
        this.upValSlots = upValSlots;
        this.previousBlob = previousBlob;
    }


    public Blob getCode() {
        return code;
    }

    public int getMaxLocalDepth() {
        return maxLocalDepth;
    }

    public int getLocalDepth() {
        return localDepth;
    }

    public HashMap<DeclarationStatement, Integer> getLocalSlots() {
        return localSlots;
    }

    public IdentityHashMap<DeclarationStatement, UpValSlotInfo> getUpValSlots() {
        return upValSlots;
    }

    public InTranslationBlob getPreviousBlob() {
        return previousBlob;
    }
}
