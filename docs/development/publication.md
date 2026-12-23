# Snapshot-Publikation

Die GitHub Action qualifiziert GRETL mit denselben Gradle-Tasks wie lokal.
Sie sichert ZIP und TAR samt SHA-256. Die Maven-Publikation startet nach
erfolgreicher Qualifikation bei jedem Push auf `main` und bei einem
manuellen Workflow-Start auf `main`.
Nach dem Upload lädt der Smoke-Test beide Archive per HTTP und vergleicht
ihre SHA-256-Werte. Aus dem ZIP startet er einen externen Groovy-Job.

Das Ziel ist `https://jars.sogeo.services/snapshots`. Die Action bezieht
`SOGEO_MAVEN_USERNAME` und `SOGEO_MAVEN_PASSWORD` aus GitHub Secrets. Die Distribution
behält die Maven-Koordinate `ch.so.agi.gretl:gretl-dist` mit den Classifiern
`bin` für ZIP und `bin-tar-gz` für TAR. Der LSP wird zusätzlich mit
`jar-with-dependencies` bereitgestellt. VSIX und Testberichte sind CI-Artefakte.

Mit `./gradlew publishToMavenLocal` lassen sich POMs und Artefakte lokal
erzeugen und prüfen.
