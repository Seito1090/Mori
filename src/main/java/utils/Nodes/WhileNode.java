package utils.Nodes;

import compiler.ASTNode;

import java.util.ArrayList;
import java.util.List;

public class WhileNode extends ASTNode {
        public ASTNode condition, loopBlock;
        public WhileNode(ASTNode condition, ASTNode loopBlock){this.condition = condition; this.loopBlock = loopBlock;}

        @Override
        public String nodeName() {
            return "While";
        }

        @Override
        public List<ASTNode> children() {
            List<ASTNode> out = new ArrayList<>();
            if (condition != null) out.add(condition);
            if (loopBlock != null) out.add(loopBlock);
            return out;
        }

        @Override
        public void accept(compiler.Semantics.SemanticAnalyzer visitor) {
            visitor.visit(this);
        }
    }
