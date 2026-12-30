package compiler.Parser;

import compiler.ASTNode;
import compiler.Lexer.Symbol;
import utils.Nodes.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import static utils.Lookaheads.*;

public class Parser {
    private final List<Symbol> symbols;
    private Symbol currentSymbol;
    private int currentIndex;
    private ASTNode astRoot;

    public Parser(List<Symbol> symbols) {
        this.symbols = symbols;
        this.currentIndex = 0;
        this.currentSymbol = symbols.getFirst(); // Load the first token
    }

    // =========================================== Parsing statements ===========================================

    public ASTNode parseProgram(){
        // Rule 0 : program -> block
        this.astRoot = new ProgramNode(parseBlock());
        return this.astRoot;
    }

    public String getAST() {
        if (this.astRoot == null) {
            parseProgram();
        }
        return getAST(this.astRoot);
    }

    public String getAST(ASTNode root) {
        StringBuilder sb = new StringBuilder();
        appendAst(root, sb, 0);
        return sb.toString();
    }

    private void appendAst(ASTNode node, StringBuilder sb, int depth) {
        if (node == null) {
            return;
        }

        sb.append("  ".repeat(Math.max(0, depth)))
                .append(node)
                .append('\n');

        for (ASTNode child : node.children()) {
            appendAst(child, sb, depth + 1);
        }
    }

    public ASTNode parseBlock(){
        // Get the rule to follow
        int rule = block_la(currentSymbol);

        // Parse that rule
        switch (rule){
            case 1: // block -> statement block
                List<ASTNode> statements = new ArrayList<>();
                statements.add(parseStatement());

                ASTNode remainingBlock = parseBlock();
                if (remainingBlock instanceof BlockNode) {
                    statements.addAll(((BlockNode) remainingBlock).statements);
                }

                return new BlockNode(statements);
            case 2: // block -> epsilon
                return new BlockNode(new ArrayList<>());
            default:
                throw new RuntimeException("Parser bug at 'block'.");
        }
    }

    public ASTNode parseStatement(){
        // Get the rule to follow
        int rule = statement_la(currentSymbol);

        // Parse that rule
        switch (rule){
            case 3: // statement -> declaration
                return parseDeclaration();
            case 4: // statement -> <IDENTIFIER, / > identifierStatement
                // <IDENTIFIER, / >
                IdentifierNode idNode = new IdentifierNode(currentSymbol.getAttribute());
                match("IDENTIFIER", null);

                // identifierStatement
                return parseIdentifierStatement(idNode);
            case 5: // statement -> functionDefinition
                return parseFunctionDefinition();
            case 6: // statement -> whileStatement
                return parseWhileStatement();
            case 7: // statement -> forStatement
                return parseForStatement();
            case 8: // statement -> ifElseStatement
                return parseIfElseStatement();
            case 9: // statement -> collectionStatement
                return parseCollectionStatement();
            case 10: // statement -> returnStatement
                return parseReturnStatement();
            default:
                throw new RuntimeException("Parser bug at 'statement'.");
        }
    }

    public ASTNode parseDeclaration(){
        int rule = declaration_la(currentSymbol);

        if (rule != 11){
            throw new RuntimeException("Parser bug at 'declaration'.");
        }

        // declaration -> finalOption <TYPE, / >  arrayOption <IDENTIFIER, />  assignmentStatement  <SEMICOLON, >

        // final
        boolean isFinal = parseFinalOption();

        // <TYPE, / >
        String typeName = currentSymbol.getAttribute();
        match("TYPE", null);

        // arrayOption
        boolean isArray = parseArrayOption();

        // <IDENTIFIER, />
        String idName = currentSymbol.getAttribute();
        match("IDENTIFIER", null);

        // Recovery: tolerate a duplicated type token before assignment, e.g. `INT x int = ...`.
        // This lets semantic analysis report expression/type errors instead of stopping at syntax.
        boolean duplicatedTypeBeforeAssign = currentSymbol.equals("TYPE")
            || (currentSymbol.equals("IDENTIFIER")
            && Set.of("int", "float", "bool", "string").contains(currentSymbol.getAttribute().toLowerCase()));
        if (duplicatedTypeBeforeAssign && this.peekNext().equals("ASSIGN")) {
            this.getNextSymbol();
        }

        // assignmentStatement
        ASTNode assignedValue = parseAssignmentStatement(new IdentifierNode(idName));

        // <SEMICOLON, >
        match("SEMICOLON", null);

        // Construct and return the AST node
        return new VarDeclarationNode(isFinal, typeName, isArray, idName, assignedValue);
    }

