package org.example.poskok;

import org.example.poskok.ast.*;
import org.example.poskok.ast.expressions.*;
import org.example.poskok.ast.statements.*;
import org.example.poskok.ast.types.*;

import java.util.ArrayList;
import java.util.List;

public class Typecheck {

    private Poskok p;
    private FunctionStatement currentFunction;

    private static List<FunctionStatement> functions = new ArrayList<>();

    public Typecheck(Poskok p) {
        this.p = p;
    }

    public void typecheck(StatementList statementList){
        statementList.getStatements().forEach(this::typecheck);
    }

    public void typecheck(Statement statement){
        switch (statement){
            case ForStatement forStatement ->{
                //prvi deo for petlje mora biti inicijalizacija ili deklaracija, u suprotnom greska
                Tree initialization = forStatement.getInitialization();
                if (initialization instanceof DeclarationStatement declaration) {
                    typecheck(declaration);
                } else if (initialization instanceof AssignExpression expression) {
                    typecheck(expression);
                } else if (initialization != null) {
                    p.error(forStatement.getLocation(),
                            "Invalid initialization statement in for loop");
                }
                //condition mora biti Bool
                Expr condition = forStatement.getCondition();
                if (condition != null) {
                    condition = typecheck(condition);
                    if (!(condition.getResultType() instanceof BoolType)) {
                        p.error(condition.getLocation(),
                                "Condition in for loop must be of type 'boolean', but found: %s",
                                condition.getResultType().userReadableName());
                    }
                }

                //proveravamo body i update
                Expr update = forStatement.getUpdate();
                if (update != null) {
                    typecheck(update);
                }

                StatementList body = forStatement.getBody();
                if (body != null) {
                    body.getStatements().forEach(this::typecheck);
                }
            }
            case FunctionStatement functionStatement ->{
                //old function mi je "starija funkcija" da ako imam ugnjezdenu funkciju mogu da se vratim na gornju
                FunctionStatement oldFunctionStatement = currentFunction;
                functions.add(functionStatement);
                try {
                    currentFunction = functionStatement;

                    if (functionStatement.getBody() != null) {
                        functionStatement.getBody().getStatements().forEach(this::typecheck);
                    }
                } finally {
                    currentFunction = oldFunctionStatement;
                }
            }
            case DeclarationStatement declarationStatement ->{

                if (declarationStatement.getValue() != null) {
                    var newValue = typecheck(declarationStatement.getValue());


                    if (newValue.getResultType() == null) {
                        break;
                    }
                    if (newValue.getResultType() instanceof ArrayType arrayType) {
                        if (!arrayType.getElementType().equals(declarationStatement.getType())) {
                            p.error(declarationStatement.getLocation(),
                                    "Type mismatch in array declaration. Expected: '%s', but found: '%s'.",
                                    declarationStatement.getType().userReadableName(),
                                    arrayType.getElementType().userReadableName());
                        }
                    } else {
                        if (!newValue.getResultType().isCompatibleWIth(declarationStatement.getType())) {
                            p.error(declarationStatement.getLocation(),
                                    "Type mismatch in declaration. Expected: '%s', but found: '%s'.",
                                    declarationStatement.getType().userReadableName(),
                                    newValue.getResultType().userReadableName());
                        }
                    }

                    declarationStatement.setValue(newValue);
                    declarationStatement.setType(newValue.getResultType());
                }
            }
            case IfStatement ifStatement ->{

                //uslov mora biti bool
                Expr condition = typecheck(ifStatement.getCondition());
                if (!(condition.getResultType() instanceof BoolType)) {
                    p.error(ifStatement.getCondition().getLocation(),
                            "if statement condition must be of type 'boolean', but found: %s",
                            condition.getResultType().userReadableName());
                }
                ifStatement.setCondition(condition);

                // Provera then grane
                if (ifStatement.getThenStatements() != null) {
                    ifStatement.getThenStatements().getStatements().forEach(this::typecheck);
                }

                // Provera else grane
                if (ifStatement.getElseStatements() != null) {
                    ifStatement.getElseStatements().getStatements().forEach(this::typecheck);
                }
            }
            case PrintStatement printStatement ->{
                printStatement.getArgs().forEach(this::typecheck);
            }
            case ReturnStatement returnStatement ->{
                var currFunName = currentFunction.getName();
                var returnType = (Type) currentFunction.getReturnType();
                var needsReturn = !(returnType instanceof VoidType);
                var hasReturn = returnStatement.getValue() != null;

                //provera da li nismo stavili return tamo gde ne treba
                if (needsReturn && !hasReturn)
                    p.error(currentFunction.getLocation(),
                            "function '%s' needs a return value, but none was given",
                            currFunName);
                else if (!needsReturn && hasReturn) // ako stavimo return na void funkciju
                    p.error(returnStatement.getValue().getLocation(),
                            "function '%s' does not return a value, but one was given",
                            currFunName);

                if (hasReturn && needsReturn)
                    returnStatement.setValue(typecheck(returnStatement.getValue()));
            }
            case ScanStatement scanStatement ->{
                Type variableType = scanStatement.getVariableType();
                //provera samo da li nam je unesen tip valid
                if (!(variableType instanceof NumberType ||
                        variableType instanceof StringType ||
                        variableType instanceof BoolType ||
                        variableType instanceof CharType)) {
                    p.error(scanStatement.getLocation(),
                            "variable '%s' has unsupported type '%s' for 'scan' statement",
                            scanStatement.getDeclaration(),
                            variableType.userReadableName());
                }
            }
            case WhileStatement whileStatement ->{
                //condition mora biti bool
                Expr condition = typecheck(whileStatement.getCondition());
                if (!(condition.getResultType() instanceof BoolType)) {
                    p.error(whileStatement.getCondition().getLocation(),
                            "if statement condition must be of type 'boolean', but found: %s",
                            condition.getResultType().userReadableName());
                }
                whileStatement.setCondition(condition);

                //radimo typecheck za ceo body
                if (whileStatement.getBody() != null) {
                    whileStatement.getBody().getStatements().forEach(this::typecheck);
                }
            }
            case ExprStatement exprStatement ->{
                exprStatement.setExpr(typecheck(exprStatement.getExpr()));
            }

            default -> throw new IllegalArgumentException("Unsupported statement type: " + statement.getClass().getName());
        }
    }

