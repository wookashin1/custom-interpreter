package org.example.poskok;

import lombok.Getter;
import org.antlr.v4.runtime.CommonTokenStream;
import org.antlr.v4.runtime.Lexer;
import poskok.parser.PoskokLexer;
import poskok.parser.PoskokParser;
import poskok.parser.PoskokParser.StartContext;

public class Parser {
    private final Poskok compiler;

    private PoskokParser poskokParser;

    public PoskokParser getPoskokParser() {
        return poskokParser;
    }

    public Parser(Poskok compiler) {
        this.compiler = compiler;
    }

    public StartContext getSyntaxTree(Lexer tokens) {
        CommonTokenStream tokenStream = new CommonTokenStream(tokens);
        poskokParser = new PoskokParser(tokenStream);
        poskokParser.removeErrorListeners();
        poskokParser.addErrorListener(compiler.errorListener());
        return poskokParser.start();
    }
}
