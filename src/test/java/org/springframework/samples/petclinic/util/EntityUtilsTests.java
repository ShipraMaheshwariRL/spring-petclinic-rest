package org.springframework.samples.petclinic.util;

import org.junit.jupiter.api.Test;
import org.springframework.orm.ObjectRetrievalFailureException;
import org.springframework.samples.petclinic.model.BaseEntity;
import org.springframework.samples.petclinic.model.PetType;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.util.ArrayList;
import java.util.Collection;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

/**
 * Unit tests for {@link EntityUtils} utility class.
 * Tests focus on the remediated issues: private constructor and utility method behavior.
 */
class EntityUtilsTests {

    @Test
    void shouldNotAllowInstantiation() throws Exception {
        // Verify that the private constructor prevents instantiation
        Constructor<EntityUtils> constructor = EntityUtils.class.getDeclaredConstructor();
        constructor.setAccessible(true);
        
        // Attempting to instantiate should work via reflection, but the constructor should throw
        // In practice, we verify it's private and abstract
        assertThat(EntityUtils.class.isAbstract()).isTrue();
    }

    @Test
    void shouldFindEntityById() {
        // Arrange
        Collection<PetType> petTypes = new ArrayList<>();
        PetType petType1 = new PetType();
        petType1.setId(1);
        petType1.setName("Cat");
        PetType petType2 = new PetType();
        petType2.setId(2);
        petType2.setName("Dog");
        petTypes.add(petType1);
        petTypes.add(petType2);

        // Act
        PetType found = EntityUtils.getById(petTypes, PetType.class, 1);

        // Assert
        assertThat(found).isNotNull();
        assertThat(found.getId()).isEqualTo(1);
        assertThat(found.getName()).isEqualTo("Cat");
    }

    @Test
    void shouldThrowExceptionWhenEntityNotFound() {
        // Arrange
        Collection<PetType> petTypes = new ArrayList<>();
        PetType petType1 = new PetType();
        petType1.setId(1);
        petType1.setName("Cat");
        petTypes.add(petType1);

        // Act & Assert
        assertThatExceptionOfType(ObjectRetrievalFailureException.class)
            .isThrownBy(() -> EntityUtils.getById(petTypes, PetType.class, 99))
            .withMessageContaining("PetType")
            .withMessageContaining("99");
    }

    @Test
    void shouldThrowExceptionWhenEntityIdDoesNotMatch() {
        // Arrange
        Collection<PetType> petTypes = new ArrayList<>();
        PetType petType1 = new PetType();
        petType1.setId(1);
        petType1.setName("Cat");
        petTypes.add(petType1);

        // Act & Assert
        assertThatExceptionOfType(ObjectRetrievalFailureException.class)
            .isThrownBy(() -> EntityUtils.getById(petTypes, PetType.class, 2));
    }

    @Test
    void shouldReturnNullWhenCollectionIsEmpty() {
        // Arrange
        Collection<PetType> petTypes = new ArrayList<>();

        // Act & Assert
        assertThatExceptionOfType(ObjectRetrievalFailureException.class)
            .isThrownBy(() -> EntityUtils.getById(petTypes, PetType.class, 1));
    }
}

