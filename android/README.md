# App Android

Coloca o `index.html` do site dentro de um APK. O jogo abre sem internet e as fontes vão junto.

## Gerar o APK (Ubuntu)

```sh
sudo apt install aapt apksigner zipalign dalvik-exchange android-sdk-platform-23 default-jdk-headless zip
KEYSTORE=/caminho/da/chave.jks KEYSTORE_PASS=senha VERSION_CODE=2 VERSION_NAME=1.1 android/build.sh
```

O arquivo sai em `android/build/jogos-de-festa.apk`.

- Aumente `VERSION_CODE` a cada versão.
- Use sempre a mesma chave. Com outra chave, o Android não instala a atualização por cima.
- A chave e a senha não ficam neste repositório. Não faça commit delas.
