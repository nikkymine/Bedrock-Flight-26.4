# Bedrock Flight (Fabric, Minecraft Java 26.4)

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
`config/bedrockflight.json` (criado na primeira execucao):
- `enabled` - liga/desliga
- `horizontalIdleFactor` - 0.0 para na hora, 1.0 = Java puro (padrao 0.25)
- `verticalIdleFactor` - idem, para o eixo vertical (padrao 0.0)
- `keepFlyingOnGround` - continua voando ao tocar o chao (padrao true); pule 2x para pousar
- `verticalSpeedMultiplier` - velocidade de subir/descer (padrao 1.0)

## Sem instalar nada: compilar no GitHub
1. Crie um repositorio no GitHub e envie todos os arquivos desta pasta.
2. Aba **Actions** > workflow **build** (ele roda sozinho a cada envio).
3. Ao terminar, baixe o artefato **bedrock-flight-jar** (zip com o .jar; use o que NAO termina em -sources).