    public ASTNode parseIdentifierStatement(ASTNode identifier) {
        int rule = identifierStatement_la(currentSymbol);
        switch (rule){
            case 12: // identifierStatement -> assignmentStatement <SEMICOLON, >

                ASTNode assignment = parseAssignmentStatement(identifier);
                match("SEMICOLON", null);
                return assignment;
            case 13: // identifierStatement -> <BRACKET, ( > functionCallArguments <BRACKET, ) > <SEMICOLON, >
                match("BRACKET", "(");
                List<ASTNode> arguments = parseFunctionCallArguments();
                match("BRACKET", ")");
                match("SEMICOLON", null);
                return new FunctionCallNode(((IdentifierNode)identifier).value, arguments);
            default:
                throw new RuntimeException("Parser bug at 'identifierStatement'.");
        }
    }

    public ASTNode parseFunctionDefinition() {
        // Rule 14: functionDefinition -> <KEYWORD, def> functionType <IDENTIFIER> <BRACKET, ( > functionArguments <BRACKET, ) > <BRACKET, { > block <BRACKET, } >
        match("KEYWORD", "def");
        // Parse return type (optional)
        String returnType = parseFunctionType();

        // Function name
        String functionName = currentSymbol.getAttribute();
        match("IDENTIFIER", null);

        match("BRACKET", "(");

        // Parse the parameters list
        List<ASTNode> arguments = parseFunctionArguments();

        match("BRACKET", ")");
        match("BRACKET", "{");

        // Parse the function body
        ASTNode body = parseBlock();

        match("BRACKET", "}");

        return new FunctionDefNode(functionName, arguments, returnType, body);
    }

    public ASTNode parseWhileStatement() {
        // Rule 15: whileStatement -> <KEYWORD, while> <BRACKET, ( > logicalExpression <BRACKET, ) > <BRACKET, { > block <BRACKET, } >
        match("KEYWORD", "while");
        match("BRACKET", "(");

        // Parse the loop condition
        ASTNode condition = parseLogicalExpression();

        match("BRACKET", ")");
        match("BRACKET", "{");

        // Parse the loop body
        ASTNode body = parseBlock();

        match("BRACKET", "}");

        // Return the corresponding AST node representing the while loop
        return new WhileNode(condition, body);
    }

    public ASTNode parseForStatement() {
        // Rule 16: forStatement -> <KEYWORD, for> <BRACKET, ( > forConditions <BRACKET, ) > <BRACKET, { > block <BRACKET, } >
        match("KEYWORD", "for");
        match("BRACKET", "(");

        // Parse the conditions which return the loop's setup parameters
        ASTNode[] conditions = parseForConditions();

        match("BRACKET", ")");
        match("BRACKET", "{");

        ASTNode body = parseBlock();

        match("BRACKET", "}");

        // conditions: [0]=iterator/init, [1]=start, [2]=end, [3]=step
        return new ForNode(conditions[0], conditions[1], conditions[2], conditions[3], body);
    }

    public ASTNode parseIfElseStatement() {
        int rule = ifElseStatement_la(currentSymbol);

        if (rule == 17) { // 17 <KEYWORD, if> <BRACKET, ( > logicalExpression <BRACKET, ) > <BRACKET, { > block <BRACKET, } > elseStatement
            match("KEYWORD", "if");
            match("BRACKET", "(");

            // 1. Get the condition
            ASTNode condition = parseLogicalExpression();

            match("BRACKET", ")");
            match("BRACKET", "{");

            // 2. Get the block of code to run if true
            ASTNode ifBody = parseBlock();

            match("BRACKET", "}");

            // 3. See if there is an else block attached!
            ASTNode elseBody = parseElseStatement();

            // Let IfNode handle the fact that elseBody might be null
            return new IfNode(condition, ifBody, elseBody);
        }

        throw new RuntimeException("Parser bug at 'ifElseStatement'.");
    }

    public ASTNode parseElseStatement() {
        int rule = elseStatement_la(currentSymbol); // Note: Grammar text typed 'elseBlock ->' but the state is elseStatement

        switch (rule) {
            case 18: // elseBlock -> <KEYWORD, else> <BRACKET, { > block <BRACKET, } >
                match("KEYWORD", "else");
                match("BRACKET", "{");

                ASTNode elseBody = parseBlock();

                match("BRACKET", "}");
                return elseBody;
            case 19: // 19 epsilon
                return null;
            default:
                throw new RuntimeException("Parser bug at 'elseStatement'.");
        }
    }

