package org.example;


import org.antlr.v4.runtime.CharStream;
import org.antlr.v4.runtime.CharStreams;
import org.example.poskok.Parser;
import org.example.poskok.Poskok;
import org.example.poskok.Scanner;
import org.example.poskok.Typecheck;
import org.example.poskok.ast.ASTPrettyPrinter;
import org.example.poskok.ast.CSTtoASTConverter;
import org.example.poskok.ast.StatementList;
import org.example.poskok.codegen.Compiler;
import org.example.poskok.codegen.VM;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.Arrays;

public class Main {

    private static final Poskok poskok = new Poskok();

    private static final CSTtoASTConverter treeProcessor = new CSTtoASTConverter(poskok);
    static boolean hadError = false;
    static boolean hadRuntimeError = false;

    private static final Compiler compiler = new Compiler(poskok);
    private static final VM vm = new VM(poskok);

    public static void main(String[] args) throws IOException {
        if (args.length == 1) {
            runFile(args[0]);
        } else {
            runPrompt();
        }
    }

    private static void runFile(String path) throws IOException {
        run(CharStreams.fromFileName(path));
        if (hadError) System.exit(65);
        if (hadRuntimeError) System.exit(70);
    }

    private static void runPrompt() throws IOException {
        InputStreamReader input = new InputStreamReader(System.in);
        BufferedReader reader = new BufferedReader(input);

        while (true) {
            System.out.print("> ");
            String line = reader.readLine();

            if (line == null || line.equalsIgnoreCase("exit")) {
                System.out.println();
                break;
            }

            poskok.setHadError(false);
            poskok.setHadRuntimeError(false);
            run(CharStreams.fromString(line));
            hadError = false;
        }
    }

    private static void run(CharStream source) {
        Scanner scanner = new Scanner(poskok);
        var tokens = scanner.getTokens(source);
        System.out.println(tokens);
        if (poskok.hadError()) return;

        Parser parser = new Parser(poskok);
        var tree = parser.getSyntaxTree(tokens);
        //System.out.println("Syntax Tree: " + PrettyPrint.prettyPrintTree(tree, parser.getPoskokParser().getRuleNames()));
        if (poskok.hadError()) return;


        var pp = new ASTPrettyPrinter(System.out);
        var program = (StatementList) tree.accept(treeProcessor);
        if (poskok.hadError()) {
            System.err.println("Errors encountered. AST printing aborted.");
            return;
        }
        //program.prettyPrint(pp);
        if (poskok.hadError()) return;

        //typecheck...
        new Typecheck(poskok).typecheck(program);
        System.out.println("tAST:");
        if (poskok.hadError()) {
            System.err.println("Errors encountered. tAST printing aborted.");
            return;
        }
        //program.prettyPrint(pp);
        if (poskok.hadError()) return;

        //codegen
        var bytecode = compiler.compile(program);
        poskok.dumpNewAssembly(System.out ,bytecode);
        assert !poskok.hadError();

        System.out.println("-------");
        vm.run(bytecode);
    }
}