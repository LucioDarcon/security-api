package br.com.luleli.security.security

import jakarta.servlet.FilterChain
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Component
import org.springframework.web.filter.OncePerRequestFilter
import java.security.cert.X509Certificate

@Component
class ClientCertificateFilter : OncePerRequestFilter() {

    @Value("\${security.certificate.validation.enabled:true}")
    private var validationEnabled: Boolean = false

    override fun doFilterInternal(
        request: HttpServletRequest,
        response: HttpServletResponse,
        filterChain: FilterChain
    ) {
        if (!validationEnabled) {
            filterChain.doFilter(request, response)
            return
        }

        val certsAttr = request.getAttribute("jakarta.servlet.request.X509Certificate")
            ?: request.getAttribute("javax.servlet.request.X509Certificate")

        val certs = certsAttr as? Array<*>
        if (certs.isNullOrEmpty() || certs[0] !is X509Certificate) {
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Certificado de cliente inválido ou ausente")
            return
        }

        try {
            for (cert in certs) {
                (cert as X509Certificate).checkValidity()
            }
        } catch (_: Exception) {
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Certificado de cliente expirado ou inválido")
            return
        }

        filterChain.doFilter(request, response)
    }
}
