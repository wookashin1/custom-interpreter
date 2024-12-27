package org.example.poskok.ast;

import org.antlr.v4.runtime.ParserRuleContext;
import org.antlr.v4.runtime.Token;
import org.antlr.v4.runtime.tree.AbstractParseTreeVisitor;
import org.antlr.v4.runtime.tree.ParseTree;
import org.antlr.v4.runtime.tree.TerminalNode;
import org.example.poskok.Poskok;
import org.example.poskok.ast.expressions.*;
import org.example.poskok.ast.statements.*;
import poskok.parser.PoskokParser;
import poskok.parser.PoskokVisitor;

import java.util.*;
import java.util.stream.Collectors;

public class CSTtoASTConverter extends AbstractParseTreeVisitor<Tree> implements PoskokVisitor<Tree> {

    private Poskok p;

    //za globalne promenljive
    public CSTtoASTConverter(Poskok poskok) {
        this.p = poskok;
        openBlock();
    }

    @Override
    public Tree visitStart(PoskokParser.StartContext ctx) {
        var stmts = ctx.statement()
                .stream()
                .map(this::visit)
                .map(x -> (Statement) x)
                .toList();
        return new StatementList(getLocation(ctx), stmts);
    }

    private List<Map<String, DeclarationStatement>> environments = new ArrayList<>();

    private void openBlock(){environments.add(new HashMap<>());}

    private void closeBlock(){environments.removeLast();}

    //pushujemo sve deklaracije - ne sme da se desi int x; pa onda String x
    private void pushDeclaration(String name, DeclarationStatement decl){
        var oldDecl = environments.getLast().put(name, decl);
        if(oldDecl != null){
            p.error(decl.getLocation(), "Variable '%s' is already declared in this scope.", name);
        }
    }

    //gledamo da li je za neki expression promenljiva prethodno deklarisana
    private Optional<DeclarationStatement> lookup(Location loc, String name) {

        for (var block : environments.reversed()) {
            var decl = block.get(name);

            if (decl != null) {
                return Optional.of(decl);
            }
        }
        p.error(loc, "failed to find variable '%s' in current scope", name);
        return Optional.empty();
    }

    @Override
    public Tree visitBlock(PoskokParser.BlockContext ctx) {
        openBlock();

        var stmts = ctx.statement()
                .stream()
                .map(this::visit)
                .map(x -> (Statement) x)
                .collect(Collectors.toCollection(ArrayList::new));

        closeBlock();
        return new StatementList(getLocation(ctx), stmts);
    }


    @Override
    public Tree visitStatement(PoskokParser.StatementContext ctx) {
        var substatement = visit(ctx.getChild(0));
        if (substatement instanceof Expr e) {
            substatement = new ExprStatement(e.getLocation(), e);
        }
        return (Statement) substatement;
    }

    private Type convertType(PoskokParser.TypeContext ctx) {
        if (ctx instanceof PoskokParser.ArrayTypeContext) {
            // Pretpostavljamo da ArrayType ima podršku za određeni tip elemenata
            Type elementType = convertType(((PoskokParser.ArrayTypeContext) ctx).type());
            return new ArrayType(elementType);
        } else if (ctx instanceof PoskokParser.IntTypeContext) {
            return p.getNumberType();
        } else if (ctx instanceof PoskokParser.StringTypeContext) {
            return p.getStringType();
        } else if (ctx instanceof PoskokParser.BooleanTypeContext) {
            return p.getBoolType();
        } else if (ctx instanceof PoskokParser.CharTypeContext) {
            return p.getCharType();
        } else if (ctx instanceof PoskokParser.VoidTypeContext) {
            return p.getVoidType();
        }else {
            throw new AssertionError("Unknown type: " + ctx.getText());
        }
    }

    @Override
    public Tree visitDeclaration(PoskokParser.DeclarationContext ctx) {
        String name = ctx.ID().getText();
        Expr value = ctx.expression() != null ? (Expr) visit(ctx.expression()) : null;
        Type type = (Type) convertType(ctx.type());
        var decl = new DeclarationStatement(getLocation(ctx), name, value, type);

        pushDeclaration(name, decl);

        return decl;
    }

    @Override
    public Tree visitPrintStatement(PoskokParser.PrintStatementContext ctx) {
        var args = ctx.expression()
                .stream()
                .map(this::visit)
                .map(x -> (Expr) x)
                .toList();
        return new PrintStatement(getLocation(ctx), args);
    }