    public ASTNode parseCollectionStatement() {
        int rule = collectionStatement_la(currentSymbol);

        switch (rule) {
            case 20: // collectionStatement -> <KEYWORD, coll> <COLLECTION, / > <BRACKET, { > collectionFieldsDeclaration <BRACKET, } >
                // <KEYWORD, coll>
                match("KEYWORD", "coll");

                // <COLLECTION, / >
                String collName = currentSymbol.getAttribute();
                match("COLLECTION", null);

                // <BRACKET, { >
                match("BRACKET", "{");

                // collectionFieldsDeclaration (this will return a List<Node> of declarations!)
                List<ASTNode> fields = parseCollectionFieldsDeclaration();

                // <BRACKET, } >
                match("BRACKET", "}");
                return new CollectionDefNode(collName, fields);
            case 21: // collectionStatement -> <COLLECTION, / > <IDENTIFIER, / > assignmentStatement <SEMICOLON, >
                String typeName = currentSymbol.getAttribute();
                match("COLLECTION", null);

                String idName = currentSymbol.getAttribute();
                match("IDENTIFIER", null);

                IdentifierNode target = new IdentifierNode(idName);
                ASTNode assignResult = parseAssignmentStatement(target);

                match("SEMICOLON", null);

                ASTNode assignedValue = null;
                if (assignResult instanceof AssignmentNode) {
                    assignedValue = ((AssignmentNode) assignResult).value;
                }

                // isFinal = false, type = typeName, isArray = false
                return new VarDeclarationNode(false, typeName, false, idName, assignedValue);

            default:
                throw new RuntimeException("Parser bug at 'collectionStatement'.");
        }
    }

    public ASTNode parseAssignmentStatement(ASTNode target){
        int rule = assignmentStatement_la(currentSymbol);

        switch (rule){
            case 22: // assignmentStatement -> <ASSIGN, >  logicalExpression
                // <ASSIGN, >
                match("ASSIGN", null);

                // logicalExpression
                return new AssignmentNode(target, parseLogicalExpression());
            case 23: // assignmentStatement -> <BRACKET, [ > logicalExpression <BRACKET, ] > assignmentStatement
                // <BRACKET, [ >
                match("BRACKET", "[");

                // logicalExpression
                ASTNode index = parseLogicalExpression();

                // <BRACKET, ] >
                match("BRACKET", "]");

                // assignmentStatement
                ASTNode arrayAccess = new ArrayAccessNode(target, index);
                return parseAssignmentStatement(arrayAccess);
            case 24: // assignmentStatement -> <DOT, > <IDENTIFIER, / > assignmentStatement
                // <DOT, >
                match("DOT", null);

                // <IDENTIFIER, / >
                String fieldName = currentSymbol.getAttribute();
                match("IDENTIFIER", null);

                //assignmentStatement
                ASTNode fieldAccess = new FieldAccessNode(target, fieldName);
                return parseAssignmentStatement(fieldAccess);
            case 25: // assignmentStatement -> epsilon
                return target;
            default:
                throw new RuntimeException("Parser bug at 'assignmentStatement'.");
        }
    }

    public boolean parseFinalOption() {
        int rule = finalOption_la(currentSymbol);

        switch (rule) {
            case 26: // finalOption -> <KEYWORD, final>
                match("KEYWORD", "final");
                return true;
            case 27: // finalOption -> epsilon
                return false;
            default:
                throw new RuntimeException("Parser bug at 'finalOption'.");
        }
    }

    public String parseFunctionType() {
        int rule = functionType_la(currentSymbol);

        switch (rule) {
            case 28: // functionType -> <TYPE, / > arrayOption
                String typeVal = currentSymbol.getAttribute();
                match("TYPE", null);
                boolean isArray1 = parseArrayOption();
                return typeVal + (isArray1 ? "[]" : "");
            case 29: // functionType -> <COLLECTION, / > arrayOption
                String collVal = currentSymbol.getAttribute();
                match("COLLECTION", null);
                boolean isArray2 = parseArrayOption();
                return collVal + (isArray2 ? "[]" : "");
            case 30: // functionType -> epsilon
                return "void";
            default:
                throw new RuntimeException("Parser bug at 'functionType'.");
        }
    }