    private Expr typecheck(Expr expr){

        switch (expr) {
            case ArrayAccessExpression arrayAccessExpression -> {

                //niz mora biti array type
                VariableExpression array = arrayAccessExpression.getArrayName();
                typecheck(array);
                if (!(array.getResultType() instanceof ArrayType)) {
                    p.error(arrayAccessExpression.getLocation(),
                            "Accessed variable must be of type 'array', but found: %s",
                            array.getResultType().userReadableName());
                }

                //index mora biti broj
                Expr index = arrayAccessExpression.getIndex();
                typecheck(index);
                if (!(index.getResultType() instanceof NumberType)) {
                    p.error(index.getLocation(),
                            "Array index must be of type 'number', but found: %s",
                            index.getResultType().userReadableName());
                }

                arrayAccessExpression.setResultType(((ArrayType) array.getResultType()).getElementType());
            }
            case ArrayLiteralExpression arrayLiteralExpression -> {
                List<Expr> values = new ArrayList<>(arrayLiteralExpression.getValues());

                // Proveravamo i typecheckujemo sve elemente niza
                values.replaceAll(this::typecheck);

                // Ako je niz prazan, eh, neka bude broj. stagod.
                if (values.isEmpty()) {
                    arrayLiteralExpression.setResultType(p.arrayOfTypes(p.getNumberType()));
                    return arrayLiteralExpression;
                }

                // Određujemo očekivani tip na osnovu prvog elementa
                Type expectedType = values.getFirst().getResultType();

                // Proveravamo da li svi elementi imaju isti tip koristeći `instanceof`
                for (Expr value : values) {
                    if (!expectedType.getClass().isInstance(value.getResultType())) {
                        p.error(value.getLocation(),
                                "Array contains mixed types. Expected: '%s', but found: '%s'.",
                                expectedType.userReadableName(),
                                value.getResultType().userReadableName());
                    }
                }

                // Postavljamo tip niza
                arrayLiteralExpression.setResultType(p.arrayOfTypes(expectedType));
                return arrayLiteralExpression;
            }
            case AssignExpression assignExpression -> {
                //proveravamo levu stranu =
                Expr variable = typecheck(assignExpression.getVariable());
                if (!(variable instanceof VariableExpression)) {
                    p.error(variable.getLocation(),
                            "Left-hand side of assignment must be a variable, but found: %s",
                            variable.getClass().getSimpleName());
                }
                else {
                    //provera desne strane
                    Expr value = typecheck(assignExpression.getValue());
                    assignExpression.setValue(value);

                    //provera da li se tipovi poklapaju
                    Type variableType = variable.getResultType();
                    Type valueType = value.getResultType();
                    if (!variableType.isCompatibleWIth(valueType)) {
                        p.error(assignExpression.getLocation(),
                                "Type mismatch in assignment: variable '%s' is of type '%s', but assigned value is of type '%s'",
                                ((VariableExpression) variable).getVariable().getName(),
                                variableType.userReadableName(),
                                valueType.userReadableName());
                    }

                    //rezultat dodele je tip leve strane
                    assignExpression.setResultType(variableType);
                }

                return assignExpression;
            }
            case BinaryExpression binaryExpression -> {
                // Proveravamo leve i desne operande
                Expr left = typecheck(binaryExpression.getLeft());
                Expr right = typecheck(binaryExpression.getRight());

                binaryExpression.setLeft(left);
                binaryExpression.setRight(right);

                switch (binaryExpression.getOperation()) {
                    case ADD, SUB -> {
                        //Brojevi
                        tryAndConvert(p.getNumberType(), left);
                        tryAndConvert(p.getNumberType(), right);

                        binaryExpression.setResultType(p.getNumberType());
                    }
                    case GREATER_THAN, GREATER_EQ, LESS_THAN, LESS_EQ, IS_EQUAL, NOT_EQUAL_TO ->{
                        tryAndConvert(p.getNumberType(), left);
                        tryAndConvert(p.getNumberType(), right);

                        binaryExpression.setResultType(p.getBoolType());
                    }
                    case AND, OR -> {
                        //BOOL
                        tryAndConvert(p.getBoolType(), left);
                        tryAndConvert(p.getBoolType(), right);
                        binaryExpression.setResultType(p.getBoolType());
                    }
                    default ->
                            throw new IllegalArgumentException("Unsupported binary operator: " + binaryExpression.getOperation());
                }

                return binaryExpression;
            }
            case BoolLiteralExpression boolLiteralExpression -> {
                boolLiteralExpression.setResultType(p.getBoolType());
                return boolLiteralExpression;
            }
            case CharLiteralExpression charLiteralExpression -> {
                charLiteralExpression.setResultType(p.getCharType());
                return charLiteralExpression;
            }
            case IntLiteralExpression intLiteralExpression -> {
                intLiteralExpression.setResultType(p.getNumberType());
                return intLiteralExpression;
            }
            case StringLiteralExpression stringLiteralExpression -> {
                stringLiteralExpression.setResultType(p.getStringType());
                return stringLiteralExpression;
            }
            case UnaryExpression unaryExpression -> {
                //proveravamo operand
                Expr operand = typecheck(unaryExpression.getExpression());
                unaryExpression.setExpression(operand);

                if (unaryExpression.getOperation() == Operation.NOT) {
                    //operand mora biti bool type
                    if (!(operand.getResultType() instanceof BoolType)) {
                        p.error(unaryExpression.getLocation(),
                                "Unary operator '~' requires a boolean operand, but found: %s",
                                operand.getResultType().userReadableName());
                    }
                    //postavljamo da je expression booltype
                    unaryExpression.setResultType(p.getBoolType());
                } else {
                    //ako operator nije ~ izbacujemo gresku
                    throw new IllegalArgumentException("Unsupported unary operator: " + unaryExpression.getOperation());
                }

                return unaryExpression;
            }
            case FunctionCallExpression functionCallExpression -> {
                // Get the function name and arguments
                DeclarationStatement functionName = functionCallExpression.getFunctionDeclaration();
                List<Type> argumentTypes = new ArrayList<>();

                // Collect the argument types from the expression
                for (Expr arg : functionCallExpression.getArguments()) {
                    typecheck(arg);
                    argumentTypes.add(arg.getResultType()); // Assuming each argument is already typechecked
                }


                // Look up the function in the symbol table or function registry
                FunctionType function = getFunction(functionName.getName(), argumentTypes);
                if (function == null) {
                    // Function not found, report an error
                    p.error(functionCallExpression.getLocation(),
                            "Function '%s' with arguments %s not found.",
                            functionName, argumentTypes.stream().map(Type::userReadableName).toList()
                    );
                    return functionCallExpression;
                }
                // Function found, set the result type to the return type of the function
                functionCallExpression.setResultType(function.getReturnType());

                // Validate the number of arguments (can be redundant if `getFunction` already checks this).
                final var expectedArgCount = function.getArgumentTypes().size();
                final var argCount = functionCallExpression.getArguments().size();
                if (argCount != expectedArgCount) {
                    p.error(expr.getLocation(),
                            "Trying to call function '%s' with %d arguments, but expected %d.",
                            functionName, argCount, expectedArgCount);
                    return functionCallExpression;
                }

                // Type-check and convert each argument against the corresponding parameter type
                for (int i = 0; i < argCount; i++) {
                    Type paramType = function.getArgumentTypes().get(i); // Expected type for this argument
                    Expr arg = functionCallExpression.getArguments().get(i); // Actual argument in the call

                    // Try to convert the argument to the expected type
                    tryAndConvert(paramType, arg); // This will throw an error if conversion fails
                }
                return functionCallExpression;
            }
            case VariableExpression variableExpression -> {
                variableExpression.setResultType(variableExpression.getVariable().getType());
                return variableExpression;
            }

            default -> throw new IllegalArgumentException("Unsupported expression type: " + expr);
        }

        return expr;
    }


