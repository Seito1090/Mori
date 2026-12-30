package compiler.Semantics;

import compiler.ASTNode;
import utils.Nodes.*;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class Analyzer implements SemanticAnalyzer {
    private static final String TYPE_ERROR_KEYWORD = "TypeError";
    private static final String COLLECTION_ERROR_KEYWORD = "CollectionError";
    private static final String OPERATOR_ERROR_KEYWORD = "OperatorError";
    private static final String ARGUMENT_ERROR_KEYWORD = "ArgumentError";
    private static final String MISSING_CONDITION_ERROR_KEYWORD = "MissingConditionError";
    private static final String RETURN_ERROR_KEYWORD = "ReturnError";
    private static final String SCOPE_ERROR_KEYWORD = "ScopeError";

    private record TypeRef(String name, boolean isArray) {

        @Override
            public String toString() {
                return name + (isArray ? "[]" : "");
            }

            @Override
            public boolean equals(Object obj) {
                if (this == obj) return true;
                if (obj == null || getClass() != obj.getClass()) return false;
                TypeRef typeRef = (TypeRef) obj;
                return isArray == typeRef.isArray && name.equals(typeRef.name);
            }

            @Override
            public int hashCode() {
                return 31 * name.hashCode() + Boolean.hashCode(isArray);
            }
        }

    private record VariableSymbol(TypeRef type, boolean isFinal) {
    }

    private record FunctionSymbol(String name, TypeRef returnType, List<TypeRef> parameterTypes) {
    }

    private record CollectionSymbol(String name, List<String> fieldNames, List<TypeRef> fieldTypes) {

        TypeRef getFieldType(String fieldName) {
                int index = fieldNames.indexOf(fieldName);
                if (index < 0) {
                    return null;
                }
                return fieldTypes.get(index);
            }
        }

    private static final TypeRef TYPE_INT = new TypeRef("int", false);
    private static final TypeRef TYPE_FLOAT = new TypeRef("float", false);
    private static final TypeRef TYPE_BOOL = new TypeRef("bool", false);
    private static final TypeRef TYPE_STRING = new TypeRef("string", false);
    private static final TypeRef TYPE_VOID = new TypeRef("void", false);
    private static final TypeRef TYPE_ANY = new TypeRef("<any>", false);
    private static final TypeRef TYPE_ERROR = new TypeRef("<error>", false);

        private static final Set<String> BUILTIN_TYPES = Set.of("int", "float", "bool", "string", "void");
        private static final Set<String> RESERVED_WORDS = Set.of(
            "if", "def", "for", "while", "not", "else", "coll", "final", "return", "array",
            "true", "false", "int", "float", "bool", "string", "void"
        );

    private final Deque<Map<String, VariableSymbol>> scopes = new ArrayDeque<>();
    private final Map<String, FunctionSymbol> functions = new HashMap<>();
        private final Map<String, CollectionSymbol> collections = new HashMap<>();
    private final List<String> errors = new ArrayList<>();
    private TypeRef currentFunctionReturnType = null;

    public void analyze(ASTNode root) {
        errors.clear();
        scopes.clear();
        functions.clear();
        collections.clear();
        currentFunctionReturnType = null;
        registerBuiltins();

        enterScope();
        if (root != null) root.accept(this);
        exitScope();

        if (!errors.isEmpty()) {
            throw new RuntimeException("Semantic errors:\n - " + String.join("\n - ", errors));
        }
    }

    public List<String> getErrors() {
        return new ArrayList<>(errors);
    }

    private void enterScope() {
        scopes.push(new HashMap<>());
    }

    private void exitScope() {
        scopes.pop();
    }

    private void addError(String message) {
        errors.add(message);
    }

    private void addError(String keyword, String message) {
        addError(keyword + ": " + message);
    }

    private void addTypeError(String message) {
        addError(TYPE_ERROR_KEYWORD, message);
    }

    private void addCollectionError(String message) {
        addError(COLLECTION_ERROR_KEYWORD, message);
    }

    private void addOperatorError(String message) {
        addError(OPERATOR_ERROR_KEYWORD, message);
    }

    private void addArgumentError(String message) {
        addError(ARGUMENT_ERROR_KEYWORD, message);
    }

    private void addMissingConditionError(String message) {
        addError(MISSING_CONDITION_ERROR_KEYWORD, message);
    }

    private void addReturnError(String message) {
        addError(RETURN_ERROR_KEYWORD, message);
    }

    private void addScopeError(String message) {
        addError(SCOPE_ERROR_KEYWORD, message);
    }

    private void declareVariable(String name, TypeRef type, boolean isFinal) {
        Map<String, VariableSymbol> current = scopes.peek();
        if (current == null) {
            addScopeError("Internal error: missing current scope.");
            return;
        }

        if (current.containsKey(name)) {
            addScopeError("Redeclaration of variable '" + name + "'.");
            return;
        }

        current.put(name, new VariableSymbol(type, isFinal));
    }

    private VariableSymbol resolveVariable(String name) {
        for (Map<String, VariableSymbol> scope : scopes) {
            if (scope.containsKey(name)) {
                return scope.get(name);
            }
        }
        return null;
    }

    private void visitChildren(ASTNode node) {
        for (ASTNode child : node.children()) {
            child.accept(this);
        }
    }

    private boolean isNumeric(TypeRef type) {
        return !type.isArray && ("int".equals(type.name) || "float".equals(type.name));
    }

    private boolean isStrictlyAssignable(TypeRef target, TypeRef source) {
        if (target.equals(TYPE_ERROR) || source.equals(TYPE_ERROR)) {
            return true;
        }
        return target.equals(source);
    }

    private boolean isParameterAssignable(TypeRef expected, TypeRef actual) {
        if (expected.equals(TYPE_ANY)) {
            return true;
        }
        return isStrictlyAssignable(expected, actual);
    }

    private void registerBuiltins() {
        functions.put("read_INT", new FunctionSymbol("read_INT", TYPE_INT, List.of()));
        functions.put("println", new FunctionSymbol("println", TYPE_VOID, List.of(TYPE_ANY)));
    }

    private boolean isKnownTypeName(String rawType) {
        if (rawType == null) {
            return false;
        }
        return BUILTIN_TYPES.contains(rawType) || collections.containsKey(rawType);
    }

    private TypeRef parseType(String rawType, boolean isArray) {
        if (rawType == null) {
            return TYPE_ERROR;
        }

        if (!isKnownTypeName(rawType)) {
            addCollectionError("Unknown type '" + rawType + "'. Use a built-in type or declare the collection first.");
            return TYPE_ERROR;
        }

        return new TypeRef(rawType, isArray);
    }

    private boolean looksLikeCollectionTypeDeclaration(CollectionDefNode node) {
        List<ASTNode> fields = node.collectionFields;
        if (fields == null) return true;
        for (ASTNode field : fields) {
            if (!(field instanceof VarDeclarationNode)) {
                return false;
            }
        }
        return true;
    }

    private TypeRef checkCollectionConstructor(CollectionDefNode node) {
        CollectionSymbol symbol = collections.get(node.collectionName);
        if (symbol == null) {
            addCollectionError("Unknown collection type '" + node.collectionName + "'.");
            return TYPE_ERROR;
        }

        List<ASTNode> args = node.collectionFields == null ? List.of() : node.collectionFields;
        if (args.size() != symbol.fieldTypes.size()) {
            addArgumentError("Collection constructor '" + symbol.name + "' expects "
                    + symbol.fieldTypes.size() + " arguments, got " + args.size() + ".");
            return new TypeRef(symbol.name, false);
        }

        for (int i = 0; i < args.size(); i++) {
            TypeRef actual = inferType(args.get(i));
            TypeRef expected = symbol.fieldTypes.get(i);
            if (!isStrictlyAssignable(expected, actual)) {
                addArgumentError("Collection constructor '" + symbol.name + "' argument " + (i + 1)
                        + " expects " + expected + " but got " + actual + ".");
            }
        }

        return new TypeRef(symbol.name, false);
    }

    private TypeRef inferType(ASTNode node) {
        if (node == null) {
            return TYPE_VOID;
        }

        if (node instanceof NumberNode) {
            return TYPE_INT;
        }
        if (node instanceof FloatNode) {
            return TYPE_FLOAT;
        }
        if (node instanceof BoolNode) {
            return TYPE_BOOL;
        }
        if (node instanceof StringNode) {
            return TYPE_STRING;
        }
        if (node instanceof IdentifierNode idNode) {
            VariableSymbol symbol = resolveVariable(idNode.value);
            if (symbol == null) {
                addScopeError("Use of undeclared variable '" + idNode.value + "'.");
                return TYPE_ERROR;
            }
            return symbol.type;
        }
        if (node instanceof VarDeclarationNode declarationNode) {
            return parseType(declarationNode.type, declarationNode.isArray);
        }
        if (node instanceof AssignmentNode assignmentNode) {
            return inferType(assignmentNode.target);
        }
        if (node instanceof UnaryNode unaryNode) {
            TypeRef innerType = inferType(unaryNode.child);
            if (!(TYPE_BOOL.equals(innerType) || isNumeric(innerType) || TYPE_ERROR.equals(innerType))) {
                addOperatorError("Unary operator cannot be applied to type " + innerType + ".");
                return TYPE_ERROR;
            }
            return innerType;
        }
        if (node instanceof ArrayCreateNode arrayCreateNode) {
            TypeRef sizeType = inferType(arrayCreateNode.size);
            if (!TYPE_INT.equals(sizeType) && !TYPE_ERROR.equals(sizeType)) {
                addTypeError("Array size must be int, got " + sizeType + ".");
            }
            if (!isKnownTypeName(arrayCreateNode.type)) {
                addCollectionError("Unknown array element type '" + arrayCreateNode.type + "'.");
                return TYPE_ERROR;
            }
            return new TypeRef(arrayCreateNode.type, true);
        }
        if (node instanceof ArrayAccessNode arrayAccessNode) {
            TypeRef arrayType = inferType(arrayAccessNode.arrayId);
            TypeRef indexType = inferType(arrayAccessNode.arrayElement);

            if (!TYPE_INT.equals(indexType) && !indexType.equals(TYPE_ERROR)) {
                addTypeError("Array index must be int, got " + indexType + ".");
            }

            if (arrayType.isArray) {
                return new TypeRef(arrayType.name, false);
            }

            if (!arrayType.equals(TYPE_ERROR)) {
                addTypeError("Cannot index non-array expression of type " + arrayType + ".");
            }
            return TYPE_ERROR;
        }
        if (node instanceof FieldAccessNode) {
            // Collection field typing can be added later; keep as unknown for skeleton.
            return TYPE_ERROR;
        }
        if (node instanceof FunctionCallNode callNode) {
            FunctionSymbol function = functions.get(callNode.functionId);
            if (function == null) {
                addScopeError("Call to undefined function '" + callNode.functionId + "'.");
                return TYPE_ERROR;
            }

            List<ASTNode> args = callNode.arguments == null ? List.of() : callNode.arguments;

            if (args.size() != function.parameterTypes.size()) {
                addArgumentError("Function '" + function.name + "' expects "
                        + function.parameterTypes.size() + " arguments, got "
                        + args.size() + ".");
            }

            int toCheck = Math.min(args.size(), function.parameterTypes.size());
            for (int i = 0; i < toCheck; i++) {
                TypeRef actual = inferType(args.get(i));
                TypeRef expected = function.parameterTypes.get(i);
                if (!isParameterAssignable(expected, actual)) {
                    addArgumentError("Argument " + (i + 1) + " of function '" + function.name
                            + "' expects " + expected + " but got " + actual + ".");
                }
            }

            return function.returnType;
        }
        if (node instanceof FieldAccessNode fieldAccessNode) {
            TypeRef objectType = inferType(fieldAccessNode.objectId);

            if (objectType.equals(TYPE_ERROR)) {
                return TYPE_ERROR;
            }
            if (objectType.isArray) {
                addTypeError("Cannot access field '" + fieldAccessNode.fields + "' on array type " + objectType + ".");
                return TYPE_ERROR;
            }

            CollectionSymbol collection = collections.get(objectType.name);
            if (collection == null) {
                addTypeError("Cannot access field '" + fieldAccessNode.fields + "' on non-collection type " + objectType + ".");
                return TYPE_ERROR;
            }

            TypeRef fieldType = collection.getFieldType(fieldAccessNode.fields);
            if (fieldType == null) {
                addCollectionError("Collection '" + collection.name + "' has no field '" + fieldAccessNode.fields + "'.");
                return TYPE_ERROR;
            }

            return fieldType;
        }
        if (node instanceof CollectionDefNode collectionNode) {
            if (looksLikeCollectionTypeDeclaration(collectionNode)) {
                return TYPE_VOID;
            }
            return checkCollectionConstructor(collectionNode);
        }
        if (node instanceof OperationNode opNode) {
            TypeRef left = inferType(opNode.left);
            TypeRef right = inferType(opNode.right);
            String operator = opNode.operator;

            if (TYPE_ERROR.equals(left) || TYPE_ERROR.equals(right)) {
                return TYPE_ERROR;
            }

            if ("&&".equals(operator) || "||".equals(operator)) {
                if (!TYPE_BOOL.equals(left) || !TYPE_BOOL.equals(right)) {
                    addOperatorError("Logical operator '" + operator + "' requires bool operands (got "
                            + left + " and " + right + ").");
                    return TYPE_ERROR;
                }
                return TYPE_BOOL;
            }

            if ("+".equals(operator) || "-".equals(operator) || "*".equals(operator)
                    || "/".equals(operator) || "%".equals(operator)) {
                if (!isNumeric(left) || !isNumeric(right)) {
                    addOperatorError("Arithmetic operator '" + operator + "' requires numeric operands (got "
                            + left + " and " + right + ").");
                    return TYPE_ERROR;
                }
                if (!left.equals(right)) {
                    addOperatorError("Arithmetic operator '" + operator + "' requires the same numeric type on both sides (got "
                            + left + " and " + right + ").");
                    return TYPE_ERROR;
                }
                return left;
            }

            Set<String> relational = Set.of("<", "<=", ">", ">=");
            Set<String> equality = Set.of("==", "=/=");
            if (relational.contains(operator)) {
                if (!isNumeric(left) || !isNumeric(right) || !left.equals(right)) {
                    addOperatorError("Relational operator '" + operator + "' requires same numeric operand types (got "
                            + left + " and " + right + ").");
                    return TYPE_ERROR;
                }
                return TYPE_BOOL;
            }
            if (equality.contains(operator)) {
                if (!left.equals(right)) {
                    addOperatorError("Equality operator '" + operator + "' requires operands of the same type (got "
                            + left + " and " + right + ").");
                    return TYPE_ERROR;
                }
                return TYPE_BOOL;
            }

            if (!left.equals(right) && !(isNumeric(left) && isNumeric(right))) {
                addOperatorError("Comparison between incompatible types " + left + " and " + right + ".");
                return TYPE_ERROR;
            }
            return TYPE_BOOL;
        }

        return TYPE_ERROR;
    }

    @Override
    public void visit(ProgramNode node) {
        visitChildren(node);
    }

    @Override
    public void visit(BlockNode node) {
        enterScope();
        visitChildren(node);
        exitScope();
    }

    @Override
    public void visit(VarDeclarationNode node) {
        TypeRef declaredType = parseType(node.type, node.isArray);
        declareVariable(node.idNode, declaredType, node.isFinal);

        if (node.valueNode != null) {
            ASTNode initializerExpression = node.valueNode;
            if (node.valueNode instanceof AssignmentNode assignmentNode) {
                initializerExpression = assignmentNode.value;
            }

            TypeRef initializerType = inferType(initializerExpression);
            if (!isStrictlyAssignable(declaredType, initializerType)) {
                addTypeError("Cannot assign expression of type " + initializerType
                        + " to variable '" + node.idNode + "' of type " + declaredType + ".");
            }

            if (!(node.valueNode instanceof AssignmentNode)) {
                node.valueNode.accept(this);
            } else if (initializerExpression != null) {
                initializerExpression.accept(this);
            }
        }

    }

    @Override
    public void visit(AssignmentNode node) {
        if (node.target instanceof IdentifierNode idNode) {
            VariableSymbol symbol = resolveVariable(idNode.value);
            if (symbol == null) {
                addScopeError("Assignment to undeclared variable '" + idNode.value + "'.");
            } else if (symbol.isFinal) {
                addTypeError("Cannot assign to final variable '" + idNode.value + "'.");
            }
        }

        TypeRef leftType = inferType(node.target);
        TypeRef rightType = inferType(node.value);
        if (!isStrictlyAssignable(leftType, rightType)) {
            addTypeError("Type mismatch in assignment: expected " + leftType + ", got " + rightType + ".");
        }

        node.target.accept(this);
        node.value.accept(this);
    }

    // leafs
    @Override public void visit(NumberNode node) {}
    @Override public void visit(FloatNode node) {}
    @Override public void visit(StringNode node) {}
    @Override public void visit(BoolNode node) {}
    @Override
    public void visit(IdentifierNode node) {
        if (resolveVariable(node.value) == null) {
            addScopeError("Use of undeclared variable '" + node.value + "'.");
        }
    }

    @Override
    public void visit(OperationNode node) {
        inferType(node);
        if (node.left != null) node.left.accept(this);
        if (node.right != null) node.right.accept(this);
    }

    @Override
    public void visit(UnaryNode node) {
        inferType(node);
        if (node.child != null) node.child.accept(this);
    }

    @Override
    public void visit(FunctionDefNode node) {
        List<TypeRef> parameterTypes = new ArrayList<>();
        if (node.arguments != null) {
            for (ASTNode argument : node.arguments) {
                if (argument instanceof VarDeclarationNode varDeclarationNode) {
                    parameterTypes.add(parseType(varDeclarationNode.type, varDeclarationNode.isArray));
                }
            }
        }

        TypeRef returnType = parseType(node.returnType, false);
        if (functions.containsKey(node.functionName)) {
            addScopeError("Redeclaration of function '" + node.functionName + "'.");
        } else {
            functions.put(node.functionName, new FunctionSymbol(node.functionName, returnType, parameterTypes));
        }

        enterScope();
        if (node.arguments != null) {
            for (ASTNode argument : node.arguments) {
                if (argument instanceof VarDeclarationNode varDeclarationNode) {
                    declareVariable(
                            varDeclarationNode.idNode,
                            parseType(varDeclarationNode.type, varDeclarationNode.isArray),
                            varDeclarationNode.isFinal
                    );
                } else {
                    argument.accept(this);
                }
            }
        }

        TypeRef previousReturnType = currentFunctionReturnType;
        currentFunctionReturnType = returnType;
        if (node.functionBlock != null) {
            node.functionBlock.accept(this);
        }
        currentFunctionReturnType = previousReturnType;
        exitScope();

    }

    @Override
    public void visit(FunctionCallNode node) {
        inferType(node);
        if (node.arguments != null) {
            for (ASTNode argument : node.arguments) {
                argument.accept(this);
            }
        }

    }

    @Override
    public void visit(ReturnNode node) {
        if (currentFunctionReturnType == null) {
            addReturnError("Return statement used outside of a function.");
            if (node.returnValue != null) {
                node.returnValue.accept(this);
            }
            return;
        }

        TypeRef actualType = node.returnValue == null ? TYPE_VOID : inferType(node.returnValue);
        if (!isStrictlyAssignable(currentFunctionReturnType, actualType)) {
            addReturnError("Invalid return type: expected " + currentFunctionReturnType + ", got " + actualType + ".");
        }

        if (node.returnValue != null) {
            node.returnValue.accept(this);
        }

    }

    @Override
    public void visit(IfNode node) {
        TypeRef conditionType = inferType(node.condition);
        if (!TYPE_BOOL.equals(conditionType) && !conditionType.equals(TYPE_ERROR)) {
            addMissingConditionError("If condition must be bool, got " + conditionType + ".");
        }

        if (node.condition != null) node.condition.accept(this);
        if (node.trueExpression != null) node.trueExpression.accept(this);
        if (node.falseExpression != null) node.falseExpression.accept(this);

    }

    @Override
    public void visit(WhileNode node) {
        TypeRef conditionType = inferType(node.condition);
        if (!TYPE_BOOL.equals(conditionType) && !conditionType.equals(TYPE_ERROR)) {
            addMissingConditionError("While condition must be bool, got " + conditionType + ".");
        }

        if (node.condition != null) node.condition.accept(this);
        if (node.loopBlock != null) node.loopBlock.accept(this);

    }

    @Override
    public void visit(ForNode node) {
        enterScope();

        if (node.init != null) node.init.accept(this);

        TypeRef startType = node.start == null ? TYPE_ERROR : inferType(node.start);
        TypeRef endType = node.end == null ? TYPE_ERROR : inferType(node.end);
        TypeRef stepType = node.step == null ? TYPE_ERROR : inferType(node.step);

        if (!isNumeric(startType) && !startType.equals(TYPE_ERROR)) {
            addTypeError("For start expression must be numeric, got " + startType + ".");
        }
        if (!isNumeric(endType) && !endType.equals(TYPE_ERROR)) {
            addTypeError("For end expression must be numeric, got " + endType + ".");
        }
        if (!isNumeric(stepType) && !stepType.equals(TYPE_ERROR)) {
            addTypeError("For step expression must be numeric, got " + stepType + ".");
        }

        if (node.start != null) node.start.accept(this);
        if (node.end != null) node.end.accept(this);
        if (node.step != null) node.step.accept(this);
        if (node.loopBlock != null) node.loopBlock.accept(this);

        exitScope();

    }

    @Override
    public void visit(ArrayCreateNode node) {
        inferType(node);
        if (node.size != null) node.size.accept(this);

    }

    @Override
    public void visit(ArrayAccessNode node) {
        inferType(node);
        if (node.arrayId != null) node.arrayId.accept(this);
        if (node.arrayElement != null) node.arrayElement.accept(this);

    }

    @Override
    public void visit(FieldAccessNode node) {
        if (node.objectId != null) node.objectId.accept(this);

    }

    @Override
    public void visit(CollectionDefNode node) {
        if (!looksLikeCollectionTypeDeclaration(node)) {
            checkCollectionConstructor(node);
            visitChildren(node);
            return;
        }

        String name = node.collectionName;
        if (name == null || name.isEmpty()) {
            addCollectionError("Collection name cannot be empty.");
            return;
        }

        if (!Character.isUpperCase(name.charAt(0))) {
            addCollectionError("Collection name '" + name + "' must start with a capital letter.");
        }

        String lowerName = name.toLowerCase();
        if (RESERVED_WORDS.contains(lowerName)) {
            addCollectionError("Collection name '" + name + "' cannot overwrite a keyword or built-in type.");
        }

        if (collections.containsKey(name)) {
            addCollectionError("Collection '" + name + "' is already defined.");
            return;
        }

        List<String> fieldNames = new ArrayList<>();
        List<TypeRef> fieldTypes = new ArrayList<>();
        Set<String> seenFieldNames = new HashSet<>();
        List<ASTNode> fields = node.collectionFields == null ? List.of() : node.collectionFields;
        for (ASTNode field : fields) {
            if (!(field instanceof VarDeclarationNode declarationNode)) {
                addCollectionError("Invalid field declaration in collection '" + name + "'.");
                continue;
            }

            if (seenFieldNames.contains(declarationNode.idNode)) {
                addCollectionError("Duplicate field '" + declarationNode.idNode + "' in collection '" + name + "'.");
            } else {
                seenFieldNames.add(declarationNode.idNode);
                fieldNames.add(declarationNode.idNode);
            }

            fieldTypes.add(parseType(declarationNode.type, declarationNode.isArray));
        }

        collections.put(name, new CollectionSymbol(name, fieldNames, fieldTypes));

    }

    @Override
    public void visit(CollectionCreationNode node) {
        visitChildren(node);

    }

    @Override
    public void visit(ASTNode node) {
        visitChildren(node);

    }
}
