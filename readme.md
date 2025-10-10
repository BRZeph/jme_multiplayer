# Arquitetura do Projeto

## 🔁 Fluxo (passo a passo)

1. **Gateway é ligado.**
2. **Servidores são ligados** e **pings** são enviados ao gateway para registro.
3. **Clientes são ligados.**
4. **Clientes** solicitam **conexão** ao gateway.
5. **Gateway valida** as conexões e, quando válidas, retorna o **“ip”/“conexão” do servidor** adequado para o cliente.
6. **Cliente** recebe a informação do servidor e **conecta-se diretamente** a ele.
7. A partir daqui, **todas as interações são diretas** entre **cliente ⇄ servidor**.

> ✅ Após a entrega do destino pelo gateway, **não há mais intermediação** do gateway na comunicação.

---

## 📦 Definições

- **GameClient** → roda no lado do cliente.
- **GameServer** → recebe inputs do GameClient e **processa a lógica JME**.
- **GameGateway** → recebe o **login do GameClient** e **direciona** para o servidor.
- **GameShardController** → recebe **Health/HeartBeat** de cada servidor para **decidir o scaling horizontal**.

---

## 🧠 Considerações de Arquitetura

- **GameShardController**
    - Único **endpoint** exposto, atrás de um **LoadBalancer** que redireciona chamadas para **N instâncias** do controller (eliminando **SPOF**).
    - Em qualquer momento existe **uma instância líder**; **somente ela** pode **abrir/matar servidores**.

- **GameGateway**
    - Recebe o **login**, **valida** e **repassa** para o servidor.
    - Em seguida, **entrega a conexão** do servidor ao cliente; **daí em diante** a comunicação é **cliente ⇄ servidor**.
    - Adota a **mesma ideia de liderança** do GameShardController, com **~5 instâncias**.

---

## 🧩 Réplicas (Dimensionamento)

| Componente            | Réplicas / Escopo                                                         | Papel resumido |
|----------------------|----------------------------------------------------------------------------|----------------|
| **GameClient**       | **1 por jogador**                                                          | Cliente do jogo |
| **GameServer**       | **N por região** (autoridade do mundo/JME); quantidade definida pelo **GameShardController** | Processamento de jogo |
| **GameGateway**      | **2–4 réplicas** (stateless) **atrás de LoadBalancer com k8s**             | Login e redirect para GameServer |
| **GameShardController** | **3–5 réplicas** com **leader election (k8s)**                           | HeartBeat/HealthCheck; decide **abrir/matar** instâncias |

---

## 📈 (Opcional) Visão de Sequência

```mermaid
sequenceDiagram
    participant GC as GameClient
    participant GW as GameGateway
    participant GS as GameServer

    Note over GW: Gateway é ligado
    Note over GS: Servidores ligam e pingam o gateway para registro

    GC->>GW: Solicita conexão (login)
    GW-->>GC: Valida e retorna "ip/conexão" do servidor adequado
    GC->>GS: Conecta diretamente ao servidor
    Note over GC,GS: A partir daqui, todas as interações são diretas
```

---

> 🌟 **Resumo:**
> - **Gateway**: autentica e direciona.
> - **Server**: executa a lógica JME.
> - **ShardController**: observa a saúde/heartbeat e decide o **scaling horizontal** com **líder eleito**.
> - **Comunicação final**: **cliente ⇄ servidor** direto, sem SPOF.
