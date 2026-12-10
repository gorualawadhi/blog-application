package com.telekom.reaction.service;

import com.telekom.reaction.exception.UserNotFoundException;
import com.telekom.reaction.exception.UserServiceUnavailableException;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Component
public class UserValidator {

    private final RestClient userServiceRestClient;

    public UserValidator(
            @Qualifier("userServiceRestClient")
            RestClient userServiceRestClient) {
        this.userServiceRestClient = userServiceRestClient;
    }

    public void validateUser(Long userId) {
        try {
            userServiceRestClient.get()
                    .uri("/api/users/{id}", userId)
                    .retrieve()
                    .onStatus(
                        status -> status.value() == 404,
                        (request, response) -> {
                            throw new UserNotFoundException(
                                "User not found with id: " + userId
                            );
                        }
                    )
                    .onStatus(
                        HttpStatusCode::isError,
                        (request, response) -> {
                            throw new UserServiceUnavailableException(
                                "User Service returned status: "
                                    + response.getStatusCode(),
                                null
                            );
                        }
                    )
                    .toBodilessEntity();

        } catch (UserNotFoundException |
                 UserServiceUnavailableException ex) {
            throw ex;
        } catch (RestClientException ex) {
            throw new UserServiceUnavailableException(
                "Unable to communicate with User Service",
                ex
            );
        }
    }
}