    @Override
    public Tree visitScanStatement(PoskokParser.ScanStatementContext ctx) {
        String identifier = ctx.ID().getText();
        Location location = getLocation(ctx);

        var declarationOpt = lookup(location, identifier);
        if (declarationOpt.isEmpty()) {
            throw new RuntimeException("Variable '%s' is not declared before scan statement.".formatted(identifier));
        }

        // Dohvati deklaraciju i njen tip
        var declaration = declarationOpt.get();
        Type variableType = declaration.getType();
        return new ScanStatement(location, identifier, variableType);
    }

    @Override
    public Tree visitIfStatement(PoskokParser.IfStatementContext ctx) {
        Expr condition = (Expr) visit(ctx.expression());


        List<Statement> elseStatements = new ArrayList<>();

        openBlock();

        List<Statement> thenStatements = ctx.block(0).statement()
                .stream()
                .map(this::visit)
                .map(x -> (Statement) x)
                .toList();

        closeBlock();

        if(ctx.block(1) != null){
            openBlock();

            elseStatements = ctx.block(1).statement()
                    .stream()
                    .map(this::visit)
                    .map(x -> (Statement) x)
                    .toList();

            closeBlock();
        }else{
            elseStatements = List.of();
        }
        return new IfStatement(getLocation(ctx), condition, thenStatements, elseStatements);
    }

    @Override
    public Tree visitWhileStatement(PoskokParser.WhileStatementContext ctx) {
        Expr condition = (Expr) visit(ctx.expression());

        openBlock();

        List<Statement> body = ctx.block().statement()
                .stream()
                .map(stmt -> (Statement) visit(stmt))
                .toList();

        closeBlock();
        return new WhileStatement(getLocation(ctx), condition, body);
    }

    @Override
    public Tree visitForStatement(PoskokParser.ForStatementContext ctx) {
        Tree initialization = null;
        if (ctx.declaration() != null) {
            initialization = (Tree) visit(ctx.declaration());
        } else if (ctx.assignment_expr() != null) {
            initialization = (Tree) visit(ctx.assignment_expr());
        }

        Expr condition = null;
        if (ctx.logical_expr() != null) {
            condition = (Expr) visit(ctx.logical_expr());
        }

        Expr update = null;
        if (ctx.expression() != null) {
            update = (Expr) visit(ctx.expression());
        }

        openBlock();

        List<Statement> body = ctx.block().statement().stream()
                .map(stmt -> (Statement) visit(stmt))
                .toList();

        closeBlock();

        return new ForStatement(getLocation(ctx), initialization, condition, update, body);

    }

    @Override
    public Tree visitFunctionStatement(PoskokParser.FunctionStatementContext ctx) {
        String name = ctx.ID().getText();

        Type returnType = convertType(ctx.type());
        ParamsList parameters = ctx.paramList() != null
                ? (ParamsList) visit(ctx.paramList())
                : new ParamsList(getLocation(ctx), List.of());

        List<Statement> body;
        if (ctx.block() != null) {
            openBlock();

            body = ctx.block().statement()
                    .stream()
                    .map(stmt -> (Statement) visit(stmt))
                    .toList();

            closeBlock();
        } else {
            body = List.of();
        }

        var funDeclaration = new FunctionStatement(getLocation(ctx), name, parameters, body, returnType);

        pushDeclaration(name, funDeclaration);

        return funDeclaration;
    }

    @Override
    public Tree visitFunctionCallExpression(PoskokParser.FunctionCallExpressionContext ctx) {
        String functionName = ctx.ID().getText();
        Location location = getLocation(ctx);

        //trazimo deklaraciju fje sa lookup
        var declaration = lookup(location, functionName);


        if (declaration.isEmpty() || !(declaration.get() instanceof FunctionStatement function)) {
            p.error(location, "Function '%s' is not defined or is not callable.", functionName);
            return new FunctionCallExpression(location, functionName, List.of());
        }

        //ako funkcija postoji:
        List<Expr> args = ctx.expression() == null
                ? List.of()
                : ctx.expression().stream()
                .map(this::visit)
                .map(x -> (Expr) x)
                .toList();


        //proveravamo broj argumenata
        if (function.getParameters().getParameters().size() != args.size()) {
            p.error(location,
                    "Function '%s' expects %d arguments, but %d were provided.",
                    functionName, function.getParameters().getParameters().size(), args.size());
        }

        return new FunctionCallExpression(location, functionName, args);
    }

    @Override
    public Tree visitParamList(PoskokParser.ParamListContext ctx) {
        List<Parameter> parameters = new ArrayList<>();

        for (int i = 0; i < ctx.ID().size(); i++) {
            Type type = convertType(ctx.type(i));
            String name = ctx.ID(i).getText();
            parameters.add(new Parameter(type, name));
        }

        return new ParamsList(getLocation(ctx), parameters);
    }

