/*
 * Copyright 2016-2017 the original author or authors.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package org.springframework.samples.petclinic.rest;

import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.everyItem;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyZeroInteractions;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.samples.petclinic.model.InvalidVisitStatusTransitionException;
import org.springframework.samples.petclinic.model.Owner;
import org.springframework.samples.petclinic.model.Pet;
import org.springframework.samples.petclinic.model.PetType;
import org.springframework.samples.petclinic.model.Visit;
import org.springframework.samples.petclinic.model.VisitStatus;
import org.springframework.samples.petclinic.service.clinicService.ApplicationTestConfig;
import org.springframework.samples.petclinic.service.ClinicService;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;
import org.springframework.test.context.web.WebAppConfiguration;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import com.fasterxml.jackson.databind.ObjectMapper;

/**
 * Test class for {@link VisitRestController}
 *
 * @author Vitaliy Fedoriv
 */
@SpringBootTest
@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration(classes=ApplicationTestConfig.class)
@WebAppConfiguration
public class VisitRestControllerTests {

    @Autowired
    private VisitRestController visitRestController;

    @MockBean
    private ClinicService clinicService;

    private MockMvc mockMvc;

    private List<Visit> visits;

    @Before
    public void initVisits(){
    	this.mockMvc = MockMvcBuilders.standaloneSetup(visitRestController)
    			.setControllerAdvice(new ExceptionControllerAdvice())
    			.build();

    	visits = new ArrayList<Visit>();

    	Owner owner = new Owner();
    	owner.setId(1);
    	owner.setFirstName("Eduardo");
    	owner.setLastName("Rodriquez");
    	owner.setAddress("2693 Commerce St.");
    	owner.setCity("McFarland");
    	owner.setTelephone("6085558763");

    	PetType petType = new PetType();
    	petType.setId(2);
    	petType.setName("dog");

    	Pet pet = new Pet();
    	pet.setId(8);
    	pet.setName("Rosy");
    	pet.setBirthDate(new Date());
    	pet.setOwner(owner);
    	pet.setType(petType);


    	Visit visit = new Visit();
    	visit.setId(2);
    	visit.setPet(pet);
    	visit.setDate(new Date());
    	visit.setDescription("rabies shot");
    	visits.add(visit);

    	visit = new Visit();
    	visit.setId(3);
    	visit.setPet(pet);
    	visit.setDate(new Date());
    	visit.setDescription("neutered");
    	visits.add(visit);


    }

