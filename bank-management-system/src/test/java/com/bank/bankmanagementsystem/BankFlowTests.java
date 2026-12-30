package com.bank.bankmanagementsystem;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.web.client.RestClient;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class BankFlowTests {
    @LocalServerPort int port;

    @org.springframework.beans.factory.annotation.Autowired
    com.bank.bankmanagementsystem.repository.AccountRepository accounts;

    private RestClient register(String email) {
        var api = RestClient.create("http://localhost:" + port + "/api");
        var credentials = Map.of("email", email, "password", "Test-only123!");
        api.post().uri("/auth/register").body(Map.of("name", "Test", "phone", "1234567890",
                "email", email, "password", credentials.get("password"))).retrieve().toBodilessEntity();
        return login(email);
    }

    private RestClient login(String email) {
        var api = RestClient.create("http://localhost:" + port + "/api");
        var credentials = Map.of("email", email, "password", "Test-only123!");
        var login = api.post().uri("/auth/login").body(credentials).retrieve().body(Map.class);
        return api.mutate().defaultHeader("Authorization", "Bearer " + login.get("token")).build();
    }

    private Map<?, ?> account(RestClient api) {
        return api.get().uri("/accounts/me").retrieve().body(Map.class);
    }

    @Test
    void existingCustomerWithoutAccountRecoversOnLogin() {
        String email = "legacy@example.test";
        var session = register(email);
        accounts.deleteById(((Number) account(session).get("id")).longValue());
        assertThrows(org.springframework.web.client.HttpClientErrorException.NotFound.class,
                () -> account(session));
        long before = accounts.count();
        var restored = account(login(email));
        assertEquals("SAVINGS", restored.get("accountType"));
        assertEquals(restored.get("id"), account(login(email)).get("id"));
        assertEquals(before + 1, accounts.count());
    }

    @Test
    void transactions() {
        var a = register("one@example.test");
        var b = register("two@example.test");
        var path = "/transactions/" + account(a).get("accountNumber");
        var target = account(b).get("accountNumber");
        a.post().uri(path + "/deposit").body(Map.of("amount", 100)).retrieve().toBodilessEntity();
        a.post().uri(path + "/withdraw").body(Map.of("amount", 10)).retrieve().toBodilessEntity();
        a.post().uri(path + "/transfer").body(Map.of("amount", 25.5, "receiverAccountNumber", target))
                .retrieve().toBodilessEntity();
        assertThrows(org.springframework.web.client.HttpClientErrorException.class, () ->
                b.post().uri(path + "/withdraw").body(Map.of("amount", 1)).retrieve().toBodilessEntity());
        assertThrows(org.springframework.web.client.HttpClientErrorException.class, () ->
                a.post().uri(path + "/withdraw").body(Map.of("amount", 100)).retrieve().toBodilessEntity());
        assertEquals(64.5, ((Number) account(a).get("balance")).doubleValue());
        assertEquals(25.5, ((Number) account(b).get("balance")).doubleValue());
        assertEquals(3, a.get().uri(path).retrieve().body(Object[].class).length);
    }
}
