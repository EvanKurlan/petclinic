package org.springframework.samples.petclinic.model;

/**
 * Signals that a requested {@link VisitStatus} change is forbidden by the CR-03 lifecycle.
 */
public class InvalidVisitStatusTransitionException extends RuntimeException {

    public InvalidVisitStatusTransitionException(VisitStatus current, VisitStatus requested) {
        super("Cannot change visit status from " + current + " to " + requested);
    }

}
