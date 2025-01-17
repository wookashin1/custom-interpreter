package org.example.poskok.codegen;

import org.example.poskok.Poskok;
import org.example.poskok.ast.Operation;

import javax.print.attribute.standard.PresentationDirection;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

import static java.lang.Boolean.FALSE;
import static java.lang.Boolean.TRUE;
import static org.example.poskok.codegen.Code.RETURN_VOID;

public class VM {
    private Poskok p;

    public VM(Poskok p) {
        this.p = p;
    }

    private ArrayList<Value> globals = new ArrayList<>();

    private int jump(Instruction instruction, int ip) {
        ip += Math.toIntExact(instruction.getArg1());

        return ip;
    }

    private void binaryOPNum(List<Value> stack, Operation op) {
        var rhs = ((Value.Number) stack.getLast()).number();
        stack.removeLast();

        var lhs = ((Value.Number) stack.getLast()).number();
        stack.removeLast();

        boolean res = switch (op){
            case GREATER_THAN ->  lhs > rhs;
            case GREATER_EQ -> lhs >= rhs;
            case LESS_THAN -> lhs < rhs;
            case LESS_EQ -> lhs <= rhs;
            case IS_EQUAL -> lhs == rhs;
            case NOT_EQUAL_TO -> lhs != rhs;
            default -> false;
        };

        stack.add(res ? new Value.Bool(TRUE): new Value.Bool(FALSE));
    }

    private void binaryOPBool(List<Value> stack, Operation op) {
        var rhs = ((Value.Bool) stack.getLast()).value();
        stack.removeLast();

        var lhs = ((Value.Bool) stack.getLast()).value();
        stack.removeLast();

        boolean res = switch (op){
            case AND -> lhs && rhs;
            case OR -> lhs || rhs;
            default -> false;
        };

        stack.add(res ? new Value.Bool(TRUE): new Value.Bool(FALSE));
    }


