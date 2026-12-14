package ar.edu.undec.pendingtasks.adapter.asincrono;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.util.UUID;

import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class TaskDispatcherAdapterTest {

    @Mock
    private AsyncTaskExecutor asyncTaskExecutor;

    private TaskDispatcherAdapter taskDispatcherAdapter;

    @BeforeEach
    void setUp() {
        taskDispatcherAdapter = new TaskDispatcherAdapter(asyncTaskExecutor);
    }

    @AfterEach
    void tearDown() {
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.clearSynchronization();
        }
        TransactionSynchronizationManager.setActualTransactionActive(false);
    }

    @Test
    void debeDespacharInmediatamenteCuandoNoHayTransaccionActiva() {
        UUID taskId = UUID.randomUUID();

        taskDispatcherAdapter.despachar(taskId);

        verify(asyncTaskExecutor).ejecutarEnSegundoPlano(taskId);
    }

    @Test
    void debeDiferirElDespachoHastaAfterCommitCuandoHayTransaccionActiva() {
        UUID taskId = UUID.randomUUID();
        TransactionSynchronizationManager.initSynchronization();
        TransactionSynchronizationManager.setActualTransactionActive(true);

        taskDispatcherAdapter.despachar(taskId);

        verify(asyncTaskExecutor, never()).ejecutarEnSegundoPlano(taskId);

        for (TransactionSynchronization synchronization : TransactionSynchronizationManager.getSynchronizations()) {
            synchronization.afterCommit();
        }

        verify(asyncTaskExecutor).ejecutarEnSegundoPlano(taskId);
    }
}
