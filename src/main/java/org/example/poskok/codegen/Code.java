package org.example.poskok.codegen;

public enum Code {
    POP,
    PUSH_TRUE,
    PUSH_FALSE,


    PUSHI(1),
    PUSH_FUNC(1),
    PUSH_ARRAY(1),
    RETURN,
    RETURN_VOID,
    CALL(1),

    SET_LOCAL(1),
    GET_LOCAL(1),

    SET_INDEX,
    GET_INDEX,

    GET_GLOBAL (1),
    SET_GLOBAL (1),

    GET_UPVALUE,
    SET_UPVALUE,

    JUMP(1),
    JUMP_TRUE (1),
    JUMP_FALSE(1),

    ADD,
    SUB,

    EQUAL,
    NOT_EQUAL,
    GREATER_THAN,
    GREATER_EQUAL,
    LESS_THAN,
    LESS_EQUAL,

    AND,
    OR,
    NOT,

    SCAN,
    PRINT,
    FINISH_OUTER,
    EXIT
    ;

    public final int argCount;

    Code (){
        this(0);
    }

    Code (int argCount) { this.argCount = argCount; }
}
