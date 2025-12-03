package com.telxira.smsportal.meta.util;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class JsonUtilTest {

    @Test
    void testToJson() {
        Person person = new Person("John", 30);
        String expectedJson = "{\"name\":\"John\",\"age\":30}";
        String jsonResult = JsonUtil.toJson(person);

        assertNotNull(jsonResult);
        assertEquals(expectedJson, jsonResult);
    }

    @Test
    void testFromJson() {
        String json = "{\"name\":\"John\",\"age\":30}";
        Person resultPerson = JsonUtil.fromJson(json, Person.class);

        assertNotNull(resultPerson);
        assertEquals("John", resultPerson.getName());
        assertEquals(30, resultPerson.getAge());
    }

    @Test
    void testToJsonFailure() {
        UnserializableClass objectOfUnserializableClazz = new UnserializableClass("blah blah");
        assertThrows(IllegalArgumentException.class, () -> JsonUtil.toJson(objectOfUnserializableClazz));
    }

    @Test
    void testFromJsonFailure() {
        String invalidJson = "{name:\"John\",age:30}"; // Missing quotation marks around field names
        assertThrows(IllegalArgumentException.class, () -> JsonUtil.fromJson(invalidJson, Person.class));
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    static class Person {
        private String name;
        private int age;
    }

    // class that can't be serialized, no default constructor, no getter method
    @AllArgsConstructor
    static class UnserializableClass {
        private String someAttribute;
    }
}
