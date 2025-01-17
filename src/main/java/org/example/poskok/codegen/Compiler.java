package org.example.poskok.codegen;

import com.sun.jdi.BooleanType;
import org.example.poskok.Poskok;
import org.example.poskok.ast.*;
import org.example.poskok.ast.expressions.*;
import org.example.poskok.ast.statements.*;
import org.example.poskok.ast.types.CharType;
import org.example.poskok.ast.types.NumberType;
import org.example.poskok.ast.types.StringType;
import org.example.poskok.codegen.InTranslationBlob.UpValSlotInfo;

import java.util.*;

import static org.example.poskok.codegen.Code.*;
import static org.example.poskok.codegen.UpvalueMapEntry.UpvalueLocation.UPVALUE;

public class Compiler{

    private final Poskok p;

    private InTranslationBlob blob = null;

    public Compiler(Poskok p) {
        this.p = p;
    }

    public Blob compile(StatementList statements) {
        assert !(p.hadError() || p.hadRuntimeError());
        assert blob == null;

        var outerBlob = new InTranslationBlob(new Blob(),
                null,
                null,
                blob);

        blob = outerBlob;

        compileBlock(statements);
        emit(EXIT);

        assert blob == outerBlob;
        blob = null;

        assert outerBlob.getMaxLocalDepth() == 0;
        return outerBlob.getCode();
    }

    private void compileBlock(StatementList statements) {

        if (blob == null) {
            throw new IllegalStateException("Blob is not initialized before compiling a block.");
        }


        var currentBlob = blob;
        var oldLocalDepth = currentBlob.getLocalDepth();

        for (var statement : statements.getStatements())
            compile(statement);

        blob.setLocalDepth(oldLocalDepth);
        assert currentBlob == blob;
    }

    private DeclarationStatement parameterToDeclaration(Parameter parameter) {
        //genericka lokacija
        Location location = new Location(new Position(0, 0), new Position(0, 0));
        return new DeclarationStatement(location, parameter.getName(), null, parameter.getType());
    }


    private int compileFunction(FunctionStatement functionStatement) {
        var function = new Function(functionStatement);

        blob = new InTranslationBlob(new Blob(),
                new HashMap<>(),
                new IdentityHashMap<>(),
                blob);

        var newFnID = p.addFunction(function);

        for(Parameter param: functionStatement.getParameters().getParameters()){
            declareVariable(parameterToDeclaration(param));
        }

        compileBlock(functionStatement.getBody());

        function.setCode(blob.getCode());
        function.setLocalCount(blob.getMaxLocalDepth());

        var upvals = new UpvalueMapEntry[blob.getUpValSlots().size()];
        function.setUpvalueMap(upvals);
        blob.getUpValSlots()
                .values()
                .forEach(s -> upvals[s.slotNr()] = s.entry());

        //vracanje na prethodni blob
        blob = blob.getPreviousBlob();

        return newFnID;
    }


    private Instruction declareVariable(DeclarationStatement declaration) {
        if (blob.getPreviousBlob() == null) {

            return new Instruction(SET_GLOBAL, p.declareGlobal(declaration));
        } else {
            var newVarId = blob.getLocalDepth();
            blob.setLocalDepth(newVarId + 1);
            var oldId = blob.getLocalSlots().put(declaration, newVarId);
            assert oldId == null;
            return new Instruction(SET_LOCAL, newVarId);
        }
    }

    private Instruction findLocalInsn(InTranslationBlob blob, DeclarationStatement decl) {
        var locals = blob.getLocalSlots();
        var upvals = blob.getUpValSlots();
        assert locals != null && upvals != null;

        var local = locals.get(decl);
        if (local != null)
            return new Instruction(GET_LOCAL, local);

        var upval = blob.getUpValSlots().get(decl);
        if (upval != null)
            return new Instruction(GET_UPVALUE, upval.slotNr());

        var inSuperscope = findLocalInsn(blob.getPreviousBlob(), decl);
        var upvalSlot = blob.getUpValSlots().size();

        var upvalME = new UpvalueMapEntry(switch (inSuperscope.getOpcode()) {
            case GET_LOCAL -> UpvalueMapEntry.UpvalueLocation.LOCAL;
            case GET_UPVALUE -> UPVALUE;
            default -> throw new IllegalArgumentException();
        }, Math.toIntExact(inSuperscope.getArg1()));

        var oldSlot = blob.getUpValSlots()
                .put(decl, new UpValSlotInfo(upvalSlot, upvalME));
        assert oldSlot == null;
        return new Instruction(GET_UPVALUE, upvalSlot);
    }

    private Instruction getVarInsn(DeclarationStatement decl) {
        return p.getGlobalSlot(decl)
                .map(s -> new Instruction(GET_GLOBAL, s))
                .orElseGet(() -> findLocalInsn(blob, decl));
    }

