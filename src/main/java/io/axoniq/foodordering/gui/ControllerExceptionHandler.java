package io.axoniq.foodordering.gui;

import io.axoniq.foodordering.coreapi.ProductDeselectionException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

@ControllerAdvice
public class ControllerExceptionHandler {

  /*
  this won't be called because command didn't propagate actual exception
  instead it propagates CommandExecutionException
   */
  @ExceptionHandler(ProductDeselectionException.class)
  ProblemDetail productDeselectException(ProductDeselectionException exception) {
    return ProblemDetail.forStatusAndDetail(
        HttpStatus.BAD_REQUEST, exception.getLocalizedMessage());
  }

  @ExceptionHandler(RuntimeException.class)
  ProblemDetail runTimeException(RuntimeException exception) {
    return ProblemDetail.forStatusAndDetail(
        HttpStatus.INTERNAL_SERVER_ERROR, "something went wrong!");
  }
}
