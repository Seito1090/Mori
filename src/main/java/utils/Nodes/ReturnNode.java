package utils.Nodes;

import compiler.ASTNode;

import java.util.ArrayList;
import java.util.List;

public class ReturnNode extends ASTNode {
        public ASTNode returnValue;
        public ReturnNode(ASTNode returnValue){this.returnValue = returnValue;}

        @Override
        public String nodeName() {
            return "Return";
        }

        @Override
        public List<ASTNode> children() {
            List<ASTNode> out = new ArrayList<>();
            if (returnValue != null) out.add(returnValue);
            return out;
        }

        @Override
        public void accept(compiler.Semantics.SemanticAnalyzer visitor) {
            visitor.visit(this);
        }
    }
