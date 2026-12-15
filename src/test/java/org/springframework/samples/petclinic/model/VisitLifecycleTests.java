package org.springframework.samples.petclinic.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;

import org.junit.Test;

/**
 * Plain model tests for the CR-03 visit lifecycle rule owned by {@link Visit}.
 */
public class VisitLifecycleTests {

    @Test
    public void newVisitStartsScheduled() {
        Visit visit = new Visit();

        assertThat(visit.getStatus()).isEqualTo(VisitStatus.SCHEDULED);
    }

    @Test
    public void scheduledVisitCanBeCompleted() {
        Visit visit = new Visit();

        visit.changeStatus(VisitStatus.COMPLETED);

        assertThat(visit.getStatus()).isEqualTo(VisitStatus.COMPLETED);
    }

    @Test
    public void scheduledVisitCanBeCancelled() {
        Visit visit = new Visit();

        visit.changeStatus(VisitStatus.CANCELLED);

        assertThat(visit.getStatus()).isEqualTo(VisitStatus.CANCELLED);
    }

    @Test
    public void cancelledVisitCannotBeCompleted() {
        Visit visit = new Visit();
        visit.changeStatus(VisitStatus.CANCELLED);

        Throwable thrown = catchThrowable(() -> visit.changeStatus(VisitStatus.COMPLETED));

        assertThat(thrown).isInstanceOf(InvalidVisitStatusTransitionException.class);
        assertThat(visit.getStatus()).isEqualTo(VisitStatus.CANCELLED);
    }

    @Test
    public void completedVisitCannotReturnToScheduled() {
        Visit visit = new Visit();
        visit.changeStatus(VisitStatus.COMPLETED);

        Throwable thrown = catchThrowable(() -> visit.changeStatus(VisitStatus.SCHEDULED));

        assertThat(thrown).isInstanceOf(InvalidVisitStatusTransitionException.class);
        assertThat(visit.getStatus()).isEqualTo(VisitStatus.COMPLETED);
    }

    @Test
    public void requestingSameStatusIsNoOp() {
        Visit visit = new Visit();
        visit.changeStatus(VisitStatus.COMPLETED);

        Throwable thrown = catchThrowable(() -> visit.changeStatus(VisitStatus.COMPLETED));

        assertThat(thrown).isNull();
        assertThat(visit.getStatus()).isEqualTo(VisitStatus.COMPLETED);
    }

    @Test
    public void nullStatusIsRejected() {
        Visit visit = new Visit();

        Throwable thrown = catchThrowable(() -> visit.changeStatus(null));

        assertThat(thrown).isInstanceOf(IllegalArgumentException.class);
        assertThat(visit.getStatus()).isEqualTo(VisitStatus.SCHEDULED);
    }

}
