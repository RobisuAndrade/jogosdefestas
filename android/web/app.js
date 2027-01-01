// Liga o jogo ao app Android. Só entra no APK; o site não usa este arquivo.
{
  const play = document.getElementById("play");
  const visible = el => el && !el.hidden;
  // Tela cheia e tela sempre acesa enquanto alguém está com o celular na testa.
  new MutationObserver(() => window.App?.playing(!play.hidden)).observe(play, { attributes: true, attributeFilter: ["hidden"] });
  // Botão voltar. Devolve false quando já está no início, e aí o app vai para segundo plano.
  window.appBack = () => {
    if (visible(play)) {
      if (!visible(document.getElementById("over"))) document.getElementById("pause").click();
      return true;
    }
    const b = document.querySelector(".back,[data-a=dend]");
    if (b) b.click();
    return !!b;
  };
}
