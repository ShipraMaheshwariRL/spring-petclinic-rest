package org.springframework.samples.petclinic.rest.advice;

import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.MethodArgumentNotValidException;

import java.lang.reflect.Method;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * Unit tests for {@link ExceptionControllerAdvice}.
 * Tests focus on the remediated issue: StringBuilder usage instead of StringBuffer.
 */
class ExceptionControllerAdviceTests {

    private ExceptionControllerAdvice advice;
    private HttpServletRequest request;

    @BeforeEach
    void setUp() {
        advice = new ExceptionControllerAdvice();
        request = mock(HttpServletRequest.class);
        when(request.getRequestURL()).thenReturn(new StringBuffer("http://localhost:8080/api/test"));
    }

    @Test
    void shouldHandleGeneralException() {
        // Arrange
        Exception exception = new RuntimeException("Test exception");

        // Act
        ResponseEntity<ProblemDetail> response = advice.handleGeneralException(exception, request);

        // Assert
        assertThat(response).isNotNull();
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getTitle()).isEqualTo("RuntimeException");
        assertThat(response.getBody().getDetail()).isEqualTo("Test exception");
    }

    @Test
    void shouldHandleDataIntegrityViolationException() {
        // Arrange
        DataIntegrityViolationException exception = new DataIntegrityViolationException("Constraint violation");

        // Act
        ResponseEntity<ProblemDetail> response = advice.handleDataIntegrityViolationException(exception, request);

        // Assert
        assertThat(response).isNotNull();
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getTitle()).isEqualTo("DataIntegrityViolationException");
    }

    @Test
    void shouldHandleMethodArgumentNotValidException() {
        // Arrange
        MethodArgumentNotValidException exception = mock(MethodArgumentNotValidException.class);
        BindingResult bindingResult = mock(BindingResult.class);
        when(exception.getBindingResult()).thenReturn(bindingResult);
        when(bindingResult.hasErrors()).thenReturn(true);

        // Act
        ResponseEntity<ProblemDetail> response = advice.handleMethodArgumentNotValidException(exception, request);

        // Assert
        assertThat(response).isNotNull();
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody()).isNotNull();
    }

    @Test
    void shouldUseStringBuilderInDetailBuild() throws Exception {
        // Verify that detailBuild method accepts StringBuilder (not StringBuffer)
        Method method = ExceptionControllerAdvice.class.getDeclaredMethod(
            "detailBuild", Exception.class, HttpStatus.class, StringBuilder.class);
        
        assertThat(method).isNotNull();
        assertThat(method.getParameterTypes()[2]).isEqualTo(StringBuilder.class);
    }

    @Test
    void shouldHandleMethodArgumentNotValidExceptionWithoutErrors() {
        // Arrange
        MethodArgumentNotValidException exception = mock(MethodArgumentNotValidException.class);
        BindingResult bindingResult = mock(BindingResult.class);
        when(exception.getBindingResult()).thenReturn(bindingResult);
        when(bindingResult.hasErrors()).thenReturn(false);

        // Act
        ResponseEntity<ProblemDetail> response = advice.handleMethodArgumentNotValidException(exception, request);

        // Assert
        assertThat(response).isNotNull();
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody()).isNull();
    }
}

