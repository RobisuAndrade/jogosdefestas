// Dados públicos do app Web no Firebase (não são senha: quem protege o banco é o database.rules.json).
// Enquanto estiver vazio, o jogo funciona normal e não conta acessos.
window.FIREBASE = {
  apiKey: "",
  databaseURL: "",
  // Só conta acesso nestes endereços: o site no ar e o app Android. Prévia e teste local ficam de fora.
  hosts: ["jogosdefestas.vercel.app", "appassets.androidplatform.net"]
};
