package it.polimi.ingsw.Utils;

import org.junit.jupiter.api.Test;

import static junit.framework.Assert.assertEquals;

public class TestFSM {

        // Stato finto che traccia le chiamate
        static class TrackingState extends State<Void> {
            int entryCount = 0;
            int exitCount = 0;

            public TrackingState() { super(null); }

            @Override public void onEntry() { entryCount++; }
            @Override public void onExit()  { exitCount++; }
        }

        // FSM concreta minima per i test
        static class TestFSM extends FSM<TrackingState> {
            public TestFSM(TrackingState initial, TrackingState finalState) {
                super(initial, finalState);
            }
        }

        @Test
        void transitionChangesCurrentState() {
            TrackingState s1 = new TrackingState();
            TrackingState s2 = new TrackingState();
            TestFSM fsm = new TestFSM(s1, s2);
            fsm.addTransition(s1, TestEventBroker.TestEvent.class, s2);

            fsm.handleEvent(new TestEvent("sender"));

            assertEquals(s2, fsm.getCurrentState());
        }

        @Test
        void onExitAndOnEntryAreCalledOnTransition() {
            TrackingState s1 = new TrackingState();
            TrackingState s2 = new TrackingState();
            TestFSM fsm = new TestFSM(s1, s2);
            fsm.addTransition(s1, TestEvent.class, s2);

            fsm.handleEvent(new TestEvent("sender"));

            assertEquals(1, s1.exitCount);
            assertEquals(1, s2.entryCount);
        }

        @Test
        void unknownEventDoesNotChangeState() {
            TrackingState s1 = new TrackingState();
            TrackingState s2 = new TrackingState();
            TestFSM fsm = new TestFSM(s1, s2);
            // nessuna transizione registrata

            fsm.handleEvent(new TestEvent("sender"));

            assertEquals(s1, fsm.getCurrentState());
        }
}