    public boolean parseArrayOption(){
        int rule = arrayOption_la(currentSymbol, peekNext());

        switch (rule){
            case 31: // arrayOption -> <BRACKET, [ > <BRACKET, ] >
                match("BRACKET", "[");
                match("BRACKET", "]");
                return true;
            case 32: // arrayOption -> epsilon
                return false;
            default:
                throw new RuntimeException("Parser bug at 'arrayOption'.");
        }
    }

    public List<ASTNode> parseCollectionFieldsDeclaration() {
        int rule = collectionFieldsDeclaration_la(currentSymbol);

        switch (rule) {
            case 33: // collectionFieldsDeclaration -> <TYPE, / > arrayOption <IDENTIFIER, /> <SEMICOLON, > collectionFieldsDeclaration
                // 1. Get the type
                String fieldType = currentSymbol.getAttribute();
                if (currentSymbol.equals("TYPE")) {
                    match("TYPE", null);
                } else {
                    match("COLLECTION", null);
                }

                // 2. Check if it's an array type (returns true/false)
                boolean isArray = parseArrayOption();

                // 3. Get the field name
                String fieldName = currentSymbol.getAttribute();
                match("IDENTIFIER", null);

                match("SEMICOLON", null);

                // 4. Create the declaration node for this field
                // Note: Fields in a collection can't be 'final' and have no initial assigned value
                ASTNode fieldNode = new VarDeclarationNode(false, fieldType, isArray, fieldName, null);

                List<ASTNode> fieldsList = new ArrayList<>();
                fieldsList.add(fieldNode);
                fieldsList.addAll(parseCollectionFieldsDeclaration()); // Append remaining fields

                return fieldsList;
            case 34: // collectionFieldsDeclaration -> epsilon
                return new ArrayList<>();
            default:
                throw new RuntimeException("Parser bug at 'collectionFieldsDeclaration'.");
        }
    }

    public List<ASTNode> parseFunctionArguments() {
        int rule = functionArguments_la(currentSymbol);
        List<ASTNode> args = new ArrayList<>();
        
        switch (rule) {
            case 35: // functionArguments -> <TYPE, / > arrayOption arrayKeywordOption identifierArgumentOption functionArguments_p
                String typeStr = currentSymbol.getAttribute();
                match("TYPE", null);
                boolean isArray1 = parseArrayOption();
                boolean isKeywordArray = parseArrayKeywordOption();
                ASTNode idArgOpt1 = parseIdentifierArgumentOption();

                String idName = "";
                ASTNode valueNode = null;
                if (idArgOpt1 instanceof IdentifierNode) {
                    idName = ((IdentifierNode) idArgOpt1).value;
                } else {
                    valueNode = idArgOpt1; // Array size expression
                }
                
                args.add(new VarDeclarationNode(false, typeStr, isArray1 || isKeywordArray, idName, valueNode));
                parseFunctionArguments_p(args);
                return args;
            case 36: // functionArguments -> <IDENTIFIER, / > functionArguments_p
                String idStr = currentSymbol.getAttribute();
                match("IDENTIFIER", null);
                args.add(new IdentifierNode(idStr));
                parseFunctionArguments_p(args);
                return args;
            case 37: // functionArguments -> <COLLECTION, / > arrayOption identifierArgumentOption functionArguments_p
                String collStr = currentSymbol.getAttribute();
                match("COLLECTION", null);
                boolean isArray2 = parseArrayOption();
                ASTNode idArgOpt2 = parseIdentifierArgumentOption();

                String collIdName = "";
                ASTNode collValueNode = null;
                if (idArgOpt2 instanceof IdentifierNode) {
                    collIdName = ((IdentifierNode) idArgOpt2).value;
                } else {
                    collValueNode = idArgOpt2; // Array size expression
                }

                args.add(new VarDeclarationNode(false, collStr, isArray2, collIdName, collValueNode));
                parseFunctionArguments_p(args);
                return args;
            case 38: // functionArguments -> epsilon
                return args;
            default:
                throw new RuntimeException("Parser bug at 'functionArguments'.");
        }
    }

