package br.com.dourado.integrationtests.controllers.withyaml.mapper;

import io.restassured.mapper.ObjectMapper;
import io.restassured.mapper.ObjectMapperDeserializationContext;
import io.restassured.mapper.ObjectMapperSerializationContext;

public class YAMLMapper implements ObjectMapper
{
  private  ObjectMapper mapper;

  @Override
  public Object deserialize(ObjectMapperDeserializationContext context)
  {
    return null;
  }

  @Override
  public Object serialize(ObjectMapperSerializationContext context)
  {
    return null;
  }
}
