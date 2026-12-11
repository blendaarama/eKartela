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

### Puna

| Pjesa | Përshkrimi |
|---|---|
| Modeli konceptual | Të gjitha 16 klasat, përfshirë klasat e përbashkëta Pacienti, Mjeku dhe Institucioni |
| Skeleti i arkitekturës | Shtresat dhe rregulli i varësive |
| Konfigurimi i projektit | Spring Boot, baza e të dhënave |

## Modulet dhe bashkëpunimi

- **Moduli i Kartelës Klinike** ofron `merrKontekstinKlinik` (gjendja e vizitës, diagnoza, alergjitë) dhe kërkon `merrPermbledhjeRecete` nga moduli tjetër.
- **Moduli i Recetave dhe Sigurisë së Barnave** kontrollon recetën (alergji dhe ndërveprime), ruan paralajmërimin dhe vendimin e mjekut dhe regjistron dhënien.


## Struktura e paketave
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

