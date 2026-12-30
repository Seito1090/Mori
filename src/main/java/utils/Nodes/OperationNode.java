package utils.Nodes;

import compiler.ASTNode;

import java.util.ArrayList;
import java.util.List;

public class OperationNode extends ASTNode {
        public ASTNode left;
        public ASTNode right;
        public String operator;
        public OperationNode(ASTNode left, ASTNode right, String operator){this.left = left; this.right = right; this.operator = operator;}

        @Override
        public String nodeName() {
            if ("&&".equals(operator) || "||".equals(operator)) {
                return "LogicalOperator, " + operator;
            }
            if ("+".equals(operator) || "-".equals(operator) || "*".equals(operator) || "/".equals(operator) || "%".equals(operator)) {
                return "ArithmeticOperator, " + operator;
            }
            return "ComparisonOperator, " + operator;
        }

        @Override
        public List<ASTNode> children() {
            List<ASTNode> out = new ArrayList<>();
            if (left != null) out.add(left);
            if (right != null) out.add(right);
            return out;
        }

        @Override
        public void accept(compiler.Semantics.SemanticAnalyzer visitor) {
            visitor.visit(this);
        }
    }
