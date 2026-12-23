package com.ada.movieflix;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class MovieflixApplicationTests {

	@Autowired
	private MockMvc mockMvc;

	/* 
		Teste para verificar se a aplicação está funcionando.
		Utiliza o MockMvc para simular uma requisição GET para o endpoint "/movieflix/api/filmes/alive" e verifica se a resposta é "Estou vivo!" com status 200 OK.
	*/
	@Test
	void contextLoads() throws Exception {
		mockMvc.perform(get("/movieflix/api/filmes/alive").contextPath("/movieflix"))
				.andExpect(status().isOk())
				.andExpect(content().string("Estou vivo!"));
	}

}
