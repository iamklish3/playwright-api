package org.klish3;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.microsoft.playwright.APIRequest;
import com.microsoft.playwright.APIRequestContext;
import com.microsoft.playwright.APIResponse;
import com.microsoft.playwright.Playwright;
import com.microsoft.playwright.options.RequestOptions;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;

import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class TestGithubApi {
    private static final String REPO = "test-repo-2";
    private static final String USER = "k";
    private  static final String API_TOKEN = "h";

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

    static void createTestRepository() {
        APIResponse newRepo =  request.post("/user/repos", RequestOptions.create().setData(Collections.singletonMap("name",REPO)));
        assertTrue(newRepo.ok(), newRepo.text());
    }

    @BeforeAll
    static void beforeAll(){
        createPlaywright();
        createAPIRequestContext();
        createTestRepository();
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

    static void deleteTestRepository() {
        if(request != null){
            APIResponse deleteRepo = request.delete("/repos/"+USER+"/"+REPO);
            assertTrue(deleteRepo.ok());
        }
    }

    @AfterAll
    static void afterAll(){
        deleteTestRepository();
        disposeAPIRequestContext();
        closePlaywright();
    }

    @Test
    void shouldCreateBugReport() {
        Map<String, String> data = new HashMap<>();
        data.put("title", "[Bug] report 1");
        data.put("body", "Bug description");
        APIResponse newIssue = request.post("/repos/" + USER + "/" + REPO + "/issues",
                RequestOptions.create().setData(data));
        assertTrue(newIssue.ok());

        APIResponse issues = request.get("/repos/" + USER + "/" + REPO + "/issues");
        assertTrue(issues.ok());
        JsonArray json = new Gson().fromJson(issues.text(), JsonArray.class);
        JsonObject issue = null;
        for (JsonElement item : json) {
            JsonObject itemObj = item.getAsJsonObject();
            if (!itemObj.has("title")) {
                continue;
            }
            if ("[Bug] report 1".equals(itemObj.get("title").getAsString())) {
                issue = itemObj;
                break;
            }
        }
        assertNotNull(issue);
        assertEquals("Bug description", issue.get("body").getAsString(), issue.toString());
    }

    @Test
    void shouldCreateFeatureRequest() {
        Map<String, String> data = new HashMap<>();
        data.put("title", "[Feature] request 1");
        data.put("body", "Feature description");
        APIResponse newIssue = request.post("/repos/" + USER + "/" + REPO + "/issues",
                RequestOptions.create().setData(data));
        assertTrue(newIssue.ok());

        APIResponse issues = request.get("/repos/" + USER + "/" + REPO + "/issues");
        assertTrue(issues.ok());
        JsonArray json = new Gson().fromJson(issues.text(), JsonArray.class);
        JsonObject issue = null;
        for (JsonElement item : json) {
            JsonObject itemObj = item.getAsJsonObject();
            if (!itemObj.has("title")) {
                continue;
            }
            if ("[Feature] request 1".equals(itemObj.get("title").getAsString())) {
                issue = itemObj;
                break;
            }
        }
        assertNotNull(issue);
        assertEquals("Feature description", issue.get("body").getAsString(), issue.toString());
    }
}
