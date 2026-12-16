package org.springframework.samples.petclinic.rest;

import org.springframework.samples.petclinic.model.VisitStatus;

/**
 * Request body for {@code PUT /api/visits/{visitId}/status} (CR-03): {@code {"status":"COMPLETED"}}.
 */
public class VisitStatusRequest {

    private VisitStatus status;

    public VisitStatus getStatus() {
        return this.status;
    }

    public void setStatus(VisitStatus status) {
        this.status = status;
    }

}
