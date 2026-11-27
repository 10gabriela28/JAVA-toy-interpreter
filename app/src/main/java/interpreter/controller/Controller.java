
package interpreter.controller;

import java.util.ArrayList;
import java.util.Stack;
import java.util.List;
import java.util.Set;

import java.util.Collection;

import java.util.stream.*;
import java.util.concurrent.*;
import java.util.Optional;

import interpreter.repository.*;
import interpreter.model.PrgState;
import interpreter.model.stmt.*;
import interpreter.model.value.*;
import interpreter.model.adt.*;
import interpreter.exceptions.*;

import static interpreter.controller.GarbageCollector.*;

public class Controller {
    private IRepository repo;
    private boolean display = true;
    private ExecutorService executor;

    private void display(PrgState state) {
        if (display) {
            System.out.println(state);
        }
    }

    private void collectGarbage(List<PrgState> prgList) {
        Set<Integer> roots = getAddrFromSymTable(prgList.stream()
                .flatMap(p -> p.getSymTable().toMap().values().stream())
                .toList());                                  // the values of ALL SymTables
        IHeap heap = prgList.getFirst().getHeap();           // shared by all threads
        heap.setContent(safeGarbageCollector(roots, heap.getContent()));
    }

    public Controller(IRepository repo) {
        this.repo = repo;
    }

    public Controller(IRepository repo, boolean display) {
        this.repo = repo;
        this.display = display;
    }

    List<PrgState> removeCompletedPrg(List<PrgState> inPrgList){
        return inPrgList.stream()
                .filter(PrgState::isNotCompleted)
                .collect(Collectors.toList()); // a mutable list.
    }

    public void oneStepForAllPrg(List<PrgState> prgList) throws MyException, InterruptedException {
        for(PrgState prg : prgList) repo.logPrgStateExec(prg); // before the step.

        List<Callable<Optional<PrgState>>> callList = prgList.stream()
                .map(p -> (Callable<Optional<PrgState>>) p::oneStep)
                .toList();

        List<PrgState> newPrgList = new ArrayList<>();
        for(Future<Optional<PrgState>> future : executor.invokeAll(callList)) {
            try{
                future.get().ifPresent(newPrgList::add); // a new thread?
            } catch(ExecutionException e){ // if a statement failed.
                if(e.getCause() instanceof MyException me) { throw me; }
                throw new MyException("unexpected error!\n " + e.getCause());
            }
        }
        prgList.addAll(newPrgList); // the new threads.

        for(PrgState prg : prgList) repo.logPrgStateExec(prg); // after the step.
        repo.setPrgList(prgList);
    }

//    public PrgState oneStep(PrgState state) throws MyException {
//        var stack = state.getExeStack();
//        if (stack.isEmpty()) {
//            throw new StatementException("program state stack is empty");
//        }
//        IStmt crtStmt = stack.pop();
//        return crtStmt.execute(state);
//    } <- PURGED.


    public void allStep() throws MyException, InterruptedException {
        executor = Executors.newFixedThreadPool(2);
        try {
            List<PrgState> prgList = removeCompletedPrg(repo.getPrgList());
            while (!prgList.isEmpty()) {
                safeGarbageCollector(prgList);                     // section 2.7
                oneStepForAllPrg(prgList);
                prgList = removeCompletedPrg(repo.getPrgList());
            }
        } finally {
            executor.shutdownNow();                          // also after an error
        }
    }
}