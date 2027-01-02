// Conta os acessos do jogo sem identificar ninguém: cada aparelho ganha um código aleatório.
// Nomes dos jogadores, placar e palavras da turma nunca saem do aparelho.
{
  const F = window.FIREBASE || {};
  const ligado = F.databaseURL && (F.hosts || []).includes(location.hostname);
  const inc = { ".sv": { increment: 1 } }, agora = { ".sv": "timestamp" };
  const ler = k => { try { return localStorage.getItem(k) } catch { return null } };
  const gravar = (k, v) => { try { localStorage.setItem(k, v) } catch {} };
  const dia = () => new Date().toLocaleDateString("sv-SE", { timeZone: "America/Sao_Paulo" });

  let id = ler("acesso-id");
  if (!/^[a-f0-9]{32}$/.test(id || "")) {
    id = Array.from(crypto.getRandomValues(new Uint8Array(16)), b => b.toString(16).padStart(2, "0")).join("");
    gravar("acesso-id", id);
  }
  const ua = navigator.userAgent;
  const aparelho = /Android/.test(ua) ? "android"
    : /iPhone|iPad/.test(ua) || (/Macintosh/.test(ua) && navigator.maxTouchPoints > 1) ? "iphone" : "computador";
  const origem = location.hostname === "appassets.androidplatform.net" ? "app" : "site";

  const enviar = (caminho, metodo, dados) => fetch(`${F.databaseURL.replace(/\/$/, "")}/${caminho}.json?print=silent`,
    { method: metodo, body: JSON.stringify(dados), keepalive: true });

  // Sem internet ou com erro, o jogo segue normal: a contagem nunca atrapalha a partida.
  const sinal = async extra => {
    if (!ligado) return;
    try {
      const r = await enviar(`visitas/${dia()}/${id}`, "PATCH", { ultimo: agora, origem, aparelho, ...extra });
      if (r.ok && !ler("acesso-registrado")) {
        await enviar(`pessoas/${id}`, "PUT", agora); // só a primeira vez vale; as regras recusam repetição
        gravar("acesso-registrado", "1");
      }
    } catch {}
  };

  window.contaPartida = modo => sinal({ [["testa", "duelo", "todos"][modo]]: inc });
  sinal({ aberturas: inc });
  setInterval(() => document.hidden || sinal(), 60000);
  document.addEventListener("visibilitychange", () => document.hidden || sinal());
}