    public void parseFunctionArguments_p(List<ASTNode> args) {
        int rule = functionArguments_p_la(currentSymbol);
        switch (rule) {
            case 39: // functionArguments_p -> <COMA, > functionArguments
                match("COMA", null);
                args.addAll(parseFunctionArguments());
                break;
            case 40: // functionArguments_p ->  <BRACKET, ( > functionArguments <BRACKET, ) > functionArguments
                match("BRACKET", "(");
                List<ASTNode> callArgs = parseFunctionArguments();
                match("BRACKET", ")");

                ASTNode lastNode = args.removeLast();
                String funcId = "";
                if (lastNode instanceof IdentifierNode) {
                    funcId = ((IdentifierNode) lastNode).value;
                }
                args.add(new FunctionCallNode(funcId, callArgs));

                args.addAll(parseFunctionArguments());
                break;
            case 41: // functionArguments_p -> epsilon
                break;
            default:
                throw new RuntimeException("Parser bug at 'functionArguments_p'.");
        }
    }

    public ASTNode parseIdentifierArgumentOption() {
        int rule = identifierArgumentOption_la(currentSymbol);
        switch (rule){
            case 42: // identifierArgumentOption -> <IDENTIFIER, / >
                String idStr = currentSymbol.getAttribute();
                match("IDENTIFIER", null);
                return new IdentifierNode(idStr);
            case 43: // identifierArgumentOption -> <BRACKET, [ >  logicalExpression <BRACKET, ] >
                match("BRACKET", "[");
                ASTNode expr = parseLogicalExpression();
                match("BRACKET", "]");
                return expr; // We return the size expr directly
            default:
                throw new RuntimeException("Parser bug at 'identifierArgumentOption'.");
        }
    }

    public boolean parseArrayKeywordOption() {
        int rule = arrayKeywordOption_la(currentSymbol);

        switch (rule){
            case 44: // arrayKeywordOption -> <KEYWORD, array>
                match("KEYWORD", "array");
                return true;
            case 45: // arrayKeywordOption -> epsilon
                return false;
            default:
                throw new RuntimeException("Parser bug at 'arrayKeyword'.");
        }
    }

    public ASTNode[] parseForConditions() {
        // Rule 46: typeOption <IDENTIFIER> <SEMICOLON, /> logicalExpression <SUBTRACT, / > <COMPARISON, > > logicalExpression <SEMICOLON, />  logicalExpression

        String typeNode = parseTypeOption(); // Either a string or null
        String iteratorName = currentSymbol.getAttribute();
        ASTNode iterator = (typeNode == null)
            ? new IdentifierNode(iteratorName)
            : new VarDeclarationNode(false, typeNode, false, iteratorName, null);
        match("IDENTIFIER", null);

        match("SEMICOLON", null);

        // Range start
        ASTNode start = parseLogicalExpression();

        // The "->" arrow
        match("SUBTRACT", null);
        match("COMPARISON", ">");

        // Range end
        ASTNode end = parseLogicalExpression();

        match("SEMICOLON", null);

        // Step expression
        ASTNode step = parseLogicalExpression();

        return new ASTNode[]{ iterator, start, end, step };
    }

    public String parseTypeOption() {
        int rule = typeOption_la(currentSymbol);

        switch (rule){
            case 47: // typeOption -> <TYPE, / >
                String typeStr = currentSymbol.getAttribute();
                match("TYPE", null);
                return typeStr;
            case 48: // typeOption -> epsilon
                return null;
            default:
                throw new RuntimeException("Parser bug at 'typeOption'.");
        }
    }

    public ASTNode parseReturnStatement() {
        int rule = returnStatement_la(currentSymbol);

        switch (rule) {
            case 49: // returnStatement -> <KEYWORD, return> returnExpression <SEMICOLON, >
                // <KEYWORD, return>
                match("KEYWORD", "return");

                // returnExpression
                ASTNode expression = parseReturnExpression();

                // <SEMICOLON, >
                match("SEMICOLON", null);

                return new ReturnNode(expression);
            case 50: // returnStatement -> epsilon
                return null;
            default:
                throw new RuntimeException("Parser bug at 'returnStatement'.");
        }
    }

    public ASTNode parseReturnExpression() {
        int rule = returnExpression_la(currentSymbol);

        return switch (rule) {
            case 51 -> // returnExpression -> logicalExpression
                    parseLogicalExpression();
            case 52 -> // returnExpression -> epsilon
                    null;
            default -> throw new RuntimeException("Parser bug at 'returnExpression'.");
        };
    }

    public ASTNode parseLogicalExpression(){
        int rule = logicalExpression_la(currentSymbol);

        if (rule != 53) throw new RuntimeException("Parser bug at 'logicalExpression'.");
        // logicalExpression -> comparison bitwise
        // comparison
        ASTNode left = parseComparison();

        // bitwise
        return parseBitwise(left);
    }

