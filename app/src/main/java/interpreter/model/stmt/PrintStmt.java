
package interpreter.model.stmt;

import java.util.Optional;


import interpreter.model.PrgState;
import interpreter.exceptions.MyException;
import interpreter.model.exp.IExp;
import interpreter.model.value.IValue;

public record PrintStmt(IExp exp) implements IStmt {

    @Override
    public Optional<PrgState> execute(PrgState state) throws MyException {
        var out = state.getOut();
        var symTable = state.getSymTable();

        IValue val = exp.eval(symTable, state.getHeap());
        out.add(val);

        return Optional.empty();
    }

    @Override
    public IStmt deepCopy(){
        return new PrintStmt(exp.deepCopy());
    }

    @Override
    public String toString(){
        return "print(" + exp + ");" + " => " + exp;
    }
}
