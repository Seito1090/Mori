package utils.Nodes;

import compiler.ASTNode;

import java.util.ArrayList;
import java.util.List;

public class IfNode extends ASTNode {
        public ASTNode condition, trueExpression, falseExpression;
        public IfNode(ASTNode condition, ASTNode trueExpression){this.condition = condition; this.trueExpression = trueExpression;}
        public IfNode(ASTNode condition, ASTNode trueExpression, ASTNode falseExpression){this.condition = condition; this.trueExpression = trueExpression; this.falseExpression = falseExpression;}

        @Override
        public String nodeName() {
            return "If";
        }

        @Override
        public List<ASTNode> children() {
            List<ASTNode> out = new ArrayList<>();
            if (condition != null) out.add(condition);
            if (trueExpression != null) out.add(trueExpression);
            if (falseExpression != null) out.add(falseExpression);
            return out;
        }

        @Override
        public void accept(compiler.Semantics.SemanticAnalyzer visitor) {
            visitor.visit(this);
        }
    }
