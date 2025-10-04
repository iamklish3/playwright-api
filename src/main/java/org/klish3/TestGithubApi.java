package org.klish3;

import com.microsoft.playwright.APIRequest;
import com.microsoft.playwright.APIRequestContext;
import com.microsoft.playwright.Playwright;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.TestInstance;

import java.util.HashMap;
import java.util.Map;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class TestGithubApi {
    private  static final String API_TOKEN = System.getenv("ghk");

    private static Playwright playwright;
    private static APIRequestContext request;

    static void createPlaywright() {
        playwright = Playwright.create();
    }

    static void createAPIRequestContext() {
        Map<String ,String> headers = new HashMap<>();

        headers.put("Accept", "application/vnd.github.v3+json");
        // Add authorization token to all requests.
        // Assuming personal access token available in the environment.
        headers.put("Authorization", "token " + API_TOKEN);

        request = playwright.request().newContext(new APIRequest.NewContextOptions()
                .setBaseURL("https://api.github.com")
                .setExtraHTTPHeaders(headers));
    }

    @BeforeAll
    static void beforeAll(){
        createPlaywright();
        createAPIRequestContext();
    }

   static void disposeAPIRequestContext() {
        if(request != null){
            request.dispose();
            request = null;
        }
    }

   static void closePlaywright(){
        if (playwright!= null){
            playwright.close();
            playwright = null;
        }
    }

    @AfterAll
    static void afterAll(){
        disposeAPIRequestContext();
        closePlaywright();
    }
}
