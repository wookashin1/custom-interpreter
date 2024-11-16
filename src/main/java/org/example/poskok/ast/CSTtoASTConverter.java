package org.example.poskok.ast;

import org.antlr.v4.runtime.ParserRuleContext;
import org.antlr.v4.runtime.Token;
import org.antlr.v4.runtime.tree.AbstractParseTreeVisitor;
import org.antlr.v4.runtime.tree.ParseTree;
import org.antlr.v4.runtime.tree.TerminalNode;
import org.example.poskok.ast.expressions.*;
import org.example.poskok.ast.statements.*;
import poskok.parser.PoskokParser;
import poskok.parser.PoskokVisitor;

import java.util.ArrayList;
import java.util.List;

public class CSTtoASTConverter extends AbstractParseTreeVisitor<Tree> implements PoskokVisitor<Tree> {

    @Override
    public Tree visitStart(PoskokParser.StartContext ctx) {
        var stmts = ctx.statement()
                .stream()
                .map(this::visit)
                .map(x -> (Statement) x)
                .toList();
        return new StatementList(getLocation(ctx), stmts);
    }

    @Override
    public Tree visitStatement(PoskokParser.StatementContext ctx) {
        var substatement = visit(ctx.getChild(0));
        if (substatement instanceof Expr e) {
            /* It's an expression statement.  */
            substatement = new ExprStatement(e.getLocation(), e);
        }
        return (Statement) substatement;
    }

    @Override
    public Tree visitDeclaration(PoskokParser.DeclarationContext ctx) {
        String type = ctx.getChild(0).getText();
        String name = ctx.ID().getText();
        Expr value = ctx.expression() != null ? (Expr) visit(ctx.expression()) : null;
        return new DeclarationStatement(getLocation(ctx), type, name, value);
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
        return new ScanStatement(getLocation(ctx), identifier);
    }

    @Override
    public Tree visitIfStatement(PoskokParser.IfStatementContext ctx) {
        Expr condition = (Expr) visit(ctx.expression());

        List<Statement> thenStatements = new ArrayList<>();
        List<Statement> elseStatements = new ArrayList<>();

        int statementCount = ctx.statement().size();

        if (ctx.ELSE() != null) {
            for (int i = 0; i < statementCount - 1; i++) {
                thenStatements.add((Statement) visit(ctx.statement(i)));
            }
            elseStatements.add((Statement) visit(ctx.statement(statementCount - 1)));
        } else {
            for (int i = 0; i < statementCount; i++) {
                thenStatements.add((Statement) visit(ctx.statement(i)));
            }
        }
        return new IfStatement(getLocation(ctx), condition, thenStatements, elseStatements);
    }

    @Override
    public Tree visitWhileStatement(PoskokParser.WhileStatementContext ctx) {
        Expr condition = (Expr) visit(ctx.expression());
        List<Statement> body = ctx.statement()
                .stream()
                .map(stmt -> (Statement) visit(stmt))
                .toList();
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

        List<Statement> body = ctx.statement().stream()
                .map(stmt -> (Statement) visit(stmt))
                .toList();

        return new ForStatement(getLocation(ctx), initialization, condition, update, body);

    }

    @Override
    public Tree visitFunctionStatement(PoskokParser.FunctionStatementContext ctx) {
        String name = ctx.ID().getText();

        ParamsList parameters = (ParamsList) visitParamList(ctx.paramList());
        List<Statement> body = ctx.statement()
                .stream()
                .map(stmt -> (Statement) visit(stmt))
                .toList();
        Expr returnValue = ctx.expression() != null ? (Expr) visit(ctx.expression()) : null;
        return new FunctionStatement(getLocation(ctx), name, parameters, body, returnValue);
    }

    @Override
    public Tree visitParamList(PoskokParser.ParamListContext ctx) {
        List<Parameter> parameters = new ArrayList<>();

        for (int i = 0; i < ctx.ID().size(); i++) {
            String type = ctx.getChild(3 * i).getText();
            String name = ctx.ID(i).getText();
            parameters.add(new Parameter(type, name));
        }

        return new ParamsList(getLocation(ctx), parameters);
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
        VariableExpression variable = new VariableExpression(getLocation(ctx.ID().getSymbol()), ctx.ID().getText());
        Expr value = (Expr) visit(ctx.expression());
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
            return new VariableExpression(getLocation(ctx), ctx.ID().getText());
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
        } else if (ctx.expression() != null) {
            return visit(ctx.expression());
        }
        return null;
    }

    @Override
    public Tree visitArray_access(PoskokParser.Array_accessContext ctx) {
        VariableExpression arrayName = new VariableExpression(getLocation(ctx.ID().getSymbol()), ctx.ID().getText());
        Expr index = (Expr) visit(ctx.expression());
        return new ArrayAccessExpression(getLocation(ctx), arrayName, index);
    }

    @Override
    public Tree visitArray_literal(PoskokParser.Array_literalContext ctx) {
        List<Integer> values = ctx.INT_CONST()
                .stream()
                .map(intConst -> Integer.parseInt(intConst.getText()))
                .toList();
        return new ArrayLiteralExpression(getLocation(ctx), values);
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
}