    @Override
    public Tree visitReturnStmt(PoskokParser.ReturnStmtContext ctx) {
        Expr returnValue = ctx.expression() != null ? (Expr) visit(ctx.expression()) : null;
        return new ReturnStatement(getLocation(ctx), returnValue);
    }

    @Override
    public Tree visitExpression(PoskokParser.ExpressionContext ctx) {
        if (ctx.assignment_expr() != null) {
            return visit(ctx.assignment_expr());
        } else if (ctx.logical_expr() != null) {
            return visit(ctx.logical_expr());
        }
        return null;
    }

    @Override
    public Tree visitAssignment_expr(PoskokParser.Assignment_exprContext ctx) {
        // Dohvatanje imena promenljive i njene lokacije
        String variableName = ctx.ID().getText();
        Location location = getLocation(ctx.ID().getSymbol());

        // Pronađi deklaraciju promenljive
        var declaration = lookup(location, variableName);

        if (declaration.isEmpty()) {
            p.error(location, "Variable '%s' is not declared.", variableName);
            return null; // Zaustavljamo dalju obradu jer promenljiva nije deklarisana
        }

        // Dobijanje tipa promenljive iz deklaracije
        Type variableType = declaration.get().getType();

        // Kreiranje VariableExpression sa odgovarajućim tipom
        VariableExpression variable = new VariableExpression(location, variableName, variableType);

        Expr value = (Expr) visit(ctx.expression());

        // Vraćanje izraza dodele
        return new AssignExpression(getLocation(ctx), variable, value);
    }

    @Override
    public Tree visitLogical_expr(PoskokParser.Logical_exprContext ctx) {
        Expr left = (Expr) visit(ctx.and_expr(0));
        for (int i = 1; i < ctx.and_expr().size(); i++) {
            Expr right = (Expr) visit(ctx.and_expr(i));
            left = new BinaryExpression(getLocation(ctx), Operation.OR, left, right);
        }

        return left;
    }

    @Override
    public Tree visitAnd_expr(PoskokParser.And_exprContext ctx) {
        Expr left = (Expr) visit(ctx.not_expr(0));

        for (int i = 1; i < ctx.not_expr().size(); i++) {
            Expr right = (Expr) visit(ctx.not_expr(i));
            left = new BinaryExpression(getLocation(ctx), Operation.AND, left, right);
        }

        return left;
    }

    @Override
    public Tree visitNot_expr(PoskokParser.Not_exprContext ctx) {
        Expr e = (Expr) visit(ctx.relation_expr());
        if (ctx.NOT() != null) {
            e =  new UnaryExpression(getLocation(ctx.NOT().getSymbol()), Operation.NOT, e);
        }
        return e;
    }

    @Override
    public Tree visitRelation_expr(PoskokParser.Relation_exprContext ctx) {
        Expr left = (Expr) visit(ctx.addition_expr(0));
        for (int i = 1; i < ctx.addition_expr().size(); i++) {
            Expr right = (Expr) visit(ctx.addition_expr(i));
            String operator = ctx.getChild(2 * i - 1).getText();

            Operation operation = switch (operator) {
                case "<" -> Operation.LESS_THAN;
                case ">" -> Operation.GREATER_THAN;
                case "<=" -> Operation.LESS_EQ;
                case ">=" -> Operation.GREATER_EQ;
                case "==" -> Operation.IS_EQUAL;
                case "~=" -> Operation.NOT_EQUAL_TO;
                default -> throw new IllegalArgumentException("Unknown relational operator: " + operator);
            };

            left = new BinaryExpression(getLocation(ctx), operation, left, right);
        }

        return left;

    }

    @Override
    public Tree visitAddition_expr(PoskokParser.Addition_exprContext ctx) {
        if (ctx.addition_expr() == null) {
            return visit(ctx.atom());
        }

        Expr right = (Expr) visit(ctx.addition_expr());
        Expr left = (Expr) visit(ctx.atom());
        Operation operation = ctx.PLUS() != null ? Operation.ADD : Operation.SUB;

        return new BinaryExpression(getLocation(ctx), operation, left, right);

    }

