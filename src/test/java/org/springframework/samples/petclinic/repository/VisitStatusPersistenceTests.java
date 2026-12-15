package org.springframework.samples.petclinic.repository;

import static org.assertj.core.api.Assertions.assertThat;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.samples.petclinic.model.Visit;
import org.springframework.samples.petclinic.model.VisitStatus;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;
import org.springframework.transaction.annotation.Transactional;

/**
 * Representative HSQLDB save/reload check for CR-03 visit status (Spring Data JPA profile).
 */
@SpringBootTest
@RunWith(SpringJUnit4ClassRunner.class)
@ActiveProfiles("spring-data-jpa, hsqldb")
public class VisitStatusPersistenceTests {

    @Autowired
    private VisitRepository visitRepository;

    @PersistenceContext
    private EntityManager entityManager;

    @Test
    @Transactional
    public void changedStatusSurvivesSaveAndReload() {
        Visit visit = this.visitRepository.findById(1);
        assertThat(visit.getStatus()).isEqualTo(VisitStatus.SCHEDULED);

        visit.changeStatus(VisitStatus.COMPLETED);
        this.visitRepository.save(visit);
        this.entityManager.flush();
        this.entityManager.clear();

        Visit reloaded = this.visitRepository.findById(1);
        assertThat(reloaded.getStatus()).isEqualTo(VisitStatus.COMPLETED);
        Object storedValue = this.entityManager
            .createNativeQuery("SELECT status FROM visits WHERE id = 1")
            .getSingleResult();
        assertThat(storedValue).isEqualTo("COMPLETED");
    }

}
