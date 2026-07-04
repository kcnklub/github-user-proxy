package miller.kyle.github_user_proxy.application;

import miller.kyle.github_user_proxy.domain.model.UserProxyResponse;

/**
 * Port through which the application fetches user data from GitHub.
 * Implemented by an outbound adapter.
 */
public interface GitHubClientPort {

    /**
     * Get user information and repositories from GitHub, transformed to our API format
     *
     * @param username GitHub username
     * @return UserProxyResponse with transformed data
     */
    UserProxyResponse getUserData(String username);
}
