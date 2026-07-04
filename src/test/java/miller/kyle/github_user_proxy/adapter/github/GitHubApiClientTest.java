package miller.kyle.github_user_proxy.adapter.github;

import miller.kyle.github_user_proxy.domain.model.UserProxyResponse;
import miller.kyle.github_user_proxy.domain.model.exception.GitHubApiException;
import miller.kyle.github_user_proxy.domain.model.exception.UserNotFoundException;
import miller.kyle.github_user_proxy.domain.service.DateFormatter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GitHubApiClientTest {

    @Mock
    private RestTemplate restTemplate;

    private GitHubApiClient gitHubApiClient;

    private final String baseUrl = "https://api.github.com";

    @BeforeEach
    void setUp() {
        gitHubApiClient = new GitHubApiClient(restTemplate, baseUrl, new DateFormatter());
    }

    @Test
    void getUserData_shouldReturnTransformedData() {
        // Arrange
        String username = "octocat";
        GitHubUserResponse mockUser = new GitHubUserResponse();
        mockUser.setLogin(username);
        mockUser.setName("The Octocat");
        mockUser.setAvatarUrl("https://avatars.githubusercontent.com/u/583231?v=4");
        mockUser.setLocation("San Francisco");
        mockUser.setEmail(null);
        mockUser.setUrl("https://api.github.com/users/octocat");
        mockUser.setCreatedAt("2011-01-25T18:44:36Z");

        GitHubRepoResponse repo1 = new GitHubRepoResponse();
        repo1.setName("Hello-World");
        repo1.setUrl("https://api.github.com/repos/octocat/Hello-World");

        GitHubRepoResponse repo2 = new GitHubRepoResponse();
        repo2.setName("boysenberry-repo-1");
        repo2.setUrl("https://api.github.com/repos/octocat/boysenberry-repo-1");

        List<GitHubRepoResponse> repos = Arrays.asList(repo1, repo2);

        when(restTemplate.getForEntity(anyString(), eq(GitHubUserResponse.class)))
                .thenReturn(ResponseEntity.ok(mockUser));
        when(restTemplate.exchange(
                anyString(),
                eq(HttpMethod.GET),
                any(),
                any(ParameterizedTypeReference.class)
        )).thenReturn(ResponseEntity.ok(repos));

        // Act
        UserProxyResponse result = gitHubApiClient.getUserData(username);

        // Assert
        assertNotNull(result);
        assertEquals("octocat", result.getUserName());
        assertEquals("The Octocat", result.getDisplayName());
        assertEquals("https://avatars.githubusercontent.com/u/583231?v=4", result.getAvatar());
        assertEquals("San Francisco", result.getGeoLocation());
        assertNull(result.getEmail());
        assertEquals("https://api.github.com/users/octocat", result.getUrl());
        assertNotNull(result.getCreatedAt());
        assertTrue(result.getCreatedAt().contains("Tue, 25 Jan 2011"));
        assertNotNull(result.getRepos());
        assertEquals(2, result.getRepos().size());
        assertEquals("Hello-World", result.getRepos().get(0).getName());
        assertEquals("https://api.github.com/repos/octocat/Hello-World", result.getRepos().get(0).getUrl());

        verify(restTemplate, times(1)).getForEntity(
                eq(baseUrl + "/users/" + username),
                eq(GitHubUserResponse.class)
        );
    }

    @Test
    void getUserData_shouldHandleEmptyRepositories() {
        // Arrange
        String username = "emptyuser";
        GitHubUserResponse mockUser = new GitHubUserResponse();
        mockUser.setLogin(username);
        mockUser.setCreatedAt("2020-01-01T00:00:00Z");

        when(restTemplate.getForEntity(anyString(), eq(GitHubUserResponse.class)))
                .thenReturn(ResponseEntity.ok(mockUser));
        when(restTemplate.exchange(
                anyString(),
                eq(HttpMethod.GET),
                any(),
                any(ParameterizedTypeReference.class)
        )).thenReturn(ResponseEntity.ok(List.of()));

        // Act
        UserProxyResponse result = gitHubApiClient.getUserData(username);

        // Assert
        assertNotNull(result.getRepos());
        assertEquals(0, result.getRepos().size());
    }

    @Test
    void getUserData_shouldThrowUserNotFoundExceptionWhen404() {
        // Arrange
        String username = "nonexistentuser";
        when(restTemplate.getForEntity(anyString(), eq(GitHubUserResponse.class)))
                .thenThrow(HttpClientErrorException.NotFound.class);

        // Act & Assert
        assertThrows(UserNotFoundException.class, () -> gitHubApiClient.getUserData(username));
        verify(restTemplate, times(1)).getForEntity(
                eq(baseUrl + "/users/" + username),
                eq(GitHubUserResponse.class)
        );
    }

    @Test
    void getUserData_shouldThrowGitHubApiExceptionOnUserFetchError() {
        // Arrange
        String username = "testuser";
        when(restTemplate.getForEntity(anyString(), eq(GitHubUserResponse.class)))
                .thenThrow(new HttpClientErrorException(HttpStatus.FORBIDDEN));

        // Act & Assert
        assertThrows(GitHubApiException.class, () -> gitHubApiClient.getUserData(username));
    }

    @Test
    void getUserData_shouldThrowGitHubApiExceptionOnRepoFetchError() {
        // Arrange
        String username = "testuser";
        GitHubUserResponse mockUser = new GitHubUserResponse();
        mockUser.setLogin(username);
        mockUser.setCreatedAt("2020-01-01T00:00:00Z");

        when(restTemplate.getForEntity(anyString(), eq(GitHubUserResponse.class)))
                .thenReturn(ResponseEntity.ok(mockUser));
        when(restTemplate.exchange(
                anyString(),
                eq(HttpMethod.GET),
                any(),
                any(ParameterizedTypeReference.class)
        )).thenThrow(new HttpClientErrorException(HttpStatus.FORBIDDEN));

        // Act & Assert
        assertThrows(GitHubApiException.class, () -> gitHubApiClient.getUserData(username));
    }
}
