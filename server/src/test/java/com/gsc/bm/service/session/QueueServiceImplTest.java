package com.gsc.bm.service.session;

import com.gsc.bm.service.session.model.QueuedPlayer;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static com.gsc.bm.service.session.QueueService.GameQueue.Q_FFA;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;

/** QI-3a (QI-R21): a queue never empties into a match without a human, and computers wait only beside a human. */
class QueueServiceImplTest {

    private static final QueuedPlayer COM = new QueuedPlayer("QueuedComPlayer", false);
    private final QueueServiceImpl queues = new QueueServiceImpl(mock(ConnectionsService.class));

    @Test
    void computersAloneNeitherQueueNorStartAMatch() {
        for (int i = 0; i < 5; i++) assertEquals(Optional.empty(), queues.joinQueue(COM, Q_FFA), "computer " + i);
        assertEquals(List.of(), queues.getUsersInQueue(Q_FFA));
        assertEquals(Optional.empty(), queues.flushQueue(Q_FFA));
    }

    @Test
    void besideAHumanComputersQueueAndTheQueueStarts() {
        QueuedPlayer alice = new QueuedPlayer("alice", true);
        assertEquals(Optional.empty(), queues.flushQueue(Q_FFA));
        queues.joinQueue(alice, Q_FFA);
        assertEquals(Optional.empty(), queues.flushQueue(Q_FFA), "one entry does not start");
        queues.joinQueue(COM, Q_FFA);
        assertEquals(List.of(alice, COM), queues.getUsersInQueue(Q_FFA));
        assertEquals(Optional.of(List.of(alice, COM)), queues.flushQueue(Q_FFA));
        assertEquals(List.of(), queues.getUsersInQueue(Q_FFA));
        queues.joinQueue(alice, Q_FFA);
        for (int i = 0; i < 3; i++) assertEquals(Optional.empty(), queues.joinQueue(COM, Q_FFA));
        assertEquals(Optional.of(List.of(alice, COM, COM, COM, COM)), queues.joinQueue(COM, Q_FFA), "five entries start by themselves");
    }

    @Test
    void whenTheLastHumanLeavesTheComputersGoAndCannotStart() {
        QueuedPlayer alice = new QueuedPlayer("alice", true);
        queues.joinQueue(alice, Q_FFA);
        queues.joinQueue(COM, Q_FFA);
        queues.joinQueue(COM, Q_FFA);
        queues.leaveAllQueues(alice);
        assertEquals(List.of(), queues.getUsersInQueue(Q_FFA));
        assertEquals(Optional.empty(), queues.flushQueue(Q_FFA));
    }
}
