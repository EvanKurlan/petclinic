package org.springframework.samples.petclinic.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.samples.petclinic.model.InvalidVisitStatusTransitionException;
import org.springframework.samples.petclinic.model.Visit;
import org.springframework.samples.petclinic.model.VisitStatus;
import org.springframework.samples.petclinic.repository.OwnerRepository;
import org.springframework.samples.petclinic.repository.PetRepository;
import org.springframework.samples.petclinic.repository.PetTypeRepository;
import org.springframework.samples.petclinic.repository.SpecialtyRepository;
import org.springframework.samples.petclinic.repository.VetRepository;
import org.springframework.samples.petclinic.repository.VisitRepository;

/**
 * Focused coordination tests for {@link VisitService#changeVisitStatus(int, VisitStatus)}:
 * lookup, delegation to the Visit-owned lifecycle rule, and save. The transition matrix
 * itself is owned by VisitLifecycleTests.
 */
@RunWith(MockitoJUnitRunner.class)
public class VisitServiceTests {

    @Mock private PetRepository petRepository;
    @Mock private VetRepository vetRepository;
    @Mock private OwnerRepository ownerRepository;
    @Mock private VisitRepository visitRepository;
    @Mock private SpecialtyRepository specialtyRepository;
    @Mock private PetTypeRepository petTypeRepository;

    private VisitService visitService;

    @Before
    public void setUp() {
        this.visitService = new ClinicServiceImpl(petRepository, vetRepository, ownerRepository,
            visitRepository, specialtyRepository, petTypeRepository);
    }

    @Test
    public void changeVisitStatusAppliesAllowedChangeAndSaves() {
        Visit visit = new Visit();
        when(this.visitRepository.findById(1)).thenReturn(visit);

        Visit result = this.visitService.changeVisitStatus(1, VisitStatus.COMPLETED);

        assertThat(result).isSameAs(visit);
        assertThat(result.getStatus()).isEqualTo(VisitStatus.COMPLETED);
        verify(this.visitRepository).save(visit);
    }

    @Test
    public void changeVisitStatusReturnsNullForMissingVisitWithoutSaving() {
        when(this.visitRepository.findById(99)).thenReturn(null);

        Visit result = this.visitService.changeVisitStatus(99, VisitStatus.COMPLETED);

        assertThat(result).isNull();
        verify(this.visitRepository, never()).save(any(Visit.class));
    }

    @Test
    public void changeVisitStatusDoesNotSaveRejectedChange() {
        Visit visit = new Visit();
        visit.changeStatus(VisitStatus.COMPLETED);
        when(this.visitRepository.findById(1)).thenReturn(visit);

        Throwable thrown = catchThrowable(() -> this.visitService.changeVisitStatus(1, VisitStatus.SCHEDULED));

        assertThat(thrown).isInstanceOf(InvalidVisitStatusTransitionException.class);
        assertThat(visit.getStatus()).isEqualTo(VisitStatus.COMPLETED);
        verify(this.visitRepository, never()).save(any(Visit.class));
    }

}
