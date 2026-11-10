# Codeabdeckung des JabRef-Projekts

- Wir haben die Gradle-Task `jacocotestReport` ausgeführt und uns die resultierende Datei `build/reports/jacoco/test/html/index.html` angesehen. Es gibt viele Module, die nicht oder kaum abgedeckt sind. Dabei handelt es sich hauptsächlich um GUI-Module, die nicht automatisch getestet werden können. Daher sind diese Abdeckungswerte normal. Die anderen Module (Nicht-GUI-Module) weisen insgesamt eine gute Abdeckungsrate auf (viele von ihnen liegen über 70 %).
- Was die Codeabdeckung unserer eigenen Funktion betrifft, so haben wir noch keine Tests implementiert, daher beträgt die Abdeckung 0 %.
