# eKartela

Projekti për lëndën Dizajni i Sistemit të Softuerit në UBT (ligjëruese: Greta Ahma, PhD.can).

eKartela është sistem për kartela shëndetësore elektronike. Pacienti lidhet me vizitat, diagnozat, alergjitë, vaksinat, recetat dhe dhënien e barnave. Recetat kontrollohen për alergji dhe për ndërveprime mes barnave.

Teknologjia: Java dhe Spring Boot.
Stili arkitekturor: me shtresa (prezantimi, logjika e biznesit, qasja në të dhëna). Dy modulet funksionale kalojnë nëpër të tria shtresat.

## Tabela e përgjegjësive

| Anëtari | Moduli | Klasat | Paketat |
|---|---|---|---|
| Blenda Rama | Kartela Klinike | Vizita, Diagnoza, Alergjia, Vaksina, Korrigjimi, ShenimiIQasjes | presentation/klinik, business/klinik, data/klinik |
| Blenda Rama | Recetat dhe Siguria e Barnave | Receta, RreshtiIRecetes, Ilaci, NderveprimiBarnave, ParalajmerimiRecetes, Dhenia, Barnatorja | presentation/recetat, business/recetat, data/recetat |

Pjesë e përbashkët janë modeli konceptual me 16 klasat (bashkë me Pacienti, Mjeku dhe Institucioni, që i përdorin të dy modulet), skeleti i shtresave me rregullin e varësive, dhe konfigurimi i Spring Boot-it dhe i bazës.

## Modulet dhe bashkëpunimi

Kartela Klinike i jep modulit tjetër gjendjen e vizitës, diagnozën dhe alergjitë përmes `merrKontekstinKlinik`. Nga moduli i Recetave i merr recetat përmes `merrPermbledhjeRecete`.

Moduli i Recetave e kontrollon recetën për alergji dhe ndërveprime, e ruan paralajmërimin dhe vendimin e mjekut, dhe e regjistron dhënien e barit.

## Struktura e paketave

com.ekartela
├── presentation/
│   ├── klinik/      kontrollori dhe DTO-t e Kartelës Klinike
│   └── recetat/     kontrollori dhe DTO-t e Recetave
├── business/
│   ├── klinik/      model, service, api
│   └── recetat/     model, service, api, siguria
├── data/
│   ├── klinik/      repository-t
│   └── recetat/     repository-t
└── config/          të dhënat testuese
