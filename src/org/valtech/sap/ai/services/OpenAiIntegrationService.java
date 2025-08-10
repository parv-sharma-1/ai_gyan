package org.valtech.sap.ai.services;

import de.hybris.platform.servicelayer.config.ConfigurationService;
import org.springframework.http.HttpEntity;
import org.springframework.http.ResponseEntity;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;
import org.valtech.sap.ai.OpenAIChatRequest;
import org.valtech.sap.ai.OpenAIChatResponse;
import org.valtech.sap.ai.OpenAIMessage;

import javax.annotation.Resource;
import java.util.List;

public class OpenAiIntegrationService {

    @Resource
    private RestTemplate openApiRestTemplate;

    @Resource
    private ConfigurationService configurationService;

    public String chat(String prompt) {
        // create a request
        String openaiApiModel = configurationService.getConfiguration().getString("openai.api.model");
        String openaiApiUrl = configurationService.getConfiguration().getString("openai.api.url");
        OpenAIChatRequest request = new OpenAIChatRequest();
        request.setModel(openaiApiModel);
        OpenAIMessage message = new OpenAIMessage();
        message.setRole("user");
        message.setContent(prompt);
        request.setMessages(List.of(message));

        MultiValueMap<String, String> headers = new LinkedMultiValueMap<>();
        headers.add("Authorization", "Bearer "+configurationService.getConfiguration().getString("openai.api.key"));
        headers.add("Content-Type","application/json");
        headers.add("ContentType","application/json");
        HttpEntity<OpenAIChatRequest> httpRequest = new HttpEntity<OpenAIChatRequest>(request, headers);

        ResponseEntity<OpenAIChatResponse> response = openApiRestTemplate.postForEntity(openaiApiUrl, httpRequest, OpenAIChatResponse.class, new Object[0]);
        // call the API
        //OpenAIChatResponse response = getOpenaiRestTemplate().postForObject(openaiApiUrl, request, OpenAIChatResponse.class);

        if (response == null || response.getBody().getChoices() == null || response.getBody().getChoices().isEmpty()) {
            return "No response";
        }

        // return the first response
        return response.getBody().getChoices().get(0).getMessage().getContent();
    }

    public RestTemplate getOpenaiRestTemplate() {
        String openaiApiKey = configurationService.getConfiguration().getString("openai.api.key");
        RestTemplate restTemplate = new RestTemplate();
        restTemplate.getInterceptors().add((request, body, execution) -> {
            request.getHeaders().add("Content-Type", "application/json");
            request.getHeaders().add("Authorization", "Bearer " + openaiApiKey);
            return execution.execute(request, body);
        });
        return restTemplate;
    }

    public ConfigurationService getConfigurationService() {
        return configurationService;
    }

    public void setConfigurationService(ConfigurationService configurationService) {
        this.configurationService = configurationService;
    }
}