    @Override
    public Tree visitAtom(PoskokParser.AtomContext ctx) {

        if (ctx.INT_CONST() != null) {
            return new IntLiteralExpression(getLocation(ctx), Integer.parseInt(ctx.INT_CONST().getText()));
        } else if (ctx.ID() != null) {

            String variableName = ctx.ID().getText();
            Location location = getLocation(ctx);
            // Provera deklaracije pomoću `lookup`
            var declaration = lookup(getLocation(ctx), variableName);
            if (declaration.isEmpty()) {
                p.error(getLocation(ctx), "Variable '%s' is not declared.", variableName);
                return null;
            }

            Type variableType = declaration.get().getType();

            // Kreiraj i vrati VariableExpression sa odgovarajućim tipom
            return new VariableExpression(location, variableName, variableType);
        } else if (ctx.BOOL_CONST() != null) {
            boolean value = ctx.BOOL_CONST().getText().equals("true");
            return new BoolLiteralExpression(getLocation(ctx), value);
        } else if (ctx.CHAR_CONST() != null) {
            return new CharLiteralExpression(getLocation(ctx), ctx.CHAR_CONST().getText().charAt(1)); // Uklanja navodnike
        } else if (ctx.STRING_CONST() != null) {
            return new StringLiteralExpression(getLocation(ctx), ctx.STRING_CONST().getText());
        } else if (ctx.array_access() != null) {
            return visitArray_access(ctx.array_access());
        } else if (ctx.array_literal() != null) {
            return visitArray_literal(ctx.array_literal());
        }else if (ctx.functionCallExpression() != null) {
            return visit(ctx.functionCallExpression());
        } else if (ctx.expression() != null) {
            return visit(ctx.expression());
        }
        return null;
    }

    @Override
    public Tree visitArray_access(PoskokParser.Array_accessContext ctx) {
        // Dohvatanje imena niza i njegove lokacije
        String arrayName = ctx.ID().getText();
        Location location = getLocation(ctx.ID().getSymbol());

        // Proveri da li je niz deklarisan
        Optional<DeclarationStatement> declaration = lookup(location, arrayName);

        if (declaration.isEmpty()) {
            p.error(location, "Array '%s' is not declared.", arrayName);
            return null; // Zaustavljamo dalju obradu jer niz nije deklarisan
        }

        // Proveri da li je deklarisani tip zapravo niz
        Type arrayType = declaration.get().getType();
        if (!(arrayType instanceof ArrayType)) {
            p.error(location, "Variable '%s' is not an array, but accessed as one.", arrayName);
            return null;
        }

        // Dohvati tip elemenata niza
        Type elementType = ((ArrayType) arrayType).getElementType();

        // Kreiraj VariableExpression za niz i postavi njegov tip
        VariableExpression arrayExpression = new VariableExpression(location, arrayName, elementType);
        arrayExpression.setResultType(arrayType);

        // Poseti izraz za indeks i proveri njegov tip
        Expr index = (Expr) visit(ctx.expression());
        if (!(index.getResultType() instanceof NumberType)) {
            p.error(index.getLocation(),
                    "Array index must be of type 'number', but found: %s.",
                    index.getResultType().userReadableName());
        }

        // Kreiraj i vrati ArrayAccessExpression
        return new ArrayAccessExpression(getLocation(ctx), arrayExpression, index);
    }

    @Override
    public Tree visitArray_literal(PoskokParser.Array_literalContext ctx) {
        var location = getLocation(ctx);

        List<Expr> elements = ctx.expression().isEmpty() ?
                List.of() :
                ctx.expression().stream()
                .map(expr -> (Expr) visit(expr))
                .toList();

        return new ArrayLiteralExpression(location, elements);
    }


    private static Location getLocation(ParserRuleContext context) {
        return getLocation(context.getStart())
                .span(getLocation(context.getStop ()));
    }

    private static Location getLocation(TerminalNode term) {
        return getLocation(term.getSymbol());
    }

    private static Location getLocation(Token token) {
        var start = new Position(token.getLine(), token.getCharPositionInLine());
        assert !token.getText ().contains ("\n")
                : "CSTtoASTConverter assumes single-line tokens";
        var length = token.getText ().length ();
        assert length > 0;
        var end = new Position (start.line (), start.column () + length - 1);
        return new Location (start, end);
    }

    @Override
    public Tree visitIntType(PoskokParser.IntTypeContext ctx) {
        throw new AssertionError("use #convertType");
    }

    @Override
    public Tree visitCharType(PoskokParser.CharTypeContext ctx) {
        throw new AssertionError("use #convertType");
    }

    @Override
    public Tree visitBooleanType(PoskokParser.BooleanTypeContext ctx) {
        throw new AssertionError("use #convertType");
    }

    @Override
    public Tree visitArrayType(PoskokParser.ArrayTypeContext ctx) {
        throw new AssertionError("use #convertType");
    }

    @Override
    public Tree visitVoidType(PoskokParser.VoidTypeContext ctx) {
        throw new AssertionError("use #convertType");
    }

    @Override
    public Tree visitStringType(PoskokParser.StringTypeContext ctx) {
        throw new AssertionError("use #convertType");
    }
}
