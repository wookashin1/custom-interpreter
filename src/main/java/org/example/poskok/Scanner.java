package org.example.poskok;

import org.antlr.v4.runtime.CharStream;
import org.antlr.v4.runtime.CharStreams;
import org.antlr.v4.runtime.Lexer;
import org.antlr.v4.runtime.Token;
import poskok.parser.Poskok;

import java.util.List;

public class Scanner {

    public List<? extends Token> getAllTokens(String expression) {
        CharStream charStream = CharStreams.fromString(expression);
        Lexer lexer = new Poskok(charStream);
        return lexer.getAllTokens();
    }

}
