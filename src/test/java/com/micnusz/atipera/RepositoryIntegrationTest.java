package com.micnusz.atipera;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.TestPropertySource;
import org.springframework.web.client.RestClient;
import org.wiremock.spring.EnableWireMock;

import static com.github.tomakehurst.wiremock.client.WireMock.*;
import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@EnableWireMock
@TestPropertySource(properties = {
        "github.api.url=${wiremock.server.baseUrl}"
})
class RepositoryIntegrationTest {

    @LocalServerPort
    private int port;

    @Test
    void shouldReturnOnlyNonForkRepositories() {
        stubFor(get(urlEqualTo("/users/username/repos")).willReturn(okJson("""
                        [
                          {
                            "name": "repoName1",
                            "fork": false,
                            "owner": {
                              "login": "username"
                            }
                          },
                          {
                            "name": "repoName2",
                            "fork": true,
                            "owner": {
                              "login": "username"
                            }
                          }
                        ]
                        """)));

        stubFor(get(urlEqualTo("/repos/username/repoName1/branches")).willReturn(okJson("""
                        [
                          {
                            "name": "main",
                            "commit": {
                              "sha": "sha"
                            }
                          }
                        ]
                        """)));

        RestClient client = RestClient.create();
        String response = client.get()
                .uri("http://localhost:" + port + "/api/username/repositories")
                .retrieve()
                .body(String.class);

        assertThat(response).contains("repoName1");
        assertThat(response).doesNotContain("repoName2");
        assertThat(response).contains("username");
        assertThat(response).contains("main");
        assertThat(response).contains("sha");
    }

    @Test
    void shouldReturn404WhenUserDoesNotExist() {
        stubFor(get(urlEqualTo("/users/notExisting/repos"))
                .willReturn(aResponse().withStatus(404)));

        RestClient client = RestClient.builder()
                .defaultStatusHandler(HttpStatusCode::isError, (req, resp) -> {})
                .build();

        ResponseEntity<ErrorResponse> response = client.get()
                .uri("http://localhost:" + port + "/api/notExisting/repositories")
                .retrieve()
                .toEntity(ErrorResponse.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().status()).isEqualTo(404);
        assertThat(response.getBody().message())
                .isEqualTo("User: notExisting not found.");
    }

    @Test
    void shouldReturnEmptyListWhenAllReposAreForks() {
        stubFor(get(urlEqualTo("/users/username/repos"))
                .willReturn(okJson("""
                    [
                      {
                        "name": "forkRepo1",
                        "fork": true,
                        "owner": {
                          "login": "username"
                        }
                      },
                      {
                        "name": "forkRepo2",
                        "fork": true,
                        "owner": {
                          "login": "username"
                        }
                      }
                    ]
                    """)));

        RestClient client = RestClient.create();
        String response = client.get()
                .uri("http://localhost:" + port + "/api/username/repositories")
                .retrieve()
                .body(String.class);

        assertThat(response).isEqualTo("[]");
    }
}
