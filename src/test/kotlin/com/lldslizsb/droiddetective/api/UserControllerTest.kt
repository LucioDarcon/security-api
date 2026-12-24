package com.lldslizsb.droiddetective.api

import br.com.luleli.security.controller.UserController
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status
import org.springframework.test.web.servlet.setup.MockMvcBuilders

class UserControllerTest {

    private lateinit var mockMvc: MockMvc

    @BeforeEach
    fun setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(UserController()).build()
    }

    @Test
    fun `should return mock users`() {
        mockMvc.perform(get("/usuarios"))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$[0].name").value("João Silva"))
    }
}
