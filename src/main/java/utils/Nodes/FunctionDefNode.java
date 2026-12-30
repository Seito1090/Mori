package utils.Nodes;

import compiler.ASTNode;

import java.util.ArrayList;
import java.util.List;

public class FunctionDefNode extends ASTNode {
        public String functionName, returnType;
        public List<ASTNode> arguments;
        public ASTNode functionBlock;
        public FunctionDefNode(String functionName, List<ASTNode> arguments, String returnType, ASTNode functionBlock){this.functionName = functionName; this.arguments = arguments; this.returnType = returnType; this.functionBlock = functionBlock;}

        @Override
        public String nodeName() {
            return "FunctionDefinition, " + returnType + " " + functionName;
        }

        @Override
        public List<ASTNode> children() {
            List<ASTNode> out = new ArrayList<>();
            if (arguments != null) out.addAll(arguments);
            if (functionBlock != null) out.add(functionBlock);
            return out;
        }

        @Override
        public void accept(compiler.Semantics.SemanticAnalyzer visitor) {
            visitor.visit(this);
        }
    }
