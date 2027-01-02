# Jogos de Festas

Jogos para a mesa do bar ou a festa, com um celular só.

## Charada

Na tela inicial, escolha a versão:

- **Na mesa:** o celular fica na mesa. Segure o dedo no nome de alguém para ver a palavra dessa pessoa.
  - **Todos:** cada pessoa recebe uma palavra secreta.
  - **Duelo:** duas pessoas, duas palavras. Quem adivinhar primeiro pontua.
- **Na testa:** uma pessoa por vez, com o celular na testa. O jogo lê o sensor de movimento: para cima é acerto, para baixo é erro.

O sensor só funciona em página com HTTPS (como o link publicado). No iPhone, é preciso tocar em "Permitir". Sem sensor, dá para jogar tocando na tela.

São 14 temas prontos, mais o "Tema da turma", com as palavras de vocês. Nomes e placar ficam salvos só no aparelho. O site conta acessos de forma anônima.

## Painel ADM

Em `/adm`, só quem é ADM entra e vê online agora, pessoas e partidas por dia, modos mais jogados e aparelhos.

- `firebase-config.js`: dados públicos do app Web do Firebase. Vazio, o jogo não conta acessos.
- `acessos.js`: a contagem. Cada aparelho tem um código aleatório; nomes, placar e palavras não são enviados.
- `database.rules.json`: regras do Realtime Database. Qualquer um conta acesso, só ADM lê.
- Para virar ADM: crie o usuário em Authentication e, no Realtime Database, `admins / <UID do usuário>` com o valor `true`.

## Rodar no computador

O jogo inteiro está em `index.html`, sem instalação nem build. Abra o arquivo no navegador, ou rode `npx serve` nesta pasta.
