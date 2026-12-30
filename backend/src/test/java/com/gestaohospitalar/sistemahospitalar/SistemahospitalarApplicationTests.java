package com.gestaohospitalar.sistemahospitalar;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class SistemahospitalarApplicationTests {

    @org.springframework.beans.factory.annotation.Value("${local.server.port}")
    int port;

    @Test
    void loginComDadosDaV2() throws Exception {
        var request = java.net.http.HttpRequest.newBuilder(
                java.net.URI.create("http://127.0.0.1:" + port + "/login"))
                .header("Content-Type", "application/json")
                .POST(java.net.http.HttpRequest.BodyPublishers.ofString("""
                        {"email":"ana.costa@paciente.teste","password":"Teste123!"}
                        """)).build();
        try (var client = java.net.http.HttpClient.newHttpClient()) {
            var response = client.send(request, java.net.http.HttpResponse.BodyHandlers.ofString());
            org.junit.jupiter.api.Assertions.assertEquals(200, response.statusCode());
            org.junit.jupiter.api.Assertions.assertTrue(response.body().contains("PACIENTE"));
        }
    }

    @Test
	void contextLoads() {
	}

}
