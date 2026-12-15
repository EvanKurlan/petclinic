package org.springframework.samples.petclinic.rest;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;

import java.io.IOException;
import java.util.Date;

import org.junit.Before;
import org.junit.Test;
import org.springframework.samples.petclinic.model.Owner;
import org.springframework.samples.petclinic.model.Pet;
import org.springframework.samples.petclinic.model.PetType;
import org.springframework.samples.petclinic.model.Visit;
import org.springframework.samples.petclinic.model.VisitStatus;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;

/**
 * CR-03 status round-tripping through JacksonCustomVisitSerializer / JacksonCustomVisitDeserializer.
 */
public class VisitJsonTests {

    private final ObjectMapper mapper = new ObjectMapper();

    private Visit visit;

    @Before
    public void setUp() {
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

        this.visit = new Visit();
        this.visit.setId(2);
        this.visit.setPet(pet);
        this.visit.setDate(new Date());
        this.visit.setDescription("rabies shot");
    }

    @Test
    public void serializesStatusName() throws Exception {
        this.visit.changeStatus(VisitStatus.COMPLETED);

        JsonNode json = this.mapper.readTree(this.mapper.writeValueAsString(this.visit));

        assertThat(json.get("status").asText()).isEqualTo("COMPLETED");
        assertThat(json.get("description").asText()).isEqualTo("rabies shot");
    }

    @Test
    public void deserializesSuppliedStatus() throws Exception {
        ObjectNode json = visitJson();
        json.put("status", "CANCELLED");

        Visit read = this.mapper.treeToValue(json, Visit.class);

        assertThat(read.getStatus()).isEqualTo(VisitStatus.CANCELLED);
        assertThat(read.getDescription()).isEqualTo("rabies shot");
    }

    @Test
    public void deserializationKeepsScheduledDefaultWhenStatusOmitted() throws Exception {
        ObjectNode json = visitJson();
        json.remove("status");

        Visit read = this.mapper.treeToValue(json, Visit.class);

        assertThat(read.getStatus()).isEqualTo(VisitStatus.SCHEDULED);
    }

    @Test
    public void deserializationRejectsUnsupportedStatus() throws Exception {
        ObjectNode json = visitJson();
        json.put("status", "FINISHED");

        Throwable thrown = catchThrowable(() -> this.mapper.treeToValue(json, Visit.class));

        assertThat(thrown).isInstanceOf(IOException.class);
    }

    private ObjectNode visitJson() throws IOException {
        return (ObjectNode) this.mapper.readTree(this.mapper.writeValueAsString(this.visit));
    }

}
