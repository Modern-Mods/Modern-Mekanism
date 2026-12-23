# Port de Modern Mekanism a 1.21.1 (NeoForge 21.1.250)

Rama `port/1.21.1`. Origen: Modern Mekanism 10.8.7 (26.1.2). Este documento recoge lo que cambia, las decisiones tomadas, los bloqueos y los puntos pendientes.

## Coordenada publicada para otros mods (addons)

```
velrondevs.mekanismmodern:Mekanism:10.8.0-neoforge-1.21.1
```

Publicada en `~/.m2/repository` (`./gradlew publishToMavenLocal -x test`). Artefactos (clasificadores):

| Modulo | Artefacto |
|---|---|
| main (Mekanism) | `Mekanism-10.8.0-neoforge-1.21.1.jar` |
| api | `...-api.jar` |
| generators | `...-generators.jar` |
| additions | `...-additions.jar` |
| tools | `...-tools.jar` |
| todo junto | `...-all.jar` |
| fuentes | `...-sources.jar` |

Ejemplo en `build.gradle` de un addon:

```groovy
repositories { mavenLocal() }
dependencies {
    implementation "velrondevs.mekanismmodern:Mekanism:10.8.0-neoforge-1.21.1:api"
    implementation "velrondevs.mekanismmodern:Mekanism:10.8.0-neoforge-1.21.1"
    implementation "velrondevs.mekanismmodern:Mekanism:10.8.0-neoforge-1.21.1:generators"
    // additions / tools igual con su clasificador
}
```

En JitPack el tag es `<mod_version>-neoforge-<mc>` (`10.8.0-neoforge-1.21.1`, ver `jitpack.yml`, ahora con `openjdk21`).

## Estrategia

Modern Mekanism 10.8.0 sale de Mekanism oficial 1.21.x portado a 26.1.2 (mantiene nombres de clase de la rama 1.21.x). Por eso el backport usa como base la rama oficial `1.21.x` (Mekanism 10.7.20, Java 21, NeoForge 21.1.x) y vuelve a aplicar encima todo lo propio de Modern (10.8.1 a 10.8.7), adaptado a la API de 1.21.1.

Diferencias de API de 1.21.1 que se tuvieron en cuenta: `ResourceLocation` (no `Identifier`), `GuiGraphics`, `ItemStack` como salida de receta, `ArmorItem.Type`/`AnimalArmorItem`, `DimensionTransition`/`changeDimension`, `CompoundTag` sin `getXOr`, `NativeImage` en ABGR, `BakedQuad` con `int[]` de vertices, robit renderizado con `MobRenderer` + modelo horneado (no existe `RenderRobitItem`/ISTER).

## Gradle

- Se copian tal cual los templates `gradlew`, `gradlew.bat` y `settings.gradle` de `C:\Users\SrNadien\.claude\templates\gradle`.
- Mekanism es multi-modulo por source sets (`api`, `main`, `additions`, `generators`, `tools`, `datagen`, `gameTest`) mas el subproyecto `annotation-processor` y `buildSrc`. El `build.gradle` de template (un solo modulo) no puede aplicarse tal cual, asi que se mantiene el `build.gradle` oficial de la rama 1.21.x (ya es ModDevGradle, plugin `net.neoforged.moddev`) con los cambios minimos: `group = mod_group_id`, `version = <mc>-<mod_version>-<loader>`, `archivesName = mod_named`, toolchain Java 21 y version de publicacion `<mod_version>-neoforge-<mc>` (compatible con JitPack). `settings.gradle` anade `include('annotation-processor')`.
- `gradle.properties`: `org.gradle.jvmargs=-Xmx1G` y `org.gradle.daemon=false` sin tocar; `minecraft_version=1.21.1`, `neo_version=21.1.250`, Parchment 1.21.1 `2024.11.17`, `mod_version=10.8.0`, `mod_group_id=velrondevs.mekanismmodern`, `tag_lanzador=NeoForge`.
- Dependencias: se mantienen las de la rama oficial (Maven oficial o modmaven para CTM, etc.). No se usa Modrinth.
- `.github/workflows/build-release-curseforge.yml`: Java 21.

## Lo propio de Modern portado