    @Test
    @WithMockUser(roles="OWNER_ADMIN")
    public void testGetVisitSuccess() throws Exception {
    	given(this.clinicService.findVisitById(2)).willReturn(visits.get(0));
        this.mockMvc.perform(get("/api/visits/2")
        	.accept(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(status().isOk())
            .andExpect(content().contentType("application/json;charset=UTF-8"))
            .andExpect(jsonPath("$.id").value(2))
            .andExpect(jsonPath("$.description").value("rabies shot"));
    }

    @Test
    @WithMockUser(roles="OWNER_ADMIN")
    public void testGetVisitNotFound() throws Exception {
    	given(this.clinicService.findVisitById(-1)).willReturn(null);
        this.mockMvc.perform(get("/api/visits/-1")
        	.accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(roles="OWNER_ADMIN")
    public void testGetAllVisitsSuccess() throws Exception {
    	given(this.clinicService.findAllVisits()).willReturn(visits);
        this.mockMvc.perform(get("/api/visits/")
        	.accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isOk())
            .andExpect(content().contentType("application/json;charset=UTF-8"))
        	.andExpect(jsonPath("$.[0].id").value(2))
        	.andExpect(jsonPath("$.[0].description").value("rabies shot"))
        	.andExpect(jsonPath("$.[1].id").value(3))
        	.andExpect(jsonPath("$.[1].description").value("neutered"));
    }

    @Test
    @WithMockUser(roles="OWNER_ADMIN")
    public void testGetAllVisitsNotFound() throws Exception {
    	visits.clear();
    	given(this.clinicService.findAllVisits()).willReturn(visits);
        this.mockMvc.perform(get("/api/visits/")
        	.accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNotFound());
    }

    // CR-02 regression checks (docs/openapi/week-08-visits.yaml)

    @Test
    @WithMockUser(roles="OWNER_ADMIN")
    public void testGetVisitsByPetIdSuccess() throws Exception {
    	Pet pet = visits.get(0).getPet();
    	given(this.clinicService.findPetById(8)).willReturn(pet);
    	given(this.clinicService.findVisitsByPetId(8)).willReturn(visits);
        this.mockMvc.perform(get("/api/visits").param("petId", "8")
        	.accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isOk())
            .andExpect(content().contentType("application/json;charset=UTF-8"))
            .andExpect(jsonPath("$", hasSize(2)))
            .andExpect(jsonPath("$[*].pet.id", everyItem(is(8))))
            .andExpect(jsonPath("$[*].id", contains(2, 3)));
        verify(this.clinicService, never()).findAllVisits();
    }

    @Test
    @WithMockUser(roles="OWNER_ADMIN")
    public void testGetVisitsByPetIdKnownPetWithoutVisits() throws Exception {
    	Pet pet = visits.get(0).getPet();
    	given(this.clinicService.findPetById(8)).willReturn(pet);
    	given(this.clinicService.findVisitsByPetId(8)).willReturn(new ArrayList<Visit>());
        this.mockMvc.perform(get("/api/visits").param("petId", "8")
        	.accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isOk())
            .andExpect(content().contentType("application/json;charset=UTF-8"))
            .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    @WithMockUser(roles="OWNER_ADMIN")
    public void testGetVisitsByPetIdUnknownPet() throws Exception {
    	given(this.clinicService.findPetById(999)).willReturn(null);
        this.mockMvc.perform(get("/api/visits").param("petId", "999")
        	.accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNotFound());
        verify(this.clinicService, never()).findVisitsByPetId(anyInt());
    }

    @Test
    @WithMockUser(roles="OWNER_ADMIN")
    public void testGetVisitsByPetIdMalformed() throws Exception {
        this.mockMvc.perform(get("/api/visits").param("petId", "not-a-number")
        	.accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isBadRequest());
        verifyZeroInteractions(this.clinicService);
    }

    @Test
    @WithMockUser(roles="OWNER_ADMIN")
    public void testGetAllVisitsWithoutPetIdReturnsFullCollection() throws Exception {
    	Pet otherPet = new Pet();
    	otherPet.setId(7);
    	otherPet.setName("Samantha");
    	otherPet.setBirthDate(new Date());
    	otherPet.setOwner(visits.get(0).getPet().getOwner());
    	otherPet.setType(visits.get(0).getPet().getType());
    	Visit otherVisit = new Visit();
    	otherVisit.setId(4);
    	otherVisit.setPet(otherPet);
    	otherVisit.setDate(new Date());
    	otherVisit.setDescription("spayed");
    	visits.add(otherVisit);
    	given(this.clinicService.findAllVisits()).willReturn(visits);
        this.mockMvc.perform(get("/api/visits")
        	.accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isOk())
            .andExpect(content().contentType("application/json;charset=UTF-8"))
            .andExpect(jsonPath("$", hasSize(3)))
            .andExpect(jsonPath("$[*].pet.id", contains(8, 8, 7)));
        verify(this.clinicService, never()).findVisitsByPetId(anyInt());
        verify(this.clinicService, never()).findPetById(anyInt());
    }

    @Test
    @WithMockUser(roles="OWNER_ADMIN")
    public void testGetVisitByIdIsNotAPetFilter() throws Exception {
    	// 8 is the fixture's pet ID; on /{visitId} it must still be treated as a visit ID
    	given(this.clinicService.findVisitById(8)).willReturn(null);
        this.mockMvc.perform(get("/api/visits/8")
        	.accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNotFound());
        verify(this.clinicService).findVisitById(8);
        verify(this.clinicService, never()).findVisitsByPetId(anyInt());
    }

    @Test
    @WithMockUser(roles="OWNER_ADMIN")
    public void testCreateVisitSuccess() throws Exception {
    	Visit newVisit = visits.get(0);
    	newVisit.setId(999);
    	ObjectMapper mapper = new ObjectMapper();
    	String newVisitAsJSON = mapper.writeValueAsString(newVisit);
    	System.out.println("newVisitAsJSON " + newVisitAsJSON);
    	this.mockMvc.perform(post("/api/visits/")
    		.content(newVisitAsJSON).accept(MediaType.APPLICATION_JSON_VALUE).contentType(MediaType.APPLICATION_JSON_VALUE))
    		.andExpect(status().isCreated());
    }

    @Test(expected = IOException.class)
    @WithMockUser(roles="OWNER_ADMIN")
    public void testCreateVisitError() throws Exception {
    	Visit newVisit = visits.get(0);
    	newVisit.setId(null);
    	newVisit.setPet(null);
    	ObjectMapper mapper = new ObjectMapper();
    	String newVisitAsJSON = mapper.writeValueAsString(newVisit);
    	this.mockMvc.perform(post("/api/visits/")
        		.content(newVisitAsJSON).accept(MediaType.APPLICATION_JSON_VALUE).contentType(MediaType.APPLICATION_JSON_VALUE))
        		.andExpect(status().isBadRequest());
     }

    @Test
    @WithMockUser(roles="OWNER_ADMIN")
    public void testCreateVisitWithEmptyDescriptionIsRejected() throws Exception {
		Visit invalidVisit = visits.get(0);
		invalidVisit.setDescription("");
		String invalidVisitAsJSON = new ObjectMapper().writeValueAsString(invalidVisit);
		this.mockMvc.perform(post("/api/visits/")
			.content(invalidVisitAsJSON).accept(MediaType.APPLICATION_JSON_VALUE).contentType(MediaType.APPLICATION_JSON_VALUE))
			.andExpect(status().isBadRequest())
			.andExpect(header().string("errors", containsString("\"fieldName\":\"description\"")));
		verify(this.clinicService, never()).saveVisit(any());
    }

    @Test
    @WithMockUser(roles="OWNER_ADMIN")
    public void testUpdateVisitSuccess() throws Exception {
    	given(this.clinicService.findVisitById(2)).willReturn(visits.get(0));
    	Visit newVisit = visits.get(0);
    	newVisit.setDescription("rabies shot test");
    	ObjectMapper mapper = new ObjectMapper();
    	String newVisitAsJSON = mapper.writeValueAsString(newVisit);
    	this.mockMvc.perform(put("/api/visits/2")
    		.content(newVisitAsJSON).accept(MediaType.APPLICATION_JSON_VALUE).contentType(MediaType.APPLICATION_JSON_VALUE))
        	.andExpect(content().contentType("application/json;charset=UTF-8"))
        	.andExpect(status().isNoContent());

    	this.mockMvc.perform(get("/api/visits/2")
           	.accept(MediaType.APPLICATION_JSON).contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(status().isOk())
            .andExpect(content().contentType("application/json;charset=UTF-8"))
            .andExpect(jsonPath("$.id").value(2))
            .andExpect(jsonPath("$.description").value("rabies shot test"));
    }

    @Test(expected = IOException.class)
    @WithMockUser(roles="OWNER_ADMIN")
    public void testUpdateVisitError() throws Exception {
    	Visit newVisit = visits.get(0);
    	newVisit.setPet(null);
    	ObjectMapper mapper = new ObjectMapper();
    	String newVisitAsJSON = mapper.writeValueAsString(newVisit);
    	this.mockMvc.perform(put("/api/visits/2")
    		.content(newVisitAsJSON).accept(MediaType.APPLICATION_JSON_VALUE).contentType(MediaType.APPLICATION_JSON_VALUE))
        	.andExpect(status().isBadRequest());
     }

    @Test
    @WithMockUser(roles="OWNER_ADMIN")
    public void testUpdateVisitWithEmptyDescriptionIsRejected() throws Exception {
		given(this.clinicService.findVisitById(2)).willReturn(visits.get(1));
		Visit invalidVisit = visits.get(0);
		invalidVisit.setDescription("");
		String invalidVisitAsJSON = new ObjectMapper().writeValueAsString(invalidVisit);
		this.mockMvc.perform(put("/api/visits/2")
			.content(invalidVisitAsJSON).accept(MediaType.APPLICATION_JSON_VALUE).contentType(MediaType.APPLICATION_JSON_VALUE))
			.andExpect(status().isBadRequest())
			.andExpect(header().string("errors", containsString("\"fieldName\":\"description\"")));
		verify(this.clinicService, never()).saveVisit(any());
    }

    @Test
    @WithMockUser(roles="OWNER_ADMIN")
    public void testDeleteVisitSuccess() throws Exception {
    	Visit newVisit = visits.get(0);
    	ObjectMapper mapper = new ObjectMapper();
    	String newVisitAsJSON = mapper.writeValueAsString(newVisit);
    	given(this.clinicService.findVisitById(2)).willReturn(visits.get(0));
    	this.mockMvc.perform(delete("/api/visits/2")
    		.content(newVisitAsJSON).accept(MediaType.APPLICATION_JSON_VALUE).contentType(MediaType.APPLICATION_JSON_VALUE))
        	.andExpect(status().isNoContent());
    }

    @Test
    @WithMockUser(roles="OWNER_ADMIN")
    public void testDeleteVisitError() throws Exception {
    	Visit newVisit = visits.get(0);
    	ObjectMapper mapper = new ObjectMapper();
    	String newVisitAsJSON = mapper.writeValueAsString(newVisit);
    	given(this.clinicService.findVisitById(-1)).willReturn(null);
    	this.mockMvc.perform(delete("/api/visits/-1")
    		.content(newVisitAsJSON).accept(MediaType.APPLICATION_JSON_VALUE).contentType(MediaType.APPLICATION_JSON_VALUE))
        	.andExpect(status().isNotFound());
    }

    // CR-03: PUT /api/visits/{visitId}/status (transition matrix itself is owned by VisitLifecycleTests)

    @Test
    @WithMockUser(roles="OWNER_ADMIN")
    public void testChangeVisitStatusSuccess() throws Exception {
		Visit visit = visits.get(0);
		visit.changeStatus(VisitStatus.COMPLETED);
		given(this.clinicService.changeVisitStatus(2, VisitStatus.COMPLETED)).willReturn(visit);
		this.mockMvc.perform(put("/api/visits/2/status")
			.content("{\"status\":\"COMPLETED\"}").accept(MediaType.APPLICATION_JSON_VALUE).contentType(MediaType.APPLICATION_JSON_VALUE))
			.andExpect(status().isOk())
			.andExpect(content().contentType("application/json;charset=UTF-8"))
			.andExpect(jsonPath("$.id").value(2))
			.andExpect(jsonPath("$.description").value("rabies shot"))
			.andExpect(jsonPath("$.status").value("COMPLETED"));
    }

    @Test
    @WithMockUser(roles="OWNER_ADMIN")
    public void testChangeVisitStatusForbiddenTransition() throws Exception {
		given(this.clinicService.changeVisitStatus(2, VisitStatus.SCHEDULED))
			.willThrow(new InvalidVisitStatusTransitionException(VisitStatus.COMPLETED, VisitStatus.SCHEDULED));
		this.mockMvc.perform(put("/api/visits/2/status")
			.content("{\"status\":\"SCHEDULED\"}").accept(MediaType.APPLICATION_JSON_VALUE).contentType(MediaType.APPLICATION_JSON_VALUE))
			.andExpect(status().isConflict())
			.andExpect(jsonPath("$.message").value("Cannot change visit status from COMPLETED to SCHEDULED"));
    }

    @Test
    @WithMockUser(roles="OWNER_ADMIN")
    public void testChangeVisitStatusVisitNotFound() throws Exception {
		given(this.clinicService.changeVisitStatus(99, VisitStatus.COMPLETED)).willReturn(null);
		this.mockMvc.perform(put("/api/visits/99/status")
			.content("{\"status\":\"COMPLETED\"}").accept(MediaType.APPLICATION_JSON_VALUE).contentType(MediaType.APPLICATION_JSON_VALUE))
			.andExpect(status().isNotFound());
		verify(this.clinicService).changeVisitStatus(99, VisitStatus.COMPLETED);
    }

    @Test
    @WithMockUser(roles="OWNER_ADMIN")
    public void testChangeVisitStatusMissingStatus() throws Exception {
		this.mockMvc.perform(put("/api/visits/2/status")
			.content("{}").accept(MediaType.APPLICATION_JSON_VALUE).contentType(MediaType.APPLICATION_JSON_VALUE))
			.andExpect(status().isBadRequest());
		verify(this.clinicService, never()).changeVisitStatus(anyInt(), any());
    }

    @Test
    @WithMockUser(roles="OWNER_ADMIN")
    public void testChangeVisitStatusUnsupportedStatus() throws Exception {
		this.mockMvc.perform(put("/api/visits/2/status")
			.content("{\"status\":\"FINISHED\"}").accept(MediaType.APPLICATION_JSON_VALUE).contentType(MediaType.APPLICATION_JSON_VALUE))
			.andExpect(status().isBadRequest());
		verify(this.clinicService, never()).changeVisitStatus(anyInt(), any());
    }

    @Test
    @WithMockUser(roles="OWNER_ADMIN")
    public void testChangeVisitStatusMalformedBody() throws Exception {
		this.mockMvc.perform(put("/api/visits/2/status")
			.content("not-json").accept(MediaType.APPLICATION_JSON_VALUE).contentType(MediaType.APPLICATION_JSON_VALUE))
			.andExpect(status().isBadRequest());
		verify(this.clinicService, never()).changeVisitStatus(anyInt(), any());
    }

}
