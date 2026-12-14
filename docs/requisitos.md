# Documento de Requisitos de Software

Versão atual do documento de requisitos do Caça-Formas, revisada após o segundo ciclo de avaliação,
em novembro de 2026, e conferida no código da versão 1.0. A versão inicial previa também um modo
multijogador com salas sincronizadas pela internet, substituído por um ranking local depois do
primeiro teste, em que o uso real se mostrou guiado e num único aparelho.

O mesmo conteúdo está no Apêndice A do Trabalho de Conclusão de Curso que apresenta o jogo.

## Perfis de usuário

- **Facilitador:** profissional ou pesquisador que conduz a sessão guiada. Cadastra, corrige e
  remove participantes, escolhe o participante da vez e o cômodo, acompanha a procura dos objetos,
  pode adiantar as dicas e decide quando mostrar as estrelas do grupo.
- **Participante:** pessoa com deficiência intelectual atendida pela instituição. Ouve qual forma
  procurar, procura no ambiente um objeto com essa forma e o fotografa, com o apoio do facilitador,
  e acompanha o próprio progresso pelas estrelas, pelas fotos e pela voz.

## Requisitos funcionais

| Código | Descrição | Origem |
|---|---|---|
| RF01 | Cadastrar um participante pelo nome, guardado apenas no aparelho, com a opção de ouvir antes como a voz pronuncia o nome. | Primeiro teste |
| RF02 | Corrigir o nome de um participante, mantendo suas estrelas e fotos. | Segundo teste |
| RF03 | Remover um participante, após confirmação, apagando também suas estrelas e fotos. | Primeiro teste |
| RF04 | Escolher o participante da vez e o cômodo da trilha. | Orientação e primeiro teste |
| RF05 | Exibir a trilha do cômodo, com uma fase por forma, mostrando em cada fase as estrelas obtidas e a foto do acerto, sem bloquear nenhuma fase. | Orientação |
| RF06 | Mostrar a forma pedida, desenhada e escrita, e falar o pedido em voz alta ao abrir a fase e a cada nova tentativa, com um botão para repeti-lo. | Orientação |
| RF07 | Capturar uma fotografia com a câmera traseira do aparelho. | Pré-projeto |
| RF08 | Reconhecer, no próprio aparelho, a forma do objeto fotografado, conforme a regra RN02. | Pré-projeto |
| RF09 | Dar retorno visual e sonoro ao acerto e ao erro, chamando o participante pelo nome. | Pré-projeto e primeiro teste |
| RF10 | Limitar cada fase a três tentativas e atribuir estrelas conforme a regra RN01. | Primeiro teste |
| RF11 | Guardar a foto do objeto que acertou cada fase e mostrá-la ampliada ao lado da forma, com a fala "Esse objeto tem a forma de um ...". | Primeiro teste |
| RF12 | Ao fim da trilha, mostrar e falar o resumo: cada forma, a foto do objeto encontrado, as estrelas da fase e o total do cômodo. | Primeiro teste |
| RF13 | Mostrar as estrelas do grupo por cômodo, começando pelo total do grupo e depois cada participante, apenas quando o facilitador abrir a tela. | Primeiro teste |
| RF14 | Desenhar o contorno da forma pedida sobre a imagem da câmera e oferecer dicas progressivas conforme a regra RN07, com um botão para o facilitador adiantá-las. | Segundo teste |

## Requisitos não funcionais

| Código | Descrição |
|---|---|
| RNF01 | Funcionar em aparelhos Android a partir da versão 8.0, na orientação retrato. |
| RNF02 | Funcionar inteiramente sem conexão com a internet, inclusive o reconhecimento das formas. |
| RNF03 | Guardar nomes, estrelas e fotos apenas na área privada do aplicativo no aparelho, sem enviar dados dos participantes a nenhum serviço externo. |
| RNF04 | Apresentar interface simples, com poucos elementos por tela e paleta de cores suaves e pouco estimulantes. |
| RNF05 | Oferecer retorno multimodal, combinando voz, efeitos sonoros curtos em volume contido e elementos visuais. |
| RNF06 | Não depender de leitura para jogar: o pedido e as dicas são falados, e o progresso é mostrado por estrelas, barras e fotos. |
| RNF07 | Narrar com o sintetizador de voz do Android, em português e um pouco mais lento que o padrão; sem voz em português no aparelho, o jogo continua apenas com texto e desenho. |
| RNF08 | Analisar cada fotografia em tempo da ordem de um segundo no aparelho usado nas sessões. |
| RNF09 | Manter o código-fonte sob controle de versão e as regras do jogo cobertas por testes automatizados. |

## Regras de negócio

- **RN01, estrelas.** Cada fase aceita até três fotografias. O acerto na primeira vale 3 estrelas,
  na segunda 2 e na terceira 1; a fase encerrada sem acerto vale 0 estrela e conta como jogada.
- **RN02, reconhecimento.** O objeto no centro da foto é isolado por segmentação, e a área do seu
  casco convexo é comparada com a do menor retângulo, círculo e triângulo que o envolvem. Vale a
  figura que o objeto preenche melhor, desde que o preenchimento seja de pelo menos 0,78; um
  retângulo cuja proporção entre os lados é de pelo menos 0,85 é considerado quadrado. Se nenhuma
  figura atinge o limite, nenhuma forma é reconhecida.
- **RN03, progresso.** Guarda-se, para cada participante e fase, o melhor número de estrelas já
  obtido, de modo que jogar de novo nunca reduz o resultado. A foto de um novo acerto substitui a
  anterior.
- **RN04, nomes.** O nome não pode ser vazio, deve ter até 30 caracteres e não pode repetir o de
  outro participante, sem diferenciar maiúsculas de minúsculas; espaços sobrando são removidos. Ao
  corrigir um nome, o nome atual do próprio participante não conta como repetido.
- **RN05, estrelas do grupo.** O total de cada participante em um cômodo é a soma das estrelas das
  fases daquele cômodo. Entra na lista quem jogou ao menos uma fase do cômodo, mesmo sem estrelas,
  e participantes empatados dividem a mesma posição.
- **RN06, livre escolha.** Nenhuma fase e nenhum cômodo é bloqueado; a ordem da trilha é apenas uma
  sugestão.
- **RN07, dicas.** O nível de dica é o maior entre o número de fotos recusadas na fase e o número de
  dicas adiantadas pelo facilitador, limitado a dois: no nível 0 há apenas o pedido; no nível 1,
  uma característica da forma; no nível 2, um exemplo de objeto do cômodo. Adiantar uma dica não
  consome tentativa.
- **RN08, remoção.** Remover um participante apaga também suas estrelas e fotos.
- **RN09, registro das tentativas.** Na versão de depuração, usada nas sessões de avaliação, cada
  fotografia analisada é guardada no aparelho com a forma pedida e a resposta do reconhecedor no
  nome do arquivo, até um limite de 300 fotos, para a futura calibração do reconhecedor. As
  compilações de release não guardam essas fotos.

## Cômodos, formas e exemplos

| Cômodo | Formas, na ordem da trilha | Exemplos usados nas dicas |
|---|---|---|
| Sala | Círculo, retângulo | Relógio de parede; porta ou tela da televisão |
| Cozinha | Círculo, quadrado, retângulo | Prato; azulejo; bandeja ou porta da geladeira |
| Sala de aula | Círculo, retângulo, quadrado, triângulo | Tampa de pote ou relógio; quadro ou caderno; bloquinho de recados; esquadro |

Os exemplos foram escolhidos por suposição e devem ser revistos com a equipe da instituição que usar
o jogo.
