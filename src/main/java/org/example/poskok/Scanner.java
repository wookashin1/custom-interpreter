package org.example.poskok;

import org.antlr.v4.runtime.CharStream;
import org.antlr.v4.runtime.CharStreams;
import org.antlr.v4.runtime.Lexer;
import org.antlr.v4.runtime.Token;
import java.util.List;
import poskok.parser.PoskokLexer;

public class Scanner {

    private final Poskok compiler;

    public Scanner(Poskok compiler) {
        this.compiler = compiler;
    }

    public Lexer getTokens(CharStream chars) {
         var lex = new PoskokLexer(chars);
         lex.removeErrorListeners();
         lex.addErrorListener(compiler.errorListener());
         return lex;
    }

}
