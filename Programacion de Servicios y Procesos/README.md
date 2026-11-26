# FixIt Campus - Alertas urgentes (PSP 1T)

Proyecto Java 17 con `java.util.concurrent`, sin dependencias externas.

## Compilar

Desde la carpeta que contiene `src/`:

```bash
javac -encoding UTF-8 -d out src/com/fixitcampus/psp/*.java src/com/fixitcampus/psp/model/*.java src/com/fixitcampus/psp/service/*.java src/com/fixitcampus/psp/concurrent/*.java
```

## Ejecutar

```bash
java -cp out com.fixitcampus.psp.Main
```
