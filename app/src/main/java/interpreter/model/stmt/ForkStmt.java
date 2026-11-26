
package interpreter.model.stmt;

import java.util.Optional;

import interpreter.model.PrgState;
import interpreter.exceptions.*;
import interpreter.model.exp.*;
import interpreter.model.value.*;
import interpreter.model.adt.*;

public record ForkStmt(IStmt stmt) implements IStmt {
    @Override
    public Optional<PrgState> execute(PrgState state) throws MyException {
        PrgState child = new PrgState(new MyStack<>(),
                state.getSymTable().copy(),
                state.getOut(),
                state.getFileTable(),
                state.getHeap(),
                stmt);
        return Optional.of(child);
    }

    @Override
    public IStmt deepCopy() {
        return new ForkStmt(stmt.deepCopy());
    }

    @Override
    public String toString(){
        return "fork(" + stmt + ")";
    }

}
