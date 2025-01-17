package org.example.poskok.codegen;

import java.io.PrintStream;
import java.util.Arrays;
import java.util.List;


public sealed interface Value {

    void print(PrintStream out);

    public record Number(int number) implements Value {
        @Override
        public void print(PrintStream out) {
            out.print(number);
        }
    }

    public record Char(char character) implements Value {

        @Override
        public void print(PrintStream out) {
            out.print(character);
        }
    }

    public record Bool(boolean value) implements Value {
        @Override
        public void print(PrintStream out) {
            out.print(value);
        }
    }

    public record Str(String value) implements Value {
        @Override
        public void print(PrintStream out) {
            out.printf("\"%s\"", value);
        }
    }

    public record Array(List<Value> elements) implements Value {
        @Override
        public void print(PrintStream out) {
            out.print('[');
            var first = true;
            for (var e : elements) {
                if (!first) out.print(", ");
                first = false;
                e.print(out);
            }
            out.print(']');
        }
    }

    public record FunctionValue(Blob code,
                          Value[] upvalues,
                          int localCount) implements Value {
        @Override
        public void print(PrintStream out) {
            out.printf("<function %s>", System.identityHashCode(code));
        }
    }
}

