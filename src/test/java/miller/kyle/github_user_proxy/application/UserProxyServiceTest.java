package miller.kyle.github_user_proxy.application;

import miller.kyle.github_user_proxy.domain.model.RepoInfo;
import miller.kyle.github_user_proxy.domain.model.UserProxyResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserProxyServiceTest {

    @Mock
    private GitHubClientPort gitHubClientPort;

    @InjectMocks
    private UserProxyService userProxyService;

    private UserProxyResponse mockResponse;

    @BeforeEach
    void setUp() {
        mockResponse = new UserProxyResponse();
        mockResponse.setUserName("octocat");
        mockResponse.setRepos(List.of(new RepoInfo("Hello-World", "https://api.github.com/repos/octocat/Hello-World")));
    }

    @Test
    void getUserData_shouldDelegateToGitHubClientPort() {
        // Arrange
        String username = "octocat";
        when(gitHubClientPort.getUserData(username)).thenReturn(mockResponse);

        // Act
        UserProxyResponse result = userProxyService.getUserData(username);

        // Assert
        assertSame(mockResponse, result);
        verify(gitHubClientPort, times(1)).getUserData(username);
    }
}
