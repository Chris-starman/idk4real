package com.example;

import org.htmlunit.WebClient;
import org.htmlunit.html.HtmlForm;
import org.htmlunit.html.HtmlPage;
import org.htmlunit.html.HtmlSubmitInput;
import org.htmlunit.html.HtmlTextInput;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class WorkflowIT {

    @Test
    public void testLiveTomcatJspWorkflow() throws Exception {
        String baseUrl = System.getProperty(
                "app.baseUrl",
                "http://localhost:9080/idk4real_war_exploded"
        );

        try (WebClient webClient = new WebClient()) {
            webClient.getOptions().setCssEnabled(false);
            webClient.getOptions().setJavaScriptEnabled(false);
            webClient.getOptions().setThrowExceptionOnScriptError(false);
            webClient.getOptions().setThrowExceptionOnFailingStatusCode(false);

            HtmlPage indexPage = webClient.getPage(baseUrl + "/index.jsp");
            assertEquals(200, indexPage.getWebResponse().getStatusCode(),
                    "Expected the application JSP, not a proxy/login page. Check IntelliJ Tomcat URL: " + baseUrl);

            HtmlForm form = indexPage.getForms().get(0);
            HtmlTextInput textField = form.getInputByName("username");
            HtmlSubmitInput button = form.getInputByValue("Submit");

            textField.type("Devon");
            HtmlPage resultPage = button.click();
            assertTrue(resultPage.asNormalizedText().contains("Devon logged in."));
        }
    }
}
