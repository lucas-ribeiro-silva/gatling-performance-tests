// 1. Define o pacote (a pasta) onde este arquivo está
package com.lucasribeiro.performance

// 2. Importa todas as ferramentas do Gatling que vamos precisar
import io.gatling.core.Predef._
import io.gatling.http.Predef._
import scala.concurrent.duration._

// 3. Define a classe do nosso teste.
//    Ela deve "herdar" (extends) a classe Simulation do Gatling.
class ApiSmokeTest extends Simulation {

  // 4. Configuração do Protocolo HTTP (Onde está nossa API?)
  val httpProtocol = http
    .baseUrl("http://localhost:8080/api") // A URL base da nossa API
    .acceptHeader("application/json")      // O que esperamos receber
    .contentTypeHeader("application/json") // O que enviamos

  // 5. Definição do Cenário (O que o usuário virtual faz?)
  val scn = scenario("Cenário de Smoke Test da API") // Nome do cenário
    .exec(
      http("Requisição: GET /products") // Nome da requisição
        .get("/products")                 // O endpoint
        .check(status.is(200))            // Validação: O status DEVE ser 200
    )

  // 6. Configuração da Carga (Quantos usuários? Por quanto tempo?)
  setUp(
    scn.inject(atOnceUsers(1)) // Injeta 1 usuário, de uma só vez
  ).protocols(httpProtocol) // Informa ao Gatling para usar o protocolo HTTP que definimos
   .assertions( // Validações globais (para o relatório)
     global.successfulRequests.percent.is(100.0) // 100% das requisições devem ter sucesso
   )
}