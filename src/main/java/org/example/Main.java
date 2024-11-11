package org.example;


import org.antlr.v4.runtime.CharStream;
import org.antlr.v4.runtime.CharStreams;
import org.antlr.v4.runtime.Lexer;
import org.antlr.v4.runtime.Token;
import org.example.poskok.Parser;
import org.example.poskok.Poskok;
import org.example.poskok.Scanner;
import org.example.utils.PrettyPrint;

import javax.xml.stream.Location;
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.List;

public class Main {

    private static final Poskok poskok = new Poskok();
    static boolean hadError = false;
    static boolean hadRuntimeError = false;

    public static void main(String[] args) throws IOException {
        if (args.length == 1) {
            runFile(args[0]);
        } else {
            runPrompt();
        }
    }

    private static void runFile(String path) throws IOException {

//        try (BufferedReader reader = new BufferedReader(new FileReader(path))) {
//            StringBuilder content = new StringBuilder();
//            String line;
//            while ((line = reader.readLine()) != null) {
//                content.append(line).append(System.lineSeparator());
//            }
//            run(CharStreams.fromString(content.toString()));
//        }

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
                /* Terminate the possibly EOF line.  */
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

        if(hadError) return;
        System.out.println(tokens);
        if (poskok.hadError()) return;

        Parser parser = new Parser(poskok);
        var tree = parser.getSyntaxTree(tokens);

        /* ANTLR error recovers, so lets print it in its error recovered
           form.  */
        System.out.println("Syntax Tree: " + PrettyPrint.prettyPrintTree(tree, parser.getPoskokParser().getRuleNames()));
        if (poskok.hadError()) return;


        //var pp = new ASTPrettyPrinter(System.out);
        //var program = (StatementList) tree.accept(new CSTtoASTConverter());
        //program.prettyPrint(pp);
    }
}