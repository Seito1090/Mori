package utils.Nodes;

import compiler.ASTNode;

import java.util.ArrayList;
import java.util.List;

public class ForNode extends ASTNode {
        public ASTNode init, start, end, step, loopBlock;
        public ForNode(ASTNode init, ASTNode start, ASTNode end, ASTNode step, ASTNode loopBlock){
            this.init = init;
            this.start = start;
            this.end = end;
            this.step = step;
            this.loopBlock = loopBlock;
        }

        @Override
        public String nodeName() {
            return "For";
        }

        @Override
        public List<ASTNode> children() {
            List<ASTNode> out = new ArrayList<>();
            if (init != null) out.add(init);
            if (start != null) out.add(start);
            if (end != null) out.add(end);
            if (step != null) out.add(step);
            if (loopBlock != null) out.add(loopBlock);
            return out;
        }

        @Override
        public void accept(compiler.Semantics.SemanticAnalyzer visitor) {
            visitor.visit(this);
        }
    }
