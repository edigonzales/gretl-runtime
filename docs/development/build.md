# Build und Distribution

GRETL verwendet Gradle 9.9.1 mit Groovy DSL. Die Java-Toolchain ist JDK 25.
Die Jobruntime verwendet Groovy 6.0.0. Für die VS-Code-Extension wird Node 22
benötigt.

Gradle fragt zuerst den Mirror `https://jars.sogeo.services/maven-all` ab,
wenn `SOGEO_MAVEN_MIRROR_USERNAME` und `SOGEO_MAVEN_MIRROR_PASSWORD` als
Gradle-Properties gesetzt sind. Lokal gehören sie in `~/.gradle/gradle.properties`.
Die CI liest die gleichnamigen GitHub Secrets. Ohne Zugangsdaten oder bei
fehlenden Artefakten nutzt Gradle die bisherigen öffentlichen Repositories.

```sh
./gradlew build
./gradlew installDist distZip distTar
./gradlew :gretl-lsp:shadowJar :gretl-vscode:vsix
```

Gradle übernimmt die ausgelieferten Jobs, Paketdeskriptoren und Ressourcen aus `examples/`.
Die Anleitungen für den entpackten Distributionsroot liegen unter
`gretl-cli/src/dist/examples/`.

Die Installation liegt in `gretl-cli/build/install/gretl-runtime` und enthält
`bin/`, `lib/` und `examples/`. ZIP und TAR liegen in
`gretl-cli/build/distributions`. GRETL verwendet Jackson 3.1 LTS. Für
ili2db, IOX-WKF und das AWS SDK enthält `lib/` auch Jackson 2 Core und
Databind. Beide Linien nutzen das gemeinsame Annotations-Artefakt, das
Jackson 3 auflöst. Dieselben Bibliotheken stehen in den mit der
Standardlaufzeit gebauten Job-JARs zur Verfügung. Eigene SCRIPT-Erweiterungen
können unter `lib/extensions` installiert werden.

```sh
./gradlew :gretl-cli:dockerBuild
./gradlew docsCheck
```

`dockerBuild` erzeugt das lokale Image `gretl-runtime:local`.
Für die Referenz erzeugt `scripts/generate-task-docs.sh` die Taskdokumentation.
Für die ausführbaren Beispiele und Renderpfade werden Python 3.12, Quarto
im `PATH` und ein ausführbares Biblios-JAR benötigt. Verwende für
`--evidence` ein noch nicht existierendes Ausgabeverzeichnis.

```sh
./gradlew installDist
python3.12 scripts/check-doc-examples.py \
  --thoth /pfad/zum/thoth-biblios-all.jar --evidence /tmp/gretl-docs-check
```

Gradle veröffentlicht Bibliotheken und die beiden Distributionsarchive mit
`maven-publish`. Mit `./gradlew publishToMavenLocal` lässt sich die lokale
Publikation prüfen. Nach jedem Push auf `main` und bei einem manuellen
Workflow-Start auf `main` veröffentlicht CI nach erfolgreicher Prüfung die
Bibliotheken und die qualifizierten Distributionsarchive. CI lädt die Archive unter
`ch.so.agi.gretl:gretl-dist` per HTTP herunter und prüft
ihre SHA-256-Werte.

Weitere Befehle stehen in der [Testanleitung](testing.md).