    public ASTNode parseBitwise(ASTNode left) {
        int rule = bitwise_la(currentSymbol);

        switch (rule) {
            case 54: // bitwise -> <AND, > comparison bitwise
                // <AND, >
                match("AND", null);

                // comparison
                ASTNode rightAnd = parseComparison();

                // Combine left and right into an OperationNode
                ASTNode andOp = new OperationNode(left, rightAnd,"&&");

                // bitwise
                return parseBitwise(andOp);
            case 55: // bitwise -> <OR, > comparison bitwise
                // <OR, >
                match("OR", null);

                // comparison
                ASTNode rightOr = parseComparison();

                // bitwise
                ASTNode orOp = new OperationNode(left, rightOr,"||");
                return parseBitwise(orOp);
            case 56: // bitwise -> epsilon
                return left;
            default:
                throw new RuntimeException("Parser bug at 'bitwise'.");
        }
    }

    public ASTNode parseComparison() {
        int rule = comparison_la(currentSymbol);

        if (rule == 57) { // comparison -> addSub comparison_p
            // addSub
            ASTNode left = parseAddSub();

            // comparison_p
            return parseComparison_p(left);
        }
        throw new RuntimeException("Parser bug at 'comparison'.");
    }

    public ASTNode parseComparison_p(ASTNode left) {
        int rule = comparison_p_la(currentSymbol);

        switch (rule) {
            case 58: // comparison_p -> <COMPARISON, / > addSub
                // <COMPARISON, / >
                String operator = currentSymbol.getAttribute();
                match("COMPARISON", null);

                // addSub
                ASTNode right = parseAddSub();

                return new OperationNode(left, right, operator);
            case 59: // comparison_p -> epsilon
                return left;
            default:
                throw new RuntimeException("Parser bug at 'comparison_p'.");
        }
    }

    public ASTNode parseAddSub() {
        int rule = addSub_la(currentSymbol);

        if (rule == 60) { // addSub -> multDivMod addSub_p
            // multDivMod
            ASTNode left = parseMultDivMod();

            // addSub_p
            return parseAddSub_p(left);
        }
        throw new RuntimeException("Parser bug at 'addSub'.");
    }

    public ASTNode parseAddSub_p(ASTNode left) {
        int rule = addSub_p_la(currentSymbol, this.currentIndex, symbols.size(), peekNext());

        switch (rule) {
            case 61: // addSub_p -> <ADD, > multDivMod addSub_p
                // <ADD, >
                match("ADD", null);

                // multDivMod
                ASTNode rightAdd = parseMultDivMod();

                // Combine them into an OperationNode
                ASTNode addOp = new OperationNode(left, rightAdd, "+");

                // addSub_p
                return parseAddSub_p(addOp);
            case 62: // addSub_p -> <SUBTRACT, > multDivMod addSub_p
                // <SUBTRACT, >
                match("SUBTRACT", null);

                // multDivMod
                ASTNode rightSub = parseMultDivMod();

                ASTNode subOp = new OperationNode(left, rightSub, "-");

                // addSub_p
                return parseAddSub_p(subOp);
            case 63: // 63 epsilon
                return left;
            default:
                throw new RuntimeException("Parser bug at 'addSub_p'.");
        }
    }

    public ASTNode parseMultDivMod() {
        int rule = multDivMod_la(currentSymbol);

        if (rule == 64) { // multDivMod -> unary multDivMod_p
            // unary
            ASTNode left = parseUnary();

            // multDivMod_p
            return parseMultDivMod_p(left);
        }
        throw new RuntimeException("Parser bug at 'multDivMod'.");
    }

