# eKartela

Projekt në lëndën **Dizajni i Sistemit të Softuerit** (UBT, ligjëruese: Greta Ahma, PhD.can).

eKartela është një sistem për kartela shëndetësore elektronike. Ai lidh pacientin me vizitat, diagnozat, alergjitë, vaksinat, recetat dhe dhënien e barnave, dhe kontrollon recetat për alergji dhe ndërveprime barnash.

**Teknologjia:** Java + Spring Boot  
**Stili arkitekturor:** shtresor (prezantimi, logjika e biznesit, qasja në të dhëna), me dy module funksionale që kalojnë nëpër të tria shtresat.

## Tabela e përgjegjësive

| Anëtari | Moduli | Klasat (nga modeli konceptual) | Paketat |
|---|---|---|---|
| Blenda Rama | **Moduli i Kartelës Klinike** | Vizita, Diagnoza, Alergjia, Vaksina, Korrigjimi, ShenimiIQasjes | `presentation/klinik`, `business/klinik` (`model`, `service`, `api`), `data/klinik` |
| Blenda Rama | **Moduli i Recetave dhe Sigurisë së Barnave** | Receta, RreshtiIRecetes, Ilaci, NderveprimiBarnave, ParalajmerimiRecetes, Dhenia, Barnatorja | `presentation/recetat`, `business/recetat` (`model`, `service`, `api`, `siguria`), `data/recetat` |


> **Shënim:** projekti është individual. Grupi kishte dy anëtarë, por anëtarja tjetër u hoq nga projekti dhe kjo është konfirmuar nga ligjëruesja. Të dy modulet i ka zhvilluar Blenda Rama.

### Puna e përbashkët

Këto pjesë nuk zëvendësojnë modulet individuale:

| Pjesa | Përshkrimi |
|---|---|
| Modeli konceptual | Të gjitha 16 klasat, përfshirë klasat e përbashkëta Pacienti, Mjeku dhe Institucioni |
| Skeleti i arkitekturës | Shtresat dhe rregulli i varësive |
| Konfigurimi i projektit | Spring Boot, baza e të dhënave |

## Modulet dhe bashkëpunimi

- **Moduli i Kartelës Klinike** ofron `merrKontekstinKlinik` (gjendja e vizitës, diagnoza, alergjitë) dhe kërkon `merrPermbledhjeRecete` nga moduli tjetër.
- **Moduli i Recetave dhe Sigurisë së Barnave** kontrollon recetën (alergji dhe ndërveprime), ruan paralajmërimin dhe vendimin e mjekut dhe regjistron dhënien.

## Dokumentet

| Dokumenti | Vendndodhja |
|---|---|
| Modeli konceptual, SAD dhe DDD (dokumenti i plotë) | `docs/eKartela Dokumentim.docx` |
| Diagramet e modelit konceptual | `docs/Modeli Konceptual/` |
| Diagramet e SAD-it | `docs/SAD/` |
| Diagramet e DDD-së | `docs/DDD/` |
| Kodi | `src/` |

## Si niset projekti

Nevojitet Java 21.

```
export JAVA_HOME=$(/usr/libexec/java_home -v 21)
./gradlew build
./gradlew bootRun
```

Faqja demo hapet te http://localhost:8080. Baza e të dhënave është H2 në memorie, dhe të dhënat testuese krijohen automatikisht kur niset aplikacioni. Nëse porti 8080 është i zënë: `lsof -ti :8080 | xargs kill`.

Faqja e kalon rrjedhën hap pas hapi sipas rolit (Mjeku dhe Barnatorja): alergjia, vizita, receta me kontrollin e sigurisë, dhënia e ilaçit, diagnoza dhe korrigjimi, dhe historiku i pacientit. Është vetëm klient demo i shtresës `presentation`; nuk llogaritet si modul.

## Struktura e paketave

```
com.ekartela
├── presentation/
│   ├── klinik/      kontrollori dhe DTO-t e Kartelës Klinike
│   └── recetat/     kontrollori dhe DTO-t e Recetave
├── business/
│   ├── klinik/      model, service, api (KontekstKlinikApi)
│   └── recetat/     model, service, api (ReceteSummaryApi), siguria (rregullat)
├── data/
│   ├── klinik/      repozitoret JPA
│   └── recetat/     repozitoret JPA
└── config/          të dhënat testuese
```

Rregulli i varësive: një shtresë thërret vetëm shtresën poshtë saj. Dy modulet komunikojnë vetëm përmes paketave `api`, dhe Receta e lidh Klinikun vetëm me identifikues (idPacienti, idMjeku, idVizite, idAlergjia).

## Modelet e projektimit (design patterns)

| Modeli | Ku është në kod |
|---|---|
| **Strategy** | `RregulliISigurise` me `RregulliAlergjise` dhe `RregulliNderveprimit`, të përdorura nga `KontrolluesISigurise` (`business/recetat/siguria`) |
| **Factory** | `ParalajmerimiFactory` (`ngaAlergjia`, `ngaNderveprimi`) në `business/recetat/siguria` |

## Testet

`./gradlew build` ekzekuton edhe testet automatike: rregullat e alergjisë, ndërveprimi, skadimi i recetës, dhënia, vizita dhe korrigjimi, dhe rrjedha e plotë mes dy moduleve.