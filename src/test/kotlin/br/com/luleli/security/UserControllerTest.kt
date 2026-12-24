package br.com.luleli.security

import br.com.luleli.security.controller.UserController
import br.com.luleli.security.security.ClientCertificateFilter
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.mockito.Mockito
import org.springframework.mock.web.MockFilterChain
import org.springframework.mock.web.MockHttpServletRequest
import org.springframework.mock.web.MockHttpServletResponse
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status
import org.springframework.test.web.servlet.setup.MockMvcBuilders
import java.security.cert.X509Certificate
import kotlin.test.assertEquals

class UserControllerTest {

    private lateinit var mockMvc: MockMvc
    private val clientCertificateFilter = ClientCertificateFilter()

    @BeforeEach
    fun setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(UserController()).build()
    }

    @Test
    fun `should pass filter when valid certificate is present`() {
        val request = MockHttpServletRequest("GET", "/usuarios")
        val mockCert = Mockito.mock(X509Certificate::class.java)
        request.setAttribute("jakarta.servlet.request.X509Certificate", arrayOf(mockCert))
        val response = MockHttpServletResponse()
        val filterChain = MockFilterChain()

        clientCertificateFilter.doFilter(request, response, filterChain)
        assertEquals(200, response.status)
    }

    @Test
    fun `should return 401 in filter when certificate is missing`() {
        val request = MockHttpServletRequest("GET", "/usuarios")
        val response = MockHttpServletResponse()
        val filterChain = MockFilterChain()

        clientCertificateFilter.doFilter(request, response, filterChain)
        assertEquals(401, response.status)
    }

    @Test
    fun `should return mock users via controller`() {
        mockMvc.perform(get("/usuarios"))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$[0].name").value("João Silva"))
            .andExpect(jsonPath("$[1].name").value("Maria Souza"))
    }
}