- Receta `mekanism:tank_converting` (API + serializador + tipo + datagen con las 16 recetas de concreto) y su uso en el tanque de fluidos.
- Oredictionificator: procesa varios items por tick.
- Armaduras para caballo de Mekanism Tools (bronce, lapislazuli, osmio, glowstone refinado, obsidiana refinada, acero) con config de armadura corporal, modelo, textura de entidad, receta, idioma y pestana creativa. En 1.21.1 no existe armadura de cobre para caballo: la receta de bronce usa la de hierro como base. Las bases son: bronce y osmio y acero con hierro, lapislazuli con cuero, glowstone con oro, obsidiana con diamante.
- Robit: 18 skins de personaje, tinte del cuerpo y de los ojos (datos sincronizados, NBT, componentes, `PacketRobitTint`, ventana de seleccion con botones de tinte y selector de color con interruptor on/off), seguimiento con teletransporte entre dimensiones (`RobitFollowHandler`), skins de cuentas premium por nombre (descarga desde Mojang y cache), huevos de pascua por nombre (`dinnerbone`/`grumm` boca abajo, `jeb_` arcoiris, nombre de skin de personaje). El render en entidad se adapto al modelo horneado: cuerpo teñido por quad (la cara no se tiñe), ojos teñidos dibujados aparte sobre una textura blanca (`textures/entity/robit_eye.png`).
- Item del robit: el tinte del cuerpo se muestra con `tintIndex` 0 en el modelo horneado y un `ItemColor`.
- Nombre `Modern Mekanism` en `neoforge.mods.toml` de todos los modulos, autores (`UnnamedUser12`, `velrondevs`, `joanfo360`), incompatibilidad con Applied Mekanistics anterior a 1.0.0, y cadenas de idioma.
- Datagen regenerado (`./gradlew runData`) con todo lo anterior.

## Auditoria: cambio propio de Modern -> estado en 1.21.1

Como se calculo lo propio de Modern: Modern 10.8.0 (26.1.2) no sale de la rama oficial `26.1` (el codigo es otro: la 26.1 oficial usa `ChemicalResource`, `ResourceHandler`, etc.) sino de la rama oficial `1.21.x` portada a 26.1.2 (las claves de idioma y los datos generados de 10.8.0 coinciden con `1.21.x` 10.7.20 salvo diferencias de version). Por eso la base de este backport es `1.21.x` y lo propio de Modern es todo lo que cambia desde el commit `10.8.0` hasta `10.8.7` en el repo de Modern. Comprobado ademas comparando esta rama con `1.21.x` oficial: los unicos archivos distintos son los de Modern (mas gradle, workflow, `CHANGELOG.md`, `jitpack.yml` y `docs/PORTING.md`), no se ha colado nada de las ramas oficiales 26.x.