    public void compile(Statement statement) {
        switch (statement){
            case FunctionStatement functionStatement ->{
                var newVarSetter = declareVariable(functionStatement);
                var fnId = compileFunction(functionStatement);
                emit(PUSH_FUNC, fnId);
                emit(newVarSetter);
            }
            case DeclarationStatement declaration ->{
                var newVarSetter = declareVariable(declaration);
                if(declaration.getValue() == null){
                    var type = declaration.getType();
                    if (type instanceof NumberType) compile(new IntLiteralExpression(declaration.getLocation(), 0));
                    else if (type instanceof BooleanType) compile(new BoolLiteralExpression(declaration.getLocation(), Boolean.TRUE));
                    else if(type instanceof StringType) compile(new StringLiteralExpression(declaration.getLocation(), ""));
                    else if(type instanceof CharType) compile(new CharLiteralExpression(declaration.getLocation(), '_'));

                }else compile(declaration.getValue());

                emit(newVarSetter);
            }
            case PrintStatement printStatement ->{
                printStatement.getArgs().forEach(expr -> {
                    compile(expr);
                    emit(PRINT);
                });
            }
            case ScanStatement scanStatement ->{
                var variable = scanStatement.getDeclaration();
                if (p.getGlobalSlot(variable).isPresent()) {
                    emit(SCAN, p.getGlobalSlot(variable).get());
                } else {
                    var insn = findLocalInsn(blob, variable);
                    switch (insn.getOpcode()) {
                        case GET_LOCAL -> emit(SCAN, insn.getArg1());
                        case GET_UPVALUE -> throw new IllegalStateException("Cannot SCAN into an upvalue");
                        default -> throw new IllegalStateException("Invalid scope for SCAN");
                    }
                }
            }
            case ExprStatement exprStatement ->{
                compile(exprStatement.getExpr());
                emit(POP);
            }
            case ForStatement forStatement ->{
                if (forStatement.getInitialization() != null) {
                    compile((Statement) forStatement.getInitialization());
                }

                var startIp = ip();
                compile(forStatement.getCondition());
                var skipBody = emit(JUMP_FALSE, Integer.MAX_VALUE);

                compileBlock(forStatement.getBody());

                if (forStatement.getUpdate() != null) {
                    compile(forStatement.getUpdate());
                    emit(POP);
                }

                emit(JUMP, jumpOffset(startIp));

                backpatch(skipBody);
            }
            case WhileStatement whileStatement ->{
                var startIp = ip();

                compile(whileStatement.getCondition());
                var skipBody = emit(JUMP_FALSE, Integer.MAX_VALUE);

                compileBlock(whileStatement.getBody());

                emit(JUMP, jumpOffset(startIp));
                backpatch(skipBody);
            }
            case IfStatement ifStatement ->{
                compile(ifStatement.getCondition());
                if(ifStatement.getElseStatements() != null){
                    var skipElse = emit(JUMP_TRUE, Integer.MAX_VALUE);
                    emit(POP);

                    compileBlock(ifStatement.getElseStatements());

                    var skipThen = emit(JUMP, Integer.MAX_VALUE);
                    backpatch(skipElse);
                    emit(POP);

                    compileBlock(ifStatement.getThenStatements());

                    backpatch(skipThen);
                }else{
                    var skipThen = emit(JUMP_FALSE, Integer.MAX_VALUE);
                    emit(POP);
                    compile(ifStatement.getThenStatements());
                    var skipPop = emit(JUMP, Integer.MAX_VALUE);
                    backpatch(skipThen);
                    emit(POP);
                    backpatch(skipPop);
                }
            }
            case ReturnStatement returnStatement ->{
                if(returnStatement.getValue() != null){
                    compile(returnStatement.getValue());
                    emit(RETURN);
                }else emit(RETURN_VOID);
            }

            default -> throw new IllegalStateException("Unexpected state: " + statement);
        }
    }



