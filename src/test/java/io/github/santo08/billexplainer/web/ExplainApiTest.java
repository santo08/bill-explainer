package io.github.santo08.billexplainer.web;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import io.github.santo08.billexplainer.explain.BillExplainer;
import io.github.santo08.billexplainer.explain.BillExplanation;
import io.github.santo08.billexplainer.explain.ExplanationUnavailableException;

/** Runs the whole web layer with the Claude call mocked, so the tests need no API key or network. */
@SpringBootTest
@AutoConfigureMockMvc
class ExplainApiTest {

    private static final String BILL = """
            {
              "accountNumber": "ACC-1001",
              "customerFirstName": "Maria",
              "periodStart": "2026-11-01",
              "periodEnd": "2026-12-01",
              "usageKwh": 625,
              "previousUsageKwh": 500,
              "charges": [
                {"label": "Customer charge", "amount": 25.00},
                {"label": "Energy charge", "amount": 71.25},
                {"label": "Sales tax", "amount": 5.78}
              ],
              "total": 102.03,
              "dueDate": "2026-12-21"
            }
            """;

    @Autowired
    MockMvc mvc;

    @MockitoBean
    BillExplainer explainer;

    @Test
    void returnsTheExplanationWithTheBillsOwnAmounts() throws Exception {
        when(explainer.explain(any(), any())).thenReturn(new BillExplanation(
                "Hi Maria, you owe $102.03 by December 21.",
                List.of(new BillExplanation.ChargeExplanation("Energy charge", "The electricity you used."),
                        new BillExplanation.ChargeExplanation("Made-up fee", "Not on the bill.")),
                "You used 25% more than last month.",
                List.of("Lower the thermostat at night.")));

        mvc.perform(post("/api/explanations").contentType(MediaType.APPLICATION_JSON).content(BILL))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(102.03))
                .andExpect(jsonPath("$.facts.billingDays").value(30))
                .andExpect(jsonPath("$.facts.changeVsPreviousPercent").value(25.0))
                .andExpect(jsonPath("$.summary").value("Hi Maria, you owe $102.03 by December 21."))
                .andExpect(jsonPath("$.charges.length()").value(3))
                .andExpect(jsonPath("$.charges[1].amount").value(71.25))
                .andExpect(jsonPath("$.charges[1].explanation").value("The electricity you used."))
                .andExpect(jsonPath("$.charges[0].explanation").value("See your rate schedule for details on this charge."))
                .andExpect(jsonPath("$.savingTips[0]").value("Lower the thermostat at night."));
    }

    @Test
    void rejectsABillWhoseChargesDoNotAddUpWithoutCallingClaude() throws Exception {
        mvc.perform(post("/api/explanations").contentType(MediaType.APPLICATION_JSON)
                        .content(BILL.replace("\"total\": 102.03", "\"total\": 150.00")))
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.title").value("Bill is not consistent"));

        verify(explainer, never()).explain(any(), any());
    }

    @Test
    void rejectsAnIncompleteRequest() throws Exception {
        mvc.perform(post("/api/explanations").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"accountNumber\": \"ACC-1001\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void returns503WhenClaudeIsUnavailable() throws Exception {
        when(explainer.explain(any(), any()))
                .thenThrow(new ExplanationUnavailableException("down", null));

        mvc.perform(post("/api/explanations").contentType(MediaType.APPLICATION_JSON).content(BILL))
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.title").value("Explanation unavailable"));
    }
}