| Cambio propio de Modern | Version | Estado en 1.21.1 |
|---|---|---|
| Receta `mekanism:tank_converting` + 16 recetas concreto + uso en el tanque de fluidos (`FluidInventorySlot`, `TileEntityFluidTank`) | 10.8.7 | Portado |
| Oredictionificator: varios items por tick | 10.8.7 | Portado |
| Armaduras de caballo de Tools (6 materiales, config `<material>BodyArmor`, receta, textura, idioma, pestana de combate) | 10.8.7 | Portado (la de bronce usa hierro como base: en 1.21.1 no hay armadura de caballo de cobre) |
| Etiqueta `c:armors/horse` para esas armaduras | 10.8.7 | No aplica (esa etiqueta no existe en NeoForge 1.21.1) |
| Baby Parched | 10.8.7 | No aplica: el Parched vanilla no existe en Minecraft 1.21.1 (ver abajo) |
| Arreglo del cuelgue con tolva (`TransactionAwareFluidHandler`, transacciones raiz) | 10.8.7 | No aplica (1.21.1 no tiene `Transaction`/`ResourceHandler`) |
| Incompatibilidad con Applied Mekanistics anterior a 1.0.0 (mensaje y rango) | 10.8.7 | Portado |
| Autores `velrondevs` y `joanfo360` | 10.8.7 | Portado |
| 18 skins nuevas de robit (Arrivedbog, Chill, Cult Lovato, Cult Owner, Goten, Herobrine x6, Joanfo, Matheu, Miguel, Mushashi, Pikachu Empresario, SrNadien, Troe) | 10.8.6 | Portado |
| Tinte del robit (cuerpo y ojos), `PacketRobitTint`, ventana de tinte, selector de color con On/Off | 10.8.6 | Portado |
| Robit con el nombre de una skin toma esa skin completa | 10.8.6 | Portado en la entidad y, ahora, tambien en el objeto |
| Robit con el nombre de una cuenta premium toma su skin | 10.8.6 | Portado en la entidad y en el objeto (el objeto usa un renderer propio, `RenderRobitItem`, solo cuando hace falta) |
| `Dinnerbone`/`Grumm` boca abajo y `Jeb_` arcoiris | 10.8.6 | Portado en la entidad y, ahora, tambien en el objeto |
| Robits que siguen al jugador se teletransportan entre dimensiones (`RobitFollowHandler`) | 10.8.6 | Portado |
| El objeto robit conserva y muestra el tinte del cuerpo y de los ojos | 10.8.6 | Portado (el color de ojos se dibuja con el renderer propio del objeto) |
| Texto sin transparencia invisible en el Portable QIO Dashboard (`GuiUtils.withAlpha`) | 10.8.6 | No aplica (en 1.21.1 el texto sin alfa se dibuja bien) |
| Nombre "Modern Mekanism" en mensajes, pestana y textos | 10.8.6 | Portado |
| Tooltip de Jade en servidor dedicado (el codec pasa de `JadeTooltipRenderer` a `JadeLookingAtHelper`) | 10.8.5 | Portado (en 1.21.1 el mismo codigo en el renderer cargaba clases de cliente desde el servidor) |
| Energy Cube y otros bloques mal dibujados con ModernFix (`ModelProbe`) | 10.8.4 | No aplica (arreglo del API de modelos de 26.1) |
| Cuelgue al arrancar con Iris (renombre `MekaSuitRenderer`/`FlameEntityRenderer`) | 10.8.3 | No aplica (arreglo de nombres de clase de 26.1) |
| Cuelgue de servidor al guardar transmisores (`markForSaveWhileSaving`, AT `ChunkAccess unsaved`) | 10.8.3 | No aplica (en 1.21.1 `setUnsaved` solo marca un booleano del chunk) |
| Cuelgue al recoger del suelo un objeto con modelo especial (`MekanismISTER` copia el stack) | 10.8.2 | No aplica (en 1.21.1 no existe el render state del ISTER) |
| Pantalla negra con FramedBlocks (`ModelProbe`) | 10.8.1 | No aplica (arreglo del API de modelos de 26.1) |
| Retirada de Grand Power en 26.1.2 (`GPEnergyCompat`) | 10.8.1 | No aplica (en 1.21.1 Grand Power tiene version y se mantiene la compat oficial) |
| Gradle, workflow de CurseForge, `jitpack.yml`, plantilla de issues, `CHANGELOG.md`, version y datos de publicacion | 10.8.x | Portado (adaptado: Java 21, `10.8.0-neoforge-1.21.1`) |

Cambios hechos en esta auditoria: arreglo de Jade para servidor dedicado; en el objeto robit: skin por nombre, `Jeb_`, `Dinnerbone`/`Grumm`, color de ojos y skin de cuenta premium (renderer propio `RenderRobitItem`, `RenderRobit#renderItem`).

## No portado / diferencias

