package com.lldslizsb.droiddetective.api

import com.lldslizsb.droiddetective.api.controller.UserController
import com.lldslizsb.droiddetective.api.security.ClientCertificateFilter
import org.junit.jupiter.api.Test
import org.mockito.Mockito
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest
import org.springframework.context.annotation.Import
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status
import java.security.cert.X509Certificate

@WebMvcTest(UserController::class)
@Import(ClientCertificateFilter::class)
class UserControllerTest {

    @Autowired
    private lateinit var mockMvc: MockMvc

    @Test
    fun `should return mock users when valid certificate is present`() {
        val mockCert = Mockito.mock(X509Certificate::class.java)

        mockMvc.perform(
            get("/usuarios")
                .requestAttr("jakarta.servlet.request.X509Certificate", arrayOf(mockCert))
        )
            .andExpect(status().isOk)
            .andExpect(jsonPath("$[0].name").value("João Silva"))
            .andExpect(jsonPath("$[1].name").value("Maria Souza"))
    }

    @Test
    fun `should return 401 when certificate is missing`() {
        mockMvc.perform(get("/usuarios"))
            .andExpect(status().isUnauthorized)
    }
}
