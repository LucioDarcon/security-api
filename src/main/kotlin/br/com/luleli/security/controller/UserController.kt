package br.com.luleli.security.controller

import br.com.luleli.security.model.User
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/usuarios")
class UserController {

    @GetMapping
    fun getUsuarios(): List<User> {
        return listOf(
            User(1L, "João Silva", "joao.silva@mock.com"),
            User(2L, "Maria Souza", "maria.souza@mock.com"),
            User(3L, "Carlos Oliveira", "carlos.oliveira@mock.com")
        )
    }
}
