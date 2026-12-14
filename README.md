# Caça-Formas

**Um jogo sério acessível e inclusivo de apoio ao pensamento computacional de pessoas com
deficiência intelectual.**

No Caça-Formas, o participante ouve qual forma geométrica procurar, encontra no cômodo em que está
um objeto com aquela forma e o fotografa. O próprio celular reconhece a forma do objeto, sem
depender de internet. O jogo exercita o reconhecimento de padrões e a abstração, dois dos pilares do
pensamento computacional, com objetos do ambiente real do jogador.

Este repositório reúne o código-fonte, os testes, o documento de requisitos e os diagramas do jogo,
apresentado no Trabalho de Conclusão de Curso:

> **Caça-Formas: um jogo sério acessível e inclusivo de apoio ao pensamento computacional de pessoas
> com deficiência intelectual**
>
> Bacharelado em Engenharia de Software, Universidade Federal Rural do Semi-Árido (UFERSA),
> Centro Multidisciplinar de Pau dos Ferros, 2026.
>
> Autor: Pedro Henrique Souza Pessoa.
> Orientador: Prof. Dr. Francisco Carlos Gurgel da Silva Segundo.

## Instalar o aplicativo

O pacote de instalação (APK) da versão 1.0 está na seção [Releases](../../releases) deste
repositório. Como o aplicativo não é distribuído por uma loja, o Android pede para autorizar a
instalação de aplicativos de fontes desconhecidas.

| Item | Requisito mínimo |
|---|---|
| Sistema operacional | Android 8.0 (API 26) ou superior |
| Processador | ARM de 64 bits (arm64-v8a) ou de 32 bits (armeabi-v7a); x86_64 para emuladores |
| Câmera | Câmera traseira |
| Permissões | Apenas a da câmera; o aplicativo não pede acesso à internet |
| Internet | Não é necessária |
| Voz | Voz em português do Brasil no sintetizador do aparelho; sem ela, o jogo segue com texto e desenho |
| Tela | Orientação retrato |

## Como o jogo funciona

O jogo foi pensado para uma **sessão guiada**: um facilitador conduz a atividade e os participantes
se revezam no mesmo celular. Cada participante é cadastrado pelo nome, e o facilitador escolhe o
cômodo da trilha, uma forma por fase. Uma voz em português pede cada forma, incentiva depois de um
erro e chama o participante pelo nome. Ao fim da trilha, um resumo mostra cada forma ao lado da foto
do objeto encontrado e o total de estrelas, e uma tela de estrelas do grupo começa pelo total
conquistado em conjunto e depois lista cada participante.

Na tela de jogo, o contorno grande da forma pedida aparece sobre a imagem da câmera, o que também
indica onde enquadrar o objeto. A cada foto recusada, uma dica escrita e falada sobe de nível:
primeiro uma característica da forma, depois um exemplo de objeto do cômodo. O botão "Dica" permite
ao facilitador adiantá-la sem gastar tentativa.

| Cômodo | Fases da trilha |
|---|---|
| Sala | círculo, retângulo |
| Cozinha | círculo, quadrado, retângulo |
| Sala de aula | círculo, retângulo, quadrado, triângulo |

Cada fase aceita até três tentativas. Acertar na primeira vale três estrelas, na segunda duas e na
terceira uma; sem acerto, a fase fica sem estrela e o jogo segue. Nenhum cômodo e nenhuma fase são
bloqueados, porque a escolha cabe ao facilitador, que pode usar os cômodos como níveis de
dificuldade. Estrelas e fotos são guardadas por participante, só no aparelho.

### Acessibilidade

- Pedido, dicas, acertos, erros e resumo narrados por voz, com botão para ouvir o pedido de novo.
- A forma pedida aparece desenhada, escrita e falada; nenhuma instrução depende só de texto.
- Estrelas e barras no lugar de números, poucos elementos por tela e paleta de cores suaves.
- Sem cronômetro: o limite da fase é de tentativas, e não de tempo.
- Nenhuma tela avança sozinha, e não há imagens piscantes.

O jogo não atende pessoas cegas ou com baixa visão severa, porque a mecânica depende de ver o objeto
e enquadrá-lo na câmera, e não tem controles de volume próprios.

## Como o reconhecimento funciona

1. A foto é reduzida para 512 pixels no maior lado.
2. O segmentador interativo do MediaPipe recebe a foto e um ponto no centro do enquadramento, e
   devolve a máscara do objeto que está naquele ponto.