    public void compile(Expr expr) {
        switch (expr){
            case ArrayAccessExpression arrayAccessExpression ->{
                compile(arrayAccessExpression.getArrayName());
                compile(arrayAccessExpression.getIndex());
                emit(GET_INDEX);
            }
            case ArrayLiteralExpression arrayLiteralExpression ->{
                for (Expr elem : arrayLiteralExpression.getValues()){
                    compile(elem);
                }
                emit(PUSH_ARRAY, arrayLiteralExpression.getValues().size());
            }
            case AssignExpression assignExpression -> {
                var variable = assignExpression.getVariable();
                var value = assignExpression.getValue();

                compile(value);
                if (p.getGlobalSlot(variable.getVariable()).isPresent()) {
                    emit(SET_GLOBAL, p.getGlobalSlot(variable.getVariable()).get());
                } else {
                    var insn = findLocalInsn(blob, variable.getVariable());
                    switch (insn.getOpcode()) {
                        case GET_LOCAL -> emit(SET_LOCAL, insn.getArg1());
                        case GET_UPVALUE -> emit(SET_UPVALUE, insn.getArg1());
                        default -> throw new IllegalArgumentException("Invalid scope for assignment");
                    }
                }
            }
            case BinaryExpression binaryExpression ->{
                System.out.println("desilo se");
                var op = binaryExpression.getOperation();
                compile(binaryExpression.getLeft());
                if(op == Operation.AND || op == Operation.OR){
                    var skip = emit(op == Operation.AND ? JUMP_FALSE : JUMP_TRUE, Integer.MAX_VALUE);
                    emit(POP);
                    compile(binaryExpression.getRight());
                    backpatch(skip);
                    break;
                }
                compile(binaryExpression.getRight());
                switch (op){
                    case ADD -> emit(ADD);
                    case SUB -> emit(SUB);
                    case GREATER_THAN -> emit(GREATER_THAN);
                    case LESS_THAN -> emit(LESS_THAN);
                    case GREATER_EQ -> emit(GREATER_EQUAL);
                    case LESS_EQ -> emit(LESS_EQUAL);
                    case IS_EQUAL -> emit(EQUAL);
                    case NOT_EQUAL_TO -> emit(NOT_EQUAL);
                    default -> throw new AssertionError();
                }
            }
            case BoolLiteralExpression boolLiteralExpression ->{
                if(boolLiteralExpression.getValue()){
                    emit(PUSH_TRUE);
                }else emit(PUSH_FALSE);
            }
            case CharLiteralExpression charLiteralExpression ->{
                int index = blob.getCode().addConstant(charLiteralExpression.getValue(), Constant.ConstantType.CHAR);
                emit(PUSHI, index);
            }
            case FunctionCallExpression call -> {
                emit(GET_GLOBAL, p.getGlobalSlot(call.getFunctionDeclaration()).orElseThrow(() ->
                        new IllegalStateException("Function not found: " + call.getFunctionDeclaration().getName())
                ));

                call.getArguments().forEach(this::compile);

                emit(CALL, call.getArguments().size());
            }
            case IntLiteralExpression intLiteralExpression ->{
                int index = blob.getCode().addConstant(intLiteralExpression.getValue(), Constant.ConstantType.INT);
                emit(PUSHI, index);
            }
            case StringLiteralExpression stringLiteralExpression ->{
                int index = blob.getCode().addConstant(stringLiteralExpression.getValue(), Constant.ConstantType.STRING);
                emit(PUSHI, index);
            }
            case UnaryExpression unaryExpression ->{
                compile(unaryExpression.getExpression());
                emit(NOT);
            }
            case VariableExpression variableExpression ->{
                emit(getVarInsn(variableExpression.getVariable()));
            }
            default -> throw new IllegalStateException("Unexpected expression: " + expr);
        }
    }


    private int jumpOffset(int to){
        return jumpOffset(to, ip());
    }

    private int jumpOffset(int to, int from){
        return to - (from + 1);
    }

    private record IPInsn (int ip, Instruction insn){
    }

    private IPInsn emit(Code code){
        if (blob == null) {
            throw new IllegalStateException("Blob is null. Cannot emit instructions.");
        }
        var insn = new Instruction(code);
        var ip = blob.getCode().getInstructionCount();
        blob.getCode().addInstruction(insn);
        return new IPInsn (ip, insn);
    }

    private IPInsn emit(Code code, int arg1){
        if (blob == null) {
            throw new IllegalStateException("Blob is null. Cannot emit instructions.");
        }
        var insn = new Instruction(code, arg1);
        var ip = blob.getCode().getInstructionCount();
        blob.getCode().addInstruction(insn);
        return new IPInsn(ip, insn);
    }

    private IPInsn emit(Instruction instruction){
        if (blob == null) {
            throw new IllegalStateException("Blob is null. Cannot emit instructions.");
        }
        var ip = blob.getCode().getInstructionCount();
        blob.getCode().addInstruction(instruction);
        return new IPInsn(ip, instruction);
    }

    private int ip(){
        if (blob == null) {
            throw new IllegalStateException("Blob is null in ip(). Ensure that blob is initialized before calling ip().");
        }
        if (blob.getCode() == null) {
            throw new IllegalStateException("Blob's code is null in ip(). Ensure that Blob has been initialized properly.");
        }
        return blob.getCode().getInstructionCount();
    }

    private void backpatch(IPInsn insn){
        backpatch(insn, ip());
    }

    private void backpatch(IPInsn insn, int to){
        if (insn == null) {
            throw new IllegalStateException("IPInsn is null in backpatch.");
        }
        if (insn.insn == null) {
            throw new IllegalStateException("Instruction in IPInsn is null in backpatch.");
        }
        assert(List.of(JUMP, JUMP_TRUE, JUMP_FALSE).contains(insn.insn.getOpcode()));
        var relIp = jumpOffset(to, insn.ip);
        insn.insn.setArg1(relIp);
    }
}
