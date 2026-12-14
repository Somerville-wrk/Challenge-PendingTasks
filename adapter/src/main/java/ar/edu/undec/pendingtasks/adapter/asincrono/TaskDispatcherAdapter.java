package ar.edu.undec.pendingtasks.adapter.asincrono;

import ar.edu.undec.pendingtasks.core.puerto.salida.TaskDispatcherPort;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.util.UUID;

@Component
public class TaskDispatcherAdapter implements TaskDispatcherPort {

    private final AsyncTaskExecutor asyncTaskExecutor;

    public TaskDispatcherAdapter(AsyncTaskExecutor asyncTaskExecutor) {
        this.asyncTaskExecutor = asyncTaskExecutor;
    }

    @Override
    public void despachar(UUID taskId) {
        if (TransactionSynchronizationManager.isActualTransactionActive()
                && TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    asyncTaskExecutor.ejecutarEnSegundoPlano(taskId);
                }
            });
            return;
        }
        asyncTaskExecutor.ejecutarEnSegundoPlano(taskId);
    }
}