    public ASTNode parseMultDivMod_p(ASTNode left) {
        int rule = multDivMod_p_la(currentSymbol);

        switch (rule) {
            case 65: // multDivMod_p -> <MULTIPLY, > unary multDivMod_p
                // <MULTIPLY, >
                match("MULTIPLY", null);

                // unary
                ASTNode rightMult = parseUnary();

                ASTNode multOp = new OperationNode(left, rightMult, "*");

                // multDivMod_p
                return parseMultDivMod_p(multOp);
            case 66: // multDivMod_p -> <DIVIDE, > unary multDivMod_p
                // <DIVIDE, >
                match("DIVIDE", null);

                // unary
                ASTNode rightDiv = parseUnary();

                ASTNode divOp = new OperationNode(left, rightDiv, "/");

                // multDivMod_p
                return parseMultDivMod_p(divOp);
            case 67: // multDivMod_p -> <MODULO, > unary multDivMod_p
                // <MODULO, >
                match("MODULO", null);

                // unary
                ASTNode rightMod = parseUnary();

                ASTNode modOp = new OperationNode(left, rightMod, "%");

                // multDivMod_p
                return parseMultDivMod_p(modOp);
            case 68: // multDivMod_p -> epsilon
                return left;
            default:
                throw new RuntimeException("Parser bug at 'multDivMod_p'.");
        }
    }

    public ASTNode parseUnary() {
        int rule = unary_la(currentSymbol);

        switch (rule) {
            case 69: // unary -> <UNARY, / > unary
                // <UNARY, / >
                match("UNARY", null);

                // unary
                ASTNode operand = parseUnary();
                return new UnaryNode(operand);
            case 70: // unary -> postfix_expression
                return parsePostfixExpression();
            default:
                throw new RuntimeException("Parser bug at 'unary'.");
        }
    }

    public ASTNode parsePostfixExpression() {
        int rule = postfix_expression_la(currentSymbol);

        if (rule == 71) { // postfix_expression -> primary postfix
            ASTNode left = parsePrimary();
            return parsePostfix(left);
        }

        throw new RuntimeException("Parser bug at 'postfix_expression'.");
    }

    public ASTNode parsePostfix(ASTNode left) {
        int rule = postfix_la(currentSymbol);

        switch (rule) {
            case 72: // postfix -> <BRACKET, [ > logicalExpression <BRACKET, ] > postfix
                match("BRACKET", "[");
                ASTNode index = parseLogicalExpression();
                match("BRACKET", "]");

                ASTNode arrayAccess = new ArrayAccessNode(left, index);
                return parsePostfix(arrayAccess);
            case 73: // postfix -> <DOT, > <IDENTIFIER, / > postfix
                match("DOT", null);
                String fieldName = currentSymbol.getAttribute();
                match("IDENTIFIER", null);

                ASTNode fieldAccess = new FieldAccessNode(left, fieldName);
                return parsePostfix(fieldAccess);
            case 74: // postfix -> <BRACKET, ( > functionCallArguments <BRACKET, ) > postfix
                match("BRACKET", "(");
                List<ASTNode> args = parseFunctionCallArguments();
                match("BRACKET", ")");

                String funcId = "";
                if (left instanceof IdentifierNode) {
                    funcId = ((IdentifierNode) left).value;
                }
                
                ASTNode functionCall = new FunctionCallNode(funcId, args);
                return parsePostfix(functionCall);
            case 75: // postfix -> epsilon
                return left;
            default:
                throw new RuntimeException("Parser bug at 'postfix'.");
        }
    }

    public List<ASTNode> parseFunctionCallArguments() {
        int rule = functionCallArguments_la(currentSymbol);

        switch (rule) {
            case 76: // functionCallArguments -> logicalExpression functionCallArguments_p
                // logicalExpression
                ASTNode firstArg = parseLogicalExpression();
                List<ASTNode> args = new ArrayList<>();
                args.add(firstArg);

                // functionCallArguments_p
                parseFunctionCallArguments_p(args);
                return args;
            case 77: // functionCallArguments -> epsilon
                return new ArrayList<>();
            default:
                throw new RuntimeException("Parser bug at 'functionCallArguments'.");
        }
    }

    public void parseFunctionCallArguments_p(List<ASTNode> args) {
        int rule = functionCallArguments_p_la(currentSymbol);

        switch (rule) {
            case 78: // functionCallArguments_p -> <COMA, > functionCallArguments
                // <COMA, >
                match("COMA", null);

                // functionCallArguments
                List<ASTNode> remainingArgs = parseFunctionCallArguments();
                args.addAll(remainingArgs);
                break;
            case 79: // functionCallArguments_p -> epsilon
                break;
            default:
                throw new RuntimeException("Parser bug at 'functionCallArguments_p'.");
        }
    }