    public void run(Blob blob){
        var ip = 0;
        var callstack = new ArrayList<BlobInvocation>();

        while (globals.size() < p.getGlobalCount())
            globals.add(null);

        //top level blob, nema lokalnih prom, ni upval
        callstack.add(new BlobInvocation(blob));

        //vm loop
        for(;;){
            var frame = callstack.getLast();
            var stack = frame.getOperandStack();
            var code = frame.getBlob().code();
            var constants = frame.getBlob().constantTable();
            var upvalues = frame.getUpvalues();
            var locals = frame.getLocals();

            var instruction = code.get(ip++);
            var operation = instruction.getOpcode();

            switch (operation) {

                case ADD, SUB -> {
                    var rhs = ((Value.Number) stack.getLast()).number();
                    stack.removeLast();

                    var lhs = ((Value.Number) stack.getLast()).number();
                    stack.removeLast();

                    stack.add(new Value.Number(switch (operation){
                        case ADD -> lhs + rhs;
                        case SUB -> lhs - rhs;
                        default -> throw new IllegalArgumentException("Unexpected value: " + operation);
                    }));
                }

                case GET_GLOBAL -> stack.add(globals.get(instruction.getArg1()));

                case SET_GLOBAL -> {
                    globals.set(instruction.getArg1(), stack.getLast());
                    stack.removeLast();
                }

                case GET_LOCAL -> stack.add(locals[instruction.getArg1()]);
                case SET_LOCAL -> {
                    locals[instruction.getArg1()] = stack.getLast();
                    stack.removeLast();
                }

                case GET_UPVALUE -> stack.add(upvalues[instruction.getArg1()]);
                case SET_UPVALUE -> {
                    upvalues[instruction.getArg1()] = stack.getLast();
                    stack.removeLast();
                }

                case GET_INDEX -> {
                    var index = ((Value.Number)stack.getLast()).number();
                    stack.removeLast();

                    var array = ((Value.Array)stack.getLast()).elements();

                    stack.removeLast();
                    stack.add(array.get(index));
                }
                case PUSH_ARRAY -> {
                    var count = instruction.getArg1();

                    var elements = new ArrayList<>(stack.subList(stack.size() - count, stack.size()));

                    for (int i = 0; i < count; i++)
                        stack.removeLast();
                    stack.add(new Value.Array(elements));
                }

                case PUSHI -> {
                    var constant = constants.get(instruction.getArg1());

                    var type = constant.type();

                    switch (type) {
                        case STRING -> stack.add(new Value.Str((String) constant.value()));
                        case INT -> stack.add(new Value.Number((int) constant.value()));
                        case CHAR -> stack.add(new Value.Char((char) constant.value()));
                        case BOOL -> stack.add(new Value.Bool((boolean) constant.value()));
                        default -> throw new IllegalArgumentException("Unexpected value: " + type);
                    }

                }

                case PRINT -> {
                    var val = stack.getLast();
                    stack.removeLast();
                    val.print(System.out);
                    System.out.println();
                }

                case RETURN, RETURN_VOID -> {
                    final var retVoid = operation == RETURN_VOID;

                    final var retval = retVoid ? null : stack.getLast();
                    ip = callstack.getLast().getPrevIp();
                    callstack.removeLast();

                    callstack.getLast().getOperandStack().add(retval);
                }

                case PUSH_FUNC -> {
                    var fn = p.getFunction(instruction.getArg1());
                    var um = fn.getUpvalueMap();
                    var newUpvalues = new Value[um.length];
                    for (int u = 0; u < newUpvalues.length; u++)
                        newUpvalues[u] =
                                (switch (um[u].loc()) {
                                    case UPVALUE -> upvalues;
                                    case LOCAL -> locals;
                                })[um[u].slot()];
                    stack.add(new Value.FunctionValue(fn.getCode(),
                            newUpvalues,
                            fn.getLocalCount()));
                }
                case CALL -> {
                    final var aty = instruction.getArg1();
                    if (stack.size() < aty + 1) {
                        throw new IllegalStateException(
                                "Not enough values on the stack for CALL. Expected: " + (aty + 1) + ", but got: " + stack.size());
                    }
                    final var operands = stack.subList(stack.size() - aty - 1,
                            stack.size());

                    final var closure = ((Value.FunctionValue) operands.getFirst());

                    final var newLocals = new Value[closure.localCount()];
                    for (int i = 1; i < operands.size(); i++)
                        newLocals[i - 1] = operands.get(i);

                    final var invoc = new BlobInvocation(closure.code(), closure.upvalues(), newLocals, ip);
                    callstack.add(invoc);
                    ip = 0;
                    for (int i = 0; i < aty + 1; i++)
                        stack.removeLast();
                }

                case POP -> {
                    if (stack.isEmpty()) {
                        throw new IllegalStateException("POP attempted on an empty stack. Check your generated code.");
                    }
                    stack.removeLast();
                }


                case PUSH_TRUE -> {
                    stack.add(new Value.Bool(TRUE));
                }
                case PUSH_FALSE -> {
                    stack.add(new Value.Bool(FALSE));
                }

                case JUMP -> {
                    ip = jump(instruction, ip);
                }
                case JUMP_TRUE -> {
                    if (stack.getLast() instanceof Value.Bool boolVal) {
                        if(boolVal.value() == TRUE)
                            ip = jump(instruction, ip);
                    }
                }
                case JUMP_FALSE -> {
                    if (stack.getLast() instanceof Value.Bool boolVal) {
                        if(boolVal.value() == FALSE)
                            ip = jump(instruction, ip);
                    }
                }

                case EQUAL -> binaryOPNum(stack, Operation.IS_EQUAL);
                case NOT_EQUAL -> binaryOPNum(stack, Operation.NOT_EQUAL_TO);
                case GREATER_THAN -> binaryOPNum(stack, Operation.GREATER_THAN);
                case GREATER_EQUAL -> binaryOPNum(stack, Operation.GREATER_EQ);
                case LESS_THAN -> binaryOPNum(stack, Operation.LESS_THAN);
                case LESS_EQUAL -> binaryOPNum(stack, Operation.LESS_EQ);

                case AND -> binaryOPBool(stack, Operation.AND);
                case OR -> binaryOPBool(stack, Operation.OR);
                case NOT -> {
                    var value = stack.getLast();

                    if (value instanceof Value.Bool boolVal) {
                        var res = boolVal.value()==TRUE ? FALSE : TRUE;
                        stack.removeLast();
                        stack.add(new Value.Bool(res));
                    }
                }

                case SCAN -> {
                    Scanner scanner = new Scanner(System.in);
                    System.out.print("Input: ");
                    String input = scanner.nextLine();


                    Value newValue;
                    var variableIndex = instruction.getArg1();
                    if (locals != null && variableIndex < locals.length) {

                        if (locals[variableIndex] instanceof Value.Number) {
                            newValue = new Value.Number(Integer.parseInt(input));
                        }else if (locals[variableIndex] instanceof Value.Char) {
                            newValue = new Value.Char(input.charAt(0));
                        }else if (locals[variableIndex] instanceof Value.Str) {
                            newValue = new Value.Str(input);
                        }else if (locals[variableIndex] instanceof Value.Bool) {
                            newValue = new Value.Bool(Boolean.parseBoolean(input));
                        }else {
                            throw new IllegalStateException("Unsupported type in locals for SCAN");
                        }

                        locals[variableIndex] = newValue;
                    } else if (variableIndex < globals.size()) {
                        Value currentValue = globals.get(variableIndex);
                        if (currentValue instanceof Value.Number) {
                            newValue = new Value.Number(Integer.parseInt(input));
                        } else if (currentValue instanceof Value.Bool) {
                            newValue = new Value.Bool(Boolean.parseBoolean(input));
                        } else if (currentValue instanceof Value.Char) {
                            newValue = new Value.Char(input.charAt(0));
                        } else if (currentValue instanceof Value.Str) {
                            newValue = new Value.Str(input);
                        } else {
                            throw new IllegalStateException("Unsupported type in globals for SCAN");
                        }
                        globals.set(variableIndex, newValue);
                    } else {
                        throw new IllegalStateException("Invalid variable index for SCAN: " + variableIndex);
                    }
                }

                case EXIT -> {
                    assert callstack.size() == 1;
                    assert ip == code.size();
                    return;
                }

                default -> throw new IllegalStateException("Unknown operation: " + operation);
            }

        }
    }
}
