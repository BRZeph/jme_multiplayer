FLUXO:
    gateway é ligado.
    servidores são ligados e pingam o gateway para que o gateway possa registrá-los.
    clientes são ligados.
    clientes pedem conexão para o gateway.
    gateway valida as conexões e quando for válido devolve o "ip" ou "conexão" do servidor adequado para o cliente.
    cliente recebe a conexão do servidor e se conecta com o servidor diretamente.
    todas as interações a partir daqui são diretas entre cliente e servidor.

DEFINIÇÕES:
    GameClient -> fica do lado do cliente.
    GameServer -> recebe inputs do GameClient e processa a lógica JME.
    GameGateway -> recebe o login do GameClient e direciona para o server.
    GameShardController -> recebe Health/HeartBeat de cada servidor para decidir o scaling horizontal.

CONSIDERAÇÕES:
    GameShardController tem endpoint único com LoadBalancer que redireciona chamadas para N instâncias do controller,
        desta forma não existe SPOF. Em qualquer momento existe uma instância definida como líder que ela e apenas ela
        pode fazer as decisões de abrir/matar servidores.
    GameGateway recebe o login, valida e repassa para o servidor, depois passa a conexão do servidor para o cliente,
        após este momento a conexão é direta entre cliente <-> servidor. *A mesma* ideia do GameShardController com líder
        e aproximadamente 5 instâncias existe aqui.

RÉPLICAS:
    GameClient -> 1 por jogador.
    GameServer -> N por região. Autoridade do mundo (JME). Quantidade definida pelo GameShardController.
    GameGateway -> 2-4 réplicas (stateless) atrás de LoadBalancer com k8s. Recebe login e faz redirect para GameServer.
    GameShardController -> 3-5 réplicas com leader election (k8s). Recebe HeartBeat e HealthCheck dos servidores e
        decide abrir/matar instâncias.