3. A máscara passa por uma limpeza morfológica, e o maior contorno externo é extraído com o OpenCV.
4. Sobre o casco convexo desse contorno, calcula-se quanto da área ele ocupa dentro do menor
   retângulo, do menor círculo e do menor triângulo que o envolvem. Vence a forma mais bem
   preenchida, desde que acima de 0,78. Retângulos com lados próximos viram quadrado.

Em 12 fotografias de objetos reais, essa abordagem acertou 11, contra 6 da segmentação com contagem
de vértices e 1 da detecção de bordas. A alternativa por bordas está preservada em
`ReconhecedorOpenCv` e ainda é a que funciona melhor com formas desenhadas em papel.

## Tecnologias

| Camada | Escolha |
|---|---|
| Aplicativo | Kotlin com Jetpack Compose |
| Câmera | CameraX |
| Recorte do objeto | MediaPipe Interactive Segmenter (modelo MagicTouch) |
| Medida da forma | OpenCV (contorno, casco convexo e áreas envolventes) |
| Voz | Sintetizador de voz do Android, em português |
| Armazenamento local | DataStore Preferences (participantes e estrelas) e arquivos privados (fotos) |

## Compilar o projeto

### 1. Baixar o modelo de segmentação

O modelo tem 29 MB e não faz parte do repositório. Baixe-o do endereço oficial antes de compilar:

```bash
mkdir -p app/src/main/assets/modelos
curl -L -o app/src/main/assets/modelos/interactive_segmentation.task \
  https://storage.googleapis.com/mediapipe-models/interactive_segmenter_v2/magic_touch/int8/latest/interactive_segmentation.task
```

Sem esse arquivo o aplicativo compila, mas falha ao tentar reconhecer uma foto.

### 2. Compilar e testar

```bash
./gradlew assembleDebug
./gradlew testDebugUnitTest
```

Os testes instrumentados precisam de um aparelho ou emulador conectado:

```bash
./gradlew connectedDebugAndroidTest
```

A compilação de depuração guarda cada foto analisada na pasta privada do aplicativo, com a forma
pedida e a resposta do reconhecedor no nome do arquivo, para calibrar o reconhecimento. As
compilações de release não fazem isso; para uso com participantes fora de uma pesquisa, use a
versão de release.

## Testes

- **96 testes de unidade:** regras da partida, das estrelas, das dicas, dos cômodos e do ranking, as
  duas regras de classificação de forma, os estados da tela de jogo e da trilha, as falas da voz e os
  repositórios de participantes, estrelas e fotos.
- **7 testes instrumentados:** o reconhecimento sobre formas desenhadas em um `Bitmap` e a
  comparação entre os dois reconhecedores sobre fotos reais.

As fotos usadas na comparação não fazem parte do repositório, por conterem imagens pessoais, e o
teste correspondente é pulado quando elas não estão presentes.

## Limitações conhecidas

- O segmentador sempre devolve alguma região, então uma foto sem nenhum objeto com a forma pedida
  pode ser aceita como uma forma válida. Por isso, o jogo é indicado para sessões guiadas, em que o
  facilitador vê a foto ao lado da forma, e não para uso individual sem acompanhamento.
- Cada validação leva cerca de um segundo.
- A voz depende de o aparelho ter o português instalado no sintetizador.

## Estrutura do repositório

| Pasta ou arquivo | Conteúdo |
|---|---|
| `app/` | Projeto Android do jogo |
| `app/src/test/` e `app/src/androidTest/` | Testes de unidade e instrumentados |
| `docs/requisitos.md` | Documento de requisitos de software |
| `docs/diagramas/` | Diagramas UML em PlantUML (`.puml`) e as imagens geradas: casos de uso, classes, atividades e sequência |
| `LICENSE` | Licença MIT |

## Privacidade

O jogo guarda nomes, estrelas e fotos apenas no aparelho e não envia dados a nenhum serviço. Pelo
mesmo motivo, este repositório não inclui as fotografias das sessões de avaliação, os documentos da
instituição parceira nem as fotos registradas pelo aplicativo durante os testes.

## Licença

O código deste repositório está sob a [licença MIT](LICENSE). As bibliotecas usadas pelo projeto,
como OpenCV, MediaPipe e as bibliotecas do Android, têm licenças próprias. O modelo de segmentação MagicTouch é distribuído pela Google sob a licença
Apache 2.0, segundo o seu cartão de modelo, e vai embutido no APK publicado nas Releases.

A biblioteca do MediaPipe inclui um componente que envia estatísticas de uso da biblioteca e, para
isso, acrescenta ao aplicativo as permissões de acesso à rede. O manifesto do jogo remove essas
permissões, de modo que o aplicativo instalado não tem acesso à internet.
