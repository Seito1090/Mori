package utils.Nodes;

import compiler.ASTNode;

import java.util.ArrayList;
import java.util.List;

public class FunctionCallNode extends ASTNode {
        public String functionId;
        public List<ASTNode> arguments;
        public FunctionCallNode(String functionId, List<ASTNode> arguments){this.functionId = functionId; this.arguments = arguments;}

        @Override
        public String nodeName() {
            return "FunctionCall, " + functionId;
        }

        @Override
        public List<ASTNode> children() {
            return arguments == null ? new ArrayList<>() : arguments;
        }

        @Override
        public void accept(compiler.Semantics.SemanticAnalyzer visitor) {
            visitor.visit(this);
        }
    }
