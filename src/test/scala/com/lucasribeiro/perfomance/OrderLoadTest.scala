package com.lucasribeiro.performance

// Importa as ferramentas do Gatling
import io.gatling.core.Predef._
import io.gatling.http.Predef._
import scala.concurrent.duration._

class OrderLoadTest extends Simulation {

  // --- 1. Configuração do Protocolo HTTP ---
  val httpProtocol = http
    .baseUrl("http://localhost:8080/api")
    .acceptHeader("application/json")
    .contentTypeHeader("application/json")

  // --- 2. O "Feeder" de Dados Dinâmicos ---
  // (Este agora só gera os dados que não são salvos)
  val dynamicFeeder = Iterator.continually(Map(
    "productName" -> s"Gatling Product ${java.util.UUID.randomUUID()}",
    "customerEmail" -> s"${java.util.UUID.randomUUID()}@performance.com"
  ))

  // --- 3. Definição do Cenário (A Jornada do Usuário) ---
  val scn = scenario("Cenário de Carga: Criar Pedido Completo")
    .feed(dynamicFeeder)

    // Passo 1: Criar o Produto
    .exec(
      http("Requisição: POST /products")
        .post("/products")
        // Vamos construir o JSON manualmente para ter certeza
        // A sintaxe session => s"""...""" é uma função Scala
        .body(StringBody(session => s"""
          {
            "name": "${session("productName").as[String]}",
            "description": "Gatling test product",
            "price": 10.50,
            "stockQuantity": 1000
          }
        """))
        .check(status.is(201))
        // Salva o 'id' da resposta na sessão
        .check(jsonPath("$.id").saveAs("productId"))
    )

    .pause(1.second)

    // Passo 2: Criar o Cliente
    .exec(
      http("Requisição: POST /customers")
        .post("/customers")
        // Construindo o JSON manualmente
        .body(StringBody(session => s"""
          {
            "name": "Gatling User",
            "email": "${session("customerEmail").as[String]}"
          }
        """))
        .check(status.is(201))
        // Salva o 'id' da resposta na sessão
        .check(jsonPath("$.id").saveAs("customerId"))
    )

    .pause(1.second)

    // Passo 3: Criar o Pedido
    .exec(
      http("Requisição: POST /orders")
        .post("/orders")
        // ESTA É A MUDANÇA MAIS IMPORTANTE
        // Usamos uma função (session => ...) para construir o JSON
        // Isso GARANTE que o Gatling leia o 'customerId' e 'productId'
        // que acabamos de salvar na sessão.
        .body(StringBody(session => s"""
          {
            "customerId": ${session("customerId").as[Long]},
            "items": [
              {
                "productId": ${session("productId").as[Long]},
                "quantity": 1
              }
            ]
          }
        """))
        .check(status.is(201))
    )

  // --- 4. Configuração da Carga (O "Ramp Up") ---
  setUp(
    scn.inject(
      rampUsers(50).during(30.seconds)
    )
  ).protocols(httpProtocol)
    .assertions(
      global.successfulRequests.percent.is(100.0),
      global.responseTime.max.lt(2000)
    )
}