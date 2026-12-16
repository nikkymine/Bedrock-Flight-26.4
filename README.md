# Inertia – Customizable Flight (Fabric, Minecraft Java 26.4)

Mod **somente cliente** que faz o voo no criativo do Java se comportar como o do Bedrock:
sem deslizar ao soltar as teclas e com subida/descida seca. Funciona em servidores vanilla.

## Compilar
Requer JDK 25.
```
gradle wrapper --gradle-version 9.8.0   # uma vez
./gradlew build
```
O jar fica em `build/libs/`. Coloque em `.minecraft/mods/` com Fabric Loader 0.20.1+ e Fabric API para 26.4.

## Configuracao
Dentro do jogo: **Mod Menu > Bedrock Flight > Configurar** (precisa do mod Mod Menu).
Sem o Mod Menu, edite `config/bedrockflight.json`:
- `enabled` - liga/desliga
- `keepFlyingOnGround` - continua voando ao tocar o chao; pule 2x para pousar
- `horizontalIdleFactor`, `ascendIdleFactor`, `descendIdleFactor` - parada horizontal / ao subir / ao descer
  (0.0 para na hora, 1.0 = Java puro; padrao 0.50)
- `verticalSpeedMultiplier` - velocidade de subir/descer (padrao 1.0)

## Sem instalar nada: compilar no GitHub
1. Crie um repositorio no GitHub e envie todos os arquivos desta pasta.
2. Aba **Actions** > workflow **build** (ele roda sozinho a cada envio).
3. Ao terminar, baixe o artefato **bedrock-flight-jar** (zip com o .jar; use o que NAO termina em -sources).
