package compiler;

import compiler.Generator.CodeGenerator;
import compiler.Lexer.Lexer;
import compiler.Lexer.Symbol;
import compiler.Parser.Parser;
import compiler.Semantics.Analyzer;

import java.io.IOException;
import java.io.StringReader;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

public class Compiler {
    public static void main(String[] args) {
        try {
            if (args == null || args.length < 1) {
                throw new IllegalArgumentException("UsageError: Expected input file path, or mode + input file path.");
            }

            String mode;
            String inputPath;
            if (args.length == 1) {
                mode = "-semantics";
                inputPath = args[0];
            } else {
                mode = args[0];
                inputPath = args[1];
            }

            String input = Files.readString(Paths.get(inputPath));
            StringReader reader = new StringReader(input);

            Lexer lexer = new Lexer(reader);
            Symbol sym;
            List<Symbol> symbols = new ArrayList<>();
            boolean lexerMode = "-lexer".equals(mode);

            while ((sym = lexer.getNextSymbol()) != null) {
                if (lexerMode) {
                    sym.printSymbol();
                }
                symbols.add(sym);
            }

            if ("-parser".equals(mode)) {
                Parser parser = new Parser(symbols);
                ASTNode program = parser.parseProgram();
                System.out.print(parser.getAST(program));
            } else if ("-semantics".equals(mode)) {
                Parser parser = new Parser(symbols);
                ASTNode program = parser.parseProgram();
                Analyzer analyzer = new Analyzer();
                analyzer.analyze(program);
                System.out.println("Semantic analysis completed successfully.");
                CodeGenerator generator = new CodeGenerator(program);
            } else if (!"-lexer".equals(mode)) {
                throw new IllegalArgumentException("Unknown mode: " + mode + ". Expected -lexer, -parser, or -semantics."); // man I m not sure anymore like in the pdf it mentions -lexer so I assumed the same for parser and it worked but not semantics ? idk
            }
        } catch (IOException e) {
            System.err.println("IOError: " + e.getMessage());
            System.exit(2);
        } catch (RuntimeException e) {
            String message = e.getMessage();
            if (message == null || message.isBlank()) {
                message = "CompilerError: Compilation failed.";
            }
            System.err.println(message);
            System.exit(2);
        }
    }
}
