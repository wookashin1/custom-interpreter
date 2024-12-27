package org.example.poskok;


import org.antlr.v4.runtime.*;
import org.example.poskok.ast.*;

import java.util.HashMap;
import java.util.Map;

public class Poskok {
    //vodi racuna o greskama i ispisuje ih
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


    /* Type handling.  */
    private final NumberType numberType = new NumberType();
    private final VoidType voidType = new VoidType();
    private final BoolType boolType = new BoolType();
    private final CharType charType = new CharType();
    private final StringType stringType = new StringType();
    private final ArrayType arrayType = new ArrayType(new NumberType());


    public Type getNumberType() {
        return new NumberType();
    }

    public Type getStringType() {
        return new StringType();
    }

    public Type getBoolType() {
        return new BoolType();
    }

    public Type getCharType() {
        return new CharType();
    }

    public VoidType getVoidType() {
        return voidType;
    }

    private final Map<Type, ArrayType> arrayTypes = new HashMap<>();

    public ArrayType arrayType(Type elementType) {
        return arrayTypes.computeIfAbsent(elementType, ArrayType::new);
    }

}