- Baby Parched: el mob Parched vanilla no existe en 1.21.1 (comprobado en el jar de NeoForge 21.1.250: no hay clase `Parched` ni assets; solo existe `Bogged`). Se anade en Minecraft 1.21.11 (actualizacion Mounts of Mayhem). Portarlo a 1.21.1 obligaria a crear un mob propio (entidad, modelo, textura, sonidos, botin) en vez de un bebe de uno vanilla, asi que no se hace salvo que se decida lo contrario.
- Funciones de Mekanism oficial 10.8.0 posteriores a 10.7.20 no estan incluidas (no formaban parte de lo que Modern anadio).
- Arreglos propios de 26.1.2 sin sentido en 1.21.1: ForeignFluidHandler/TransactionAware, ModernFix/Iris/FramedBlocks, `markForSaveWhileSaving`, access transformer `ChunkAccess unsaved`, renombres `MekaSuitRenderer`/`FlameEntityRenderer`, copias de render-state/ModelProbe.
- Item del robit: ahora el tinte de ojos y la skin de cuenta premium se dibujan con un renderer propio (`RenderRobitItem`, via `BakedModelWrapper#isCustomRenderer`); el resto (tinte del cuerpo, skin por nombre, `Jeb_`, `Dinnerbone`/`Grumm`) sigue en el modelo horneado.
- Etiqueta `c:armors/horse` no anadida (no existe en NeoForge 1.21.1).
- Fix de la clave de config de dureza (typo en lang): no es un cambio de Modern (viene de las ramas oficiales 26.x), asi que no se aplica.

## Bloqueos

Ninguno. Todas las dependencias del `build.gradle` resuelven con Maven oficial.

## Estado de compilacion

`compileApiJava`, `compileJava`, `compileAdditionsJava`, `compileGeneratorsJava`, `compileToolsJava` y el datagen (`runData`) compilan. `publishToMavenLocal` OK (republicado tras la auditoria).

## Pendiente

- `./gradlew runClient` arranco hasta el menu principal sin errores antes de la auditoria (cerrado despues). Falta probar a mano en juego: render del robit con tinte, ojos y skins; ventana de tinte; item con tinte, skin por nombre, `Jeb_` y `Dinnerbone`; Jade en servidor dedicado.
- Wiki (`E:\nadiendev\wiki mods`): no existe pagina de Modern Mekanism (solo `mods/mekanism.html`, generada de terceros), no se ha creado.

## Bebes nuevos del modulo Additions (Blaze, Breeze, Witch y mobs de las raids)

Ids: `baby_blaze`, `baby_breeze`, `baby_witch`, `baby_pillager`, `baby_vindicator`, `baby_evoker`, `baby_ravager`, `baby_illusioner` (el Baby Vex se descarto por decision del usuario).

- Entidades `EntityBaby<Mob>` (`mekanism.additions.common.entity.baby`): extienden al mob vanilla, `isBaby()` verdadero, dimensiones de bebe (`AdditionsEntityTypes#baby`, escala 0.5625), atributos nerfeados con `setupBabyModifiers` y xp x2.5. IA y sonidos son los del mob vanilla.
- Registro: `AdditionsEntityTypes` (el Blaze usa `checkAnyLightMonsterSpawnRules` y el Pillager `checkPatrollingMonsterSpawnRules`, como sus adultos), `AdditionsItems` (huevos), `AdditionsCreativeTabs` (pestana de huevos), `BabyType` y etiquetas `blacklist_baby_*` en `MekanismAPITags`, y `AdditionsConfig` (una seccion de spawn por bebe; hereda el spawn del adulto con los mismos multiplicadores que el resto).
- Cliente: `RenderBaby<Mob>` extiende el renderer vanilla del adulto (misma textura vanilla, igual que los bebes existentes) y reduce el modelo con `BabyRenderScale` (escala 0.5625 y cabeza x1.3 en los de forma humanoide; Blaze, Breeze y Ravager solo escalan). No hay texturas propias nuevas.
- Datagen (`./gradlew runData`): idioma, modelos de los huevos, botin (copia del vanilla de cada adulto, el Illusioner no suelta nada), logros (`hurt_by_babies` y `not_the_babies` incluyen los nuevos), imitaciones del loro, y etiquetas `raiders`, `illager`, `fall_damage_immune`, `freeze_hurts_extra_types`, `no_anger_from_wind_charge`, `deflects_projectiles`, `can_turn_in_boats`, `dismounts_underwater` y `per-viam-invenire:replace_vanilla_navigator`. No se ha escrito ningun JSON a mano.
- Limitaciones: la flecha/virote del Pillager no usa `babyArrowDamageMultiplier` (el virote sale del codigo de la ballesta vanilla); los Evoker bebe invocan Vex adultos (vanilla); el Illusioner no tiene spawn natural (como el adulto).
