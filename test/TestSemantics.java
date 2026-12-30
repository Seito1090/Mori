import compiler.ASTNode;
import compiler.Lexer.Lexer;
import compiler.Lexer.Symbol;
import compiler.Parser.Parser;
import compiler.Semantics.Analyzer;
import org.junit.Test;

import java.io.StringReader;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class TestSemantics {

    private ASTNode parseProgram(String input) {
        StringReader reader = new StringReader(input);
        Lexer lexer = new Lexer(reader);
        List<Symbol> symbols = new ArrayList<>();
        Symbol sym;
        while ((sym = lexer.getNextSymbol()) != null) {
            symbols.add(sym);
        }

        Parser parser = new Parser(symbols);
        return parser.parseProgram();
    }

    private String runSemanticsExpectError(String input) {
        ASTNode program = parseProgram(input);
        Analyzer analyzer = new Analyzer();

        RuntimeException ex = assertThrows(RuntimeException.class, () -> analyzer.analyze(program));
        assertTrue(ex.getMessage() != null && !ex.getMessage().isBlank());
        return ex.getMessage();
    }

    @Test
    public void testTypeErrorKeyword() {
        String message = runSemanticsExpectError("INT x = 1.2 ;");
        assertTrue(message.contains("TypeError"));
    }

    @Test
    public void testTypeErrorKeywordMoodle() {
        String message = runSemanticsExpectError("def main(){\n" +
                "INT value = \"Bonjour\";\n" +
                "}");
        assertTrue(message.contains("TypeError"));
    }

    @Test
    public void testCollectionErrorKeyword() {
        String message = runSemanticsExpectError("coll Point { INT x ; } coll Point { INT y ; }");
        assertTrue(message.contains("CollectionError"));
    }

    @Test
    public void testCollectionErrorKeywordMoodle() {
        String message = runSemanticsExpectError("coll Point {\n" +
                "        INT x;\n" +
                "        INT y;\n" +
                "    }\n" +
                "    coll Point{\n" +
                "        BOOL z;\n" +
                "    }");
        assertTrue(message.contains("CollectionError"));
    }



    @Test
    public void testOperatorErrorKeyword() {
        String message = runSemanticsExpectError("FLOAT x = 1.0 + 2 ;");
        assertTrue(message.contains("OperatorError"));
    }

    @Test
    public void testOperatorErrorKeywordMoodle() {
        String message = runSemanticsExpectError("def main() {\n" +
                "        INT value = 1;\n" +
                "        BOOL value2 = true;\n" +
                "        INT test int = value + value2;\n" +
                "    }");
        assertTrue(message.contains("OperatorError"));
    }



    @Test
    public void testArgumentErrorKeywordForFunctionCall() {
        String message = runSemanticsExpectError("def foo ( INT a ) { } foo ( 1.2 ) ;");
        assertTrue(message.contains("ArgumentError"));
    }

    @Test
    public void testArgumentErrorKeywordMoodle() {
        String message = runSemanticsExpectError("def INT square(INT v) {\n" +
                "        return v*v;\n" +
                "    }\n" +
                "    def main() {\n" +
                "        INT value = 2;\n" +
                "        BOOL test = true;\n" +
                "        INT result = square(test);\n" +
                "    }");
        assertTrue(message.contains("ArgumentError"));
    }

    @Test
    public void testArgumentErrorKeywordForCollectionConstructor() {
        String message = runSemanticsExpectError("coll Point { INT x ; INT y ; } Point p = Point ( 1 ) ;");
        assertTrue(message.contains("ArgumentError"));
    }

    @Test
    public void testMissingConditionErrorKeyword() {
        String message = runSemanticsExpectError("if ( 3 ) { } ");
        assertTrue(message.contains("MissingConditionError"));
    }

    @Test
    public void testMissingConditionErrorKeywordMoolde() {
        String message = runSemanticsExpectError("def INT square(INT v) {\n" +
                "        return v*v;\n" +
                "    }\n" +
                "    def main() {\n" +
                "        INT value = 2;\n" +
                "        INT result = square(value);\n" +
                "        STRING message = \"Bonjour\";\n" +
                "        while (message) {\n" +
                "            result = result + 1;\n" +
                "        }\n" +
                "    }");
        assertTrue(message.contains("MissingConditionError"));
    }

    @Test
    public void testReturnErrorKeyword() {
        String message = runSemanticsExpectError("def INT f ( ) { return true ; }");
        assertTrue(message.contains("ReturnError"));
    }

    @Test
    public void testReturnErrorKeywordMoodle() {
        String message = runSemanticsExpectError("def BOOL square(INT v) {\n" +
                "        return v*v;\n" +
                "    }\n" +
                "    def main() {\n" +
                "        INT value = 2;\n" +
                "        INT result = square(value);\n" +
                "        STRING message = \"Bonjour\";\n" +
                "    }");
        assertTrue(message.contains("ReturnError"));
    }

    @Test
    public void testScopeErrorKeyword() {
        String message = runSemanticsExpectError("INT x = y ; INT y = 1 ;");
        assertTrue(message.contains("ScopeError"));
    }

    @Test
    public void testScopeErrorKeywordMoodle() {
        String message = runSemanticsExpectError("def INT square(INT v) {\n" +
                "        INT misdirection = v;\n" +
                "        return v*v;\n" +
                "    }\n" +
                "    def main() {\n" +
                "        INT value = 2;\n" +
                "        INT result = square(value);\n" +
                "        INT misdirection2 = misdirection;\n" +
                "    }");
        assertTrue(message.contains("ScopeError"));
    }




    // Sanity check
    private Parser getParser(String input) {
        StringReader reader = new StringReader(input);
        Lexer lexer = new Lexer(reader);
        Symbol sym;
        List<Symbol> symbols = new ArrayList<>();
        while ((sym = lexer.getNextSymbol()) != null){
            symbols.add(sym);
        }
        return new Parser(symbols);
    }

    @Test
    public void testIngi(){
        String input = "# Good luck\n" +
                "\n" +
                "final INT i = 3;\n" +
                "final FLOAT j = 3.2*5.0;\n" +
                "final INT k = i*3;\n" +
                "final STRING message = \"Hello\";\n" +
                "final BOOL isEmpty  = true;\n" +
                "\n" +
                "coll Point {\n" +
                "    INT x;\n" +
                "    INT y;\n" +
                "}\n" +
                "coll Person {\n" +
                "    STRING name;\n" +
                "    Point location;\n" +
                "    INT[] history;\n" +
                "}\n" +
                "\n" +
                "INT a = 3;\n" +
                "INT[] c  = INT ARRAY [5] ;  # new ARRAY of length 5\n" +
                "Person d = Person(\"me\", Point(3,7), INT ARRAY [i*2] ); # new person\n" +
                "\n" +
                "def INT square(INT v) {\n" +
                "    return v*v;\n" +
                "}\n" +
                "\n" +
                "def Point copyPoints(Point[] p) {\n" +
                "    return Point(p[0].x+p[1].x, p[0].y+p[1].y);\n" +
                "}\n" +
                "\n" +
                "def main() {\n" +
                "    INT value = read_INT();\n" +
                "    println(square(value));\n" +
                "    INT i;\n" +
                "    for (i; 1 -> 100; i+1) {\n" +
                "        while (value=/=3) {\n" +
                "            if (i > 10){\n" +
                "                value = value - 1;\n" +
                "            } else {\n" +
                "                println(message);\n" +
                "            }\n" +
                "        }\n" +
                "    }\n" +
                "\n" +
                "    i = (i+2)*2;\n" +
                "}";
        Parser parser = getParser(input);
        ASTNode program = parser.parseProgram();
        System.out.println("------------------");
        System.out.print(parser.getAST(program));
        System.out.println("------------------");
        assertNotNull(program);

        Analyzer analyzer = new Analyzer();
        try {
            analyzer.analyze(program);
        } catch (RuntimeException ex) {
            fail("Expected no semantic error, but got: " + ex.getMessage());
        }
    }
}
