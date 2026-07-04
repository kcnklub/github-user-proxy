package miller.kyle.github_user_proxy.application;

import miller.kyle.github_user_proxy.domain.model.UserProxyResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

/**
 * Service that orchestrates fetching GitHub user data
 */
@Service
public class UserProxyService {

    private static final Logger logger = LoggerFactory.getLogger(UserProxyService.class);

    private final GitHubClientPort gitHubClientPort;

    public UserProxyService(GitHubClientPort gitHubClientPort) {
        this.gitHubClientPort = gitHubClientPort;
    }

    /**
     * Get user information and repositories from GitHub, transformed to our API format
     *
     * @param username GitHub username
     * @return UserProxyResponse with transformed data
     */
    @Cacheable(value = "github-users", key = "#username")
    public UserProxyResponse getUserData(String username) {
        logger.info("Fetching data for user: {}", username);

        UserProxyResponse response = gitHubClientPort.getUserData(username);

        logger.info("Successfully fetched data for user: {} with {} repositories",
                username, response.getRepos().size());

        return response;
    }
}
