package org.example.poskok;


import org.antlr.v4.runtime.*;
import org.example.poskok.ast.*;
import org.example.poskok.ast.statements.DeclarationStatement;
import org.example.poskok.ast.types.*;
import org.example.poskok.codegen.Blob;
import org.example.poskok.codegen.Function;

import java.io.PrintStream;
import java.util.*;

public class Poskok {
    private boolean hadError = false;
    private boolean hadRuntimeError = false;

    public void setHadError(boolean hadError) {
        this.hadError = hadError;
    }

    public void setHadRuntimeError(boolean hadRuntimeError) {
        this.hadRuntimeError = hadRuntimeError;
    }

    public boolean hadError() {
        return hadError;
    }

    public boolean hadRuntimeError() {
        return hadRuntimeError;
    }

    public ANTLRErrorListener errorListener() {
        return new BaseErrorListener() {
            @Override
            public void syntaxError(Recognizer<?, ?> recognizer,
                                    Object offendingSymbol, int line,
                                    int charPositionInLine, String msg,
                                    RecognitionException e) {
                var pos = new Position(line, charPositionInLine);
                error(new Location(pos, pos), "%s", msg);
            }
        };
    }

    public void error(Location location, String message, Object... args) {
        var p = location.start();
        System.err.printf ("error: %d:%d: %s\n", p.line(), p.column(),
                message.formatted(args));
        setHadError(true);
    }


    private final NumberType numberType = new NumberType();
    private final VoidType voidType = new VoidType();
    private final BoolType boolType = new BoolType();
    private final CharType charType = new CharType();
    private final StringType stringType = new StringType();


    public Type getNumberType() {
        return numberType;
    }

    public Type getStringType() {
        return stringType;
    }

    public Type getBoolType() {

        return boolType;
    }

    public Type getCharType() {
        return charType;
    }

    public VoidType getVoidType() {

        return voidType;
    }

    private final Map<Type, ArrayType> arrayTypes = new HashMap<>();
    public ArrayType arrayOfTypes(Type elementType) {
        return arrayTypes.computeIfAbsent(elementType, ArrayType::new);
    }

    private final List<Function> functions = new ArrayList<>();


    public int addFunction(Function newFunction) {
        var itsIndex = functions.size();
        functions.add(newFunction);
        return itsIndex;
    }

    public Function getFunction(int functionId) {
        return functions.get(functionId);
    }

    private final IdentityHashMap<DeclarationStatement, Integer> globalIndices =
            new IdentityHashMap<>();

    public int declareGlobal(DeclarationStatement newGlobal) {
        var newGlobalNumber = globalIndices.size();
        var oldIndex = globalIndices.put(newGlobal, newGlobalNumber);

        assert oldIndex == null;
        return newGlobalNumber;
    }


    public int getGlobalCount() {
        return globalIndices.size();
    }

    public Optional<Integer> getGlobalSlot(DeclarationStatement global) {
        var globalSlot = globalIndices.get(global);
        return Optional.ofNullable(globalSlot);
    }


    //compile
    private int printedVariableCount = 0;
    private int printedFunctionCount = 0;
    public void dumpNewAssembly(PrintStream out, Blob bytecode) {
        if (printedVariableCount < globalIndices.size())
            out.println("New globals:");
        globalIndices
                .entrySet()
                .stream()
                .filter(e -> e.getValue() >= printedVariableCount)
                .forEach(e ->
                        out.printf("  %4x: %s\n",
                                e.getValue(), e.getKey().getName()));
        printedVariableCount = globalIndices.size();

        if (printedVariableCount < functions.size())
            out.println("New functions:");
        for (; printedFunctionCount < functions.size();
             printedFunctionCount++) {
            var fn = getFunction(printedFunctionCount);
            var fnTag = "FN%x".formatted(printedFunctionCount);
            out.printf("  %-6s: Function '%s'\n", fnTag,
                    fn.getFunDecl().getName());
            dumpBlob(out, "  ", fn.getCode());
            out.printf("  - Upvalues:\n");
            var upvals = fn.getUpvalueMap();
            for (int u = 0; u < upvals.length; u++) {
                out.printf("    %4x: %s\n", u, upvals[u].format());
            }
        }
        out.println("Toplevel blob:");
        dumpBlob(out, "  ", bytecode);
    }

    private void dumpBlob(PrintStream out, String indent, Blob blob) {
        if (!blob.code().isEmpty())
            out.printf("%s- Code:\n", indent);
        for (int i = 0; i < blob.code().size(); i++){
            var insn = blob.code().get(i);
            out.printf("%s  %4x: %s\n", indent, i, insn);
        }
        if (!blob.constantTable().isEmpty())
            out.printf("%s- Constants:\n", indent);
        for (int i = 0; i < blob.constantTable().size(); i++){
            out.printf("%s  %4x: %s\n", indent, i, blob.constantTable().get(i));
        }
    }

}