    public FunctionType getFunction(String name, List<Type> argumentTypes) {
        //prolazimo kroz sve fje
        for (FunctionStatement func : functions) {
            // proveravamo da li funkcija postoji
            if (func.getName().equals(name)) {
                // uizimamo tipove svih parametara
                List<Type> funcParamsTypes = new ArrayList<>();
                for (Parameter param : func.getParameters().getParameters()) {
                    funcParamsTypes.add(param.getType());
                }

                // poredimo da li se poklapaju tipovi argumenata
                if (funcParamsTypes.equals(argumentTypes)) {
                    return new FunctionType(func.getReturnType(), funcParamsTypes);
                }else{
                    p.error(func.getLocation(),"Function expects arguments: %s, but got %s",
                            argumentTypes.stream().map(Type::userReadableName).toList(),
                            funcParamsTypes.stream().map(Type::userReadableName).toList());
                }
            }
        }
        return null;
    }

    private Expr tryAndConvert(Type expectedType, Expr expr) {
        // Try to convert the expression to the expected type
        if (expr.getResultType().equals(expectedType)) {
            return expr;
        } else {
            // If conversion isn't possible, report an error
            p.error(expr.getLocation(),
                    "Cannot convert expression of type '%s' to expected type '%s'.",
                    expr.getResultType().userReadableName(), expectedType.userReadableName());
            return expr;
        }
    }
}
