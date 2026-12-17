package io.github.santo08.billexplainer.web;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import io.github.santo08.billexplainer.bill.InvalidBillException;
import io.github.santo08.billexplainer.explain.ExplanationUnavailableException;

@RestControllerAdvice
public class ApiExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(ApiExceptionHandler.class);

    @ExceptionHandler(InvalidBillException.class)
    ProblemDetail invalidBill(InvalidBillException e) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.UNPROCESSABLE_CONTENT, e.getMessage());
        problem.setTitle("Bill is not consistent");
        return problem;
    }

    @ExceptionHandler(ExplanationUnavailableException.class)
    ProblemDetail unavailable(ExplanationUnavailableException e) {
        log.warn("Explanation failed: {}", e.getMessage(), e.getCause());
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.SERVICE_UNAVAILABLE,
                "A plain-language explanation is not available right now. The bill itself is unchanged.");
        problem.setTitle("Explanation unavailable");
        return problem;
    }
}
