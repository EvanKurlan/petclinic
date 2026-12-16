/*
 * Copyright 2002-2017 the original author or authors.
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
package org.springframework.samples.petclinic.service;

import java.util.Collection;

import org.springframework.dao.DataAccessException;
import org.springframework.samples.petclinic.model.Pet;
import org.springframework.samples.petclinic.model.Visit;
import org.springframework.samples.petclinic.model.VisitStatus;

/**
 * Visit operations only, so Visit callers need not depend on the whole
 * {@link ClinicService} facade. See docs/adr/ADR-001-week-07-architecture.md.
 */
public interface VisitService {

	Collection<Visit> findVisitsByPetId(int petId);
	/** Existence check for CR-02 (unknown pet -> 404); already implemented by ClinicServiceImpl. */
	Pet findPetById(int id) throws DataAccessException;
	Visit findVisitById(int visitId) throws DataAccessException;
	Collection<Visit> findAllVisits() throws DataAccessException;
	void saveVisit(Visit visit) throws DataAccessException;
	void deleteVisit(Visit visit) throws DataAccessException;
	/**
	 * CR-03: apply a lifecycle status change owned by {@link Visit#changeStatus(VisitStatus)} and save it.
	 *
	 * @return the updated visit, or {@code null} if no visit has that id
	 * @throws org.springframework.samples.petclinic.model.InvalidVisitStatusTransitionException
	 *         if the change is forbidden (nothing is saved)
	 */
	Visit changeVisitStatus(int visitId, VisitStatus requestedStatus) throws DataAccessException;

}