    public ASTNode parsePrimary() {
        int rule = primary_la(currentSymbol);

        switch (rule) {
            case 80: // primary -> <BRACKET, ( > logicalExpression <BRACKET, ) >
                // <BRACKET, ( >
                match("BRACKET", "(");

                // logicalExpression
                ASTNode inner = parseLogicalExpression();

                // <BRACKET, ) >
                match("BRACKET", ")");
                return inner;
            case 81: // primary -> <IDENTIFIER, / >
                ASTNode idValue = new IdentifierNode(currentSymbol.getAttribute());
                match("IDENTIFIER", null);
                return idValue;
            case 82: // primary -> <NUMBER, >
                ASTNode numValue = new NumberNode(Integer.parseInt(currentSymbol.getAttribute()));
                match("NUMBER", null);
                return numValue; // Or however you store numbers
            case 83: // primary -> <BOOL, >
                ASTNode boolValue = new BoolNode(Boolean.parseBoolean(currentSymbol.getAttribute()));
                match("BOOL", null);
                return boolValue;
            case 84: // primary -> <STRING, >
                ASTNode strValue = new StringNode(currentSymbol.getAttribute());
                match("STRING", null);
                return strValue;
            case 85: // primary -> <FLOAT, >
                ASTNode floatValue = new FloatNode(Float.parseFloat(currentSymbol.getAttribute()));
                match("FLOAT", null);
                return floatValue;
            case 86: // primary -> <TYPE, /> <KEYWORD, array> <BRACKET, [> logicalExpression <BRACKET, ]>
                String arrayType = currentSymbol.getAttribute();

                // <TYPE, />
                match("TYPE", null);

                // <KEYWORD, array>
                match("KEYWORD", "array");

                // <BRACKET, [>
                match("BRACKET", "[");

                // logicalExpression
                ASTNode sizeExpr = parseLogicalExpression();

                // <BRACKET, ]>
                match("BRACKET", "]");
                return new ArrayCreateNode(arrayType, sizeExpr);
            case 87: // primary -> <COLLECTION, /> <BRACKET, (> collectionArguments <BRACKET, )>
                String collectionType = currentSymbol.getAttribute();

                // <COLLECTION, />
                match("COLLECTION", null);

                // <BRACKET, (>
                match("BRACKET", "(");

                // collectionArguments
                List<ASTNode> args = parseCollectionArguments();

                // <BRACKET, )>
                match("BRACKET", ")");
                return new CollectionDefNode(collectionType, args);

            default:
                throw new RuntimeException("Parser bug at 'primary'.");
        }
    }

    public List<ASTNode> parseCollectionArguments() {
        int rule = collectionArguments_la(currentSymbol);

        switch (rule) {
            case 88: // collectionArguments -> logicalExpression collectionArguments_p
                // logicalExpression
                ASTNode firstArg = parseLogicalExpression();
                List<ASTNode> args = new ArrayList<>();
                args.add(firstArg);

                // collectionArguments_p
                parseCollectionArguments_p(args);
                return args;
            case 89: // collectionArguments -> epsilon
                return new ArrayList<>();
            default:
                throw new RuntimeException("Parser bug at 'collectionArguments'.");
        }
    }

    public void parseCollectionArguments_p(List<ASTNode> args) {
        int rule = collectionArguments_p_la(currentSymbol);

        switch (rule) {
            case 90: // collectionArguments_p -> <COMA, > collectionArguments
                // <COMA, >
                match("COMA", null);

                // collectionArguments
                List<ASTNode> remainingArgs = parseCollectionArguments();
                args.addAll(remainingArgs);
                break;
            case 91: // collectionArguments_p -> epsilon
                break;
            default:
                throw new RuntimeException("Parser bug at 'collectionArguments_p'.");
        }
    }




    // =========================================== Helper functions ===========================================

    // Consumes the token if it matches, otherwise throws a Syntax Error
    private void match(String expectedToken, String expectedAttribute) {
        if (currentSymbol.getToken().equals(expectedToken) &&
                (expectedAttribute == null || currentSymbol.getAttribute().equals(expectedAttribute))) {
            this.getNextSymbol(); // Advance to next token
        } else {
            throw new RuntimeException("Syntax Error: Expected <" + expectedToken + " , " + expectedAttribute + "> but got <" + currentSymbol.getToken() + " , " +  currentSymbol.getAttribute() + ">");
        }
    }

    // Function that streamlines the traversal of the lexed symbols
    private void getNextSymbol(){
        this.currentIndex++;
        this.currentSymbol = this.symbols.get(this.currentIndex); // check if END symbol ?
    }

    private Symbol peekNext(){
        return this.symbols.get(this.currentIndex+1);
    }
}
