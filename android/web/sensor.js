// Carrega antes do jogo. O movimento vem do sensor do Android (MainActivity), sem pedir permissão do navegador.
// x, y, z: direção "para cima" vista pelo celular, com tamanho 1.
if (window.DeviceOrientationEvent) DeviceOrientationEvent.requestPermission = undefined;
window.appTilt = (x, y, z) => {
  const deg = 180 / Math.PI;
  dispatchEvent(new DeviceOrientationEvent("deviceorientation", {
    alpha: 0, beta: Math.asin(Math.max(-1, Math.min(1, y))) * deg, gamma: Math.atan2(-x, z) * deg
  }));
};
