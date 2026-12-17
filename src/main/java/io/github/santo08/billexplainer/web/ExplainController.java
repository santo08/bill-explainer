package io.github.santo08.billexplainer.web;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import io.github.santo08.billexplainer.bill.BillInput;

@RestController
@RequestMapping("/api/explanations")
public class ExplainController {

    private final ExplainService service;

    public ExplainController(ExplainService service) {
        this.service = service;
    }

    @PostMapping
    public ExplainResponse explain(@Valid @RequestBody BillInput bill) {
        return service.explain(bill);
    }
}
