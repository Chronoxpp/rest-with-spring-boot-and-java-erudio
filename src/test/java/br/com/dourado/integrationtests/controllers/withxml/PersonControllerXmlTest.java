package br.com.dourado.integrationtests.controllers.withxml;

import br.com.dourado.config.TestConfigs;
import br.com.dourado.integrationtests.dto.PersonDTO;
import br.com.dourado.integrationtests.testcontainers.AbstractIntegrationTest;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.dataformat.xml.XmlMapper;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.filter.log.LogDetail;
import io.restassured.filter.log.RequestLoggingFilter;
import io.restassured.filter.log.ResponseLoggingFilter;
import io.restassured.specification.RequestSpecification;
import org.junit.jupiter.api.*;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;

import java.util.List;

import static io.restassured.RestAssured.given;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.DEFINED_PORT)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class PersonControllerXmlTest extends AbstractIntegrationTest
{
  private static RequestSpecification specification;
  private static XmlMapper mapper;
  private static PersonDTO personDTO;

  @BeforeAll
  static void setUp()
  {
    mapper = new XmlMapper();
    mapper.disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES);
    personDTO = new PersonDTO();
  }

  @Test
  @Order(1)
  void createTest() throws JsonProcessingException
  {
    mockPerson();

    specification = new RequestSpecBuilder()
      .addHeader(TestConfigs.HEADER_PARAM_ORIGIN, TestConfigs.ORIGIN_ERUDIO)
      .setBasePath("/api/person/v1")
      .setPort(TestConfigs.SERVER_PORT)
      .addFilter(new RequestLoggingFilter(LogDetail.ALL))
      .addFilter(new ResponseLoggingFilter(LogDetail.ALL))
      .build();

    var content = given(specification)
      .contentType(MediaType.APPLICATION_XML_VALUE)
      .accept(MediaType.APPLICATION_XML_VALUE)
      .body(personDTO)
      .when()
        .post()
      .then()
        .statusCode(200)
        .contentType(MediaType.APPLICATION_XML_VALUE)
      .extract()
        .body()
          .asString();

    PersonDTO createdPerson = mapper.readValue(content, PersonDTO.class);

    personDTO = createdPerson;

    assertTrue(createdPerson.getId() > 0);

    assertNotNull(createdPerson.getFirstName());
    assertNotNull(createdPerson.getLastName());
    assertNotNull(createdPerson.getAddress());
    assertNotNull(createdPerson.getGender());

    assertTrue(createdPerson.getEnabled());
  }

  @Test
  @Order(2)
  void updateTest() throws JsonProcessingException
  {
    personDTO.setLastName("Name updated");

    var content = given(specification)
      .contentType(MediaType.APPLICATION_XML_VALUE)
      .accept(MediaType.APPLICATION_XML_VALUE)
      .body(personDTO)
      .when()
        .put()
      .then()
        .statusCode(200)
        .contentType(MediaType.APPLICATION_XML_VALUE)
      .extract()
        .body()
          .asString();

    PersonDTO createdPerson = mapper.readValue(content, PersonDTO.class);

    personDTO = createdPerson;

    assertTrue(createdPerson.getId() > 0);

    assertNotNull(createdPerson.getFirstName());
    assertNotNull(createdPerson.getLastName());
    assertNotNull(createdPerson.getAddress());
    assertNotNull(createdPerson.getGender());

    assertTrue(createdPerson.getEnabled());
  }

  @Test
  @Order(3)
  void findByIdTest() throws JsonProcessingException
  {
    var content = given(specification)
      .contentType(MediaType.APPLICATION_XML_VALUE)
      .accept(MediaType.APPLICATION_XML_VALUE)
      .pathParam("id", personDTO.getId())
      .when()
        .get("{id}")
      .then()
        .statusCode(200)
        .contentType(MediaType.APPLICATION_XML_VALUE)
      .extract()
        .body()
          .asString();

    PersonDTO createdPerson = mapper.readValue(content, PersonDTO.class);

    personDTO = createdPerson;

    assertTrue(createdPerson.getId() > 0);

    assertNotNull(createdPerson.getFirstName());
    assertNotNull(createdPerson.getLastName());
    assertNotNull(createdPerson.getAddress());
    assertNotNull(createdPerson.getGender());

    assertTrue(createdPerson.getEnabled());
  }

  @Test
  @Order(4)
  void disableTest() throws JsonProcessingException
  {
    var content = given(specification)
      .accept(MediaType.APPLICATION_XML_VALUE)
      .pathParam("id", personDTO.getId())
      .when()
        .patch("{id}")
      .then()
        .statusCode(200)
        .contentType(MediaType.APPLICATION_XML_VALUE)
      .extract()
        .body()
          .asString();

    PersonDTO createdPerson = mapper.readValue(content, PersonDTO.class);

    personDTO = createdPerson;

    assertTrue(createdPerson.getId() > 0);

    assertNotNull(createdPerson.getFirstName());
    assertNotNull(createdPerson.getLastName());
    assertNotNull(createdPerson.getAddress());
    assertNotNull(createdPerson.getGender());

    assertFalse(createdPerson.getEnabled());
  }

  @Test
  @Order(5)
  void deleteTest() throws JsonProcessingException
  {
    given(specification)
      .pathParam("id", personDTO.getId())
      .when()
        .delete("{id}")
      .then()
        .statusCode(204);
  }

  @Test
  @Order(6)
  void findAllTest() throws JsonProcessingException
  {
    var persons = given(specification)
      .accept(MediaType.APPLICATION_XML_VALUE)
      .when()
        .get()
      .then()
        .statusCode(200)
        .contentType(MediaType.APPLICATION_XML_VALUE)
      .extract()
        .body()
          .asString();

    List<PersonDTO> personsDto = mapper.readValue(
      persons,
      new TypeReference<List<PersonDTO>>() {}
    );

    //Person one
    PersonDTO personOne = personsDto.getFirst();

    assertTrue(personOne.getId() > 0);

    assertNotNull(personOne.getFirstName());
    assertNotNull(personOne.getLastName());
    assertNotNull(personOne.getAddress());
    assertNotNull(personOne.getGender());

    assertTrue(personOne.getEnabled());

    //Person four
    PersonDTO personFour = personsDto.get(4);

    assertTrue(personFour.getId() > 0);

    assertNotNull(personFour.getFirstName());
    assertNotNull(personFour.getLastName());
    assertNotNull(personFour.getAddress());
    assertNotNull(personFour.getGender());

    assertTrue(personFour.getEnabled());
  }

  private void mockPerson()
  {
    personDTO.setFirstName("FirstName");
    personDTO.setLastName("LastName");
    personDTO.setAddress("Address");
    personDTO.setGender("Gender");
    personDTO.setEnabled(true);
  }